package br.edu.unisul.vigor.controller;

import br.edu.unisul.vigor.model.Funcionario;
import br.edu.unisul.vigor.repository.FuncionarioRepository;
import br.edu.unisul.vigor.validation.CpfUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.unbescape.html.HtmlEscape;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Avaliação optativa com banco vazio. Execute com -Dtest=DesempenhoConsultasPostgresIT.
 * O sufixo IT mantém as medições fora da suíte funcional padrão.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.jpa.show-sql=false")
class DesempenhoConsultasPostgresIT {

    private static final int REGISTROS_POR_MEMBRO = 5;
    private static final int AQUECIMENTOS = 3;
    private static final int REPETICOES = 10;

    @LocalServerPort
    private int porta;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void medirConsultasHttpAutenticadasEmDoisVolumes() throws Exception {
        Path saida = Path.of("target", "e03", "medicoes.csv");
        Files.createDirectories(saida.getParent());
        Files.deleteIfExists(saida);
        List<String> linhas = new ArrayList<>();
        linhas.add("membros,treinos,pagamentos,atividades,consulta,rota,repeticao,status,duracao_ms,bytes_utf8");

        for (int quantidade : List.of(50, 500)) {
            confirmarBancoVazio();
            String prefixo = "E03-" + UUID.randomUUID() + "-";
            Long funcionarioId = null;
            try {
                String senha = UUID.randomUUID().toString();
                Funcionario funcionario = funcionarioRepository.saveAndFlush(new Funcionario(
                        "Funcionario E03", "Administrador", prefixo, passwordEncoder.encode(senha)));
                funcionarioId = funcionario.getId();
                List<MembroMedicao> membros = prepararDados(quantidade, prefixo, funcionarioId);

                try (FuncionarioHttpTestClient cliente = new FuncionarioHttpTestClient(porta)) {
                    cliente.autenticar(funcionario.getLogin(), senha);
                    for (Consulta consulta : consultas(membros.getFirst(), prefixo)) {
                        for (int aquecimento = 0; aquecimento < AQUECIMENTOS; aquecimento++) {
                            confirmarResposta(cliente.get(consulta.rota()), consulta);
                        }
                        for (int repeticao = 1; repeticao <= REPETICOES; repeticao++) {
                            long inicio = System.nanoTime();
                            var resposta = cliente.get(consulta.rota());
                            double duracaoMs = (System.nanoTime() - inicio) / 1_000_000.0;
                            confirmarResposta(resposta, consulta);
                            int dependentes = quantidade * REGISTROS_POR_MEMBRO;
                            linhas.add(String.format(Locale.ROOT, "%d,%d,%d,%d,%s,%s,%d,%d,%.3f,%d",
                                    quantidade, dependentes, dependentes, dependentes,
                                    consulta.nome(), consulta.rota(), repeticao, resposta.statusCode(),
                                    duracaoMs, resposta.body().getBytes(StandardCharsets.UTF_8).length));
                        }
                    }
                }
            } finally {
                removerDados(prefixo, funcionarioId);
            }
            confirmarBancoVazio();
        }
        Files.write(saida, linhas, StandardCharsets.UTF_8);
    }

    private List<MembroMedicao> prepararDados(int quantidade, String prefixo, long funcionarioId) {
        List<Object[]> membros = new ArrayList<>();
        for (int indice = 0; indice < quantidade; indice++) {
            String cpf = cpfValido(indice);
            assertTrue(CpfUtils.ehValido(cpf));
            membros.add(new Object[]{prefixo + String.format(Locale.ROOT, "%04d", indice), cpf});
        }
        jdbcTemplate.batchUpdate("INSERT INTO membros "
                + "(nome, cpf, telefone, endereco, data_cadastro) "
                + "VALUES (?, ?, '48999990000', 'Rua ficticia E03', DATE '2026-11-28')", membros);

        String selecao = " FROM membros m CROSS JOIN generate_series(1, ?) "
                + "WHERE m.nome LIKE ?";
        assertEquals(quantidade * REGISTROS_POR_MEMBRO, jdbcTemplate.update(
                "INSERT INTO treinos (membro_id, tipo, descricao, duracao_minutos, data_inicio) "
                        + "SELECT m.id, 'Treino E03', 'Descricao ficticia E03', 30, DATE '2026-11-28'"
                        + selecao, REGISTROS_POR_MEMBRO, prefixo + "%"));
        assertEquals(quantidade * REGISTROS_POR_MEMBRO, jdbcTemplate.update(
                "INSERT INTO pagamentos (membro_id, valor, data_pagamento, status) "
                        + "SELECT m.id, 149.90, DATE '2026-11-28', 'PAGO'"
                        + selecao, REGISTROS_POR_MEMBRO, prefixo + "%"));
        assertEquals(quantidade * REGISTROS_POR_MEMBRO, jdbcTemplate.update(
                "INSERT INTO historico_atividades "
                        + "(membro_id, funcionario_responsavel_id, atividade, data_atividade, tempo_execucao_minutos) "
                        + "SELECT m.id, ?, 'Atividade E03', DATE '2026-11-28', 30"
                        + selecao, funcionarioId, REGISTROS_POR_MEMBRO, prefixo + "%"));

        List<MembroMedicao> persistidos = jdbcTemplate.query(
                "SELECT id, nome, cpf FROM membros WHERE nome LIKE ? ORDER BY id",
                (linha, indice) -> new MembroMedicao(
                        linha.getLong("id"), linha.getString("nome"), linha.getString("cpf")),
                prefixo + "%");
        assertEquals(quantidade, persistidos.size());
        return persistidos;
    }

    private List<Consulta> consultas(MembroMedicao membro, String prefixo) {
        String membroId = "membroId=" + membro.id();
        String nomeCodificado = URLEncoder.encode(membro.nome(), StandardCharsets.UTF_8);
        return List.of(
                new Consulta("membros", "/membros", prefixo),
                new Consulta("membros_filtro", "/membros?q=" + nomeCodificado, membro.nome()),
                new Consulta("treinos_membro", "/treinos?" + membroId, "Treino E03"),
                new Consulta("treinos_filtro", "/treinos?" + membroId + "&q=" + membro.cpf(), "Treino E03"),
                new Consulta("historico_membro", "/atividades?" + membroId, "Atividade E03"),
                new Consulta("historico_filtro", "/atividades?" + membroId + "&q=" + nomeCodificado
                        + "&dataInicial=2026-11-01&dataFinal=2026-11-30", "Atividade E03"),
                new Consulta("pagamentos_geral", "/pagamentos", "149,90"),
                new Consulta("pagamentos_membro", "/pagamentos?" + membroId, "149,90"));
    }

    private void confirmarResposta(java.net.http.HttpResponse<String> resposta, Consulta consulta) {
        assertEquals(200, resposta.statusCode(), consulta.rota());
        assertTrue(HtmlEscape.unescapeHtml(resposta.body()).contains(consulta.conteudoEsperado()),
                consulta.rota());
    }

    private void confirmarBancoVazio() {
        assertEquals(0L, jdbcTemplate.queryForObject(
                "SELECT (SELECT COUNT(*) FROM membros) + (SELECT COUNT(*) FROM funcionarios) "
                        + "+ (SELECT COUNT(*) FROM treinos) + (SELECT COUNT(*) FROM pagamentos) "
                        + "+ (SELECT COUNT(*) FROM historico_atividades)", Long.class),
                "A medição exige um banco de avaliação vazio e isolado.");
    }

    private void removerDados(String prefixo, Long funcionarioId) {
        String membrosDaExecucao = " WHERE membro_id IN (SELECT id FROM membros WHERE nome LIKE ?)";
        jdbcTemplate.update("DELETE FROM treinos" + membrosDaExecucao, prefixo + "%");
        jdbcTemplate.update("DELETE FROM pagamentos" + membrosDaExecucao, prefixo + "%");
        jdbcTemplate.update("DELETE FROM historico_atividades" + membrosDaExecucao, prefixo + "%");
        jdbcTemplate.update("DELETE FROM membros WHERE nome LIKE ?", prefixo + "%");
        if (funcionarioId != null) {
            jdbcTemplate.update("DELETE FROM funcionarios WHERE id = ?", funcionarioId);
        }
    }

    private String cpfValido(int indice) {
        String base = Integer.toString(100_000_000 + indice);
        int primeiro = digito(base, 10);
        return base + primeiro + digito(base + primeiro, 11);
    }

    private int digito(String base, int peso) {
        int soma = 0;
        for (int indice = 0; indice < base.length(); indice++) {
            soma += (base.charAt(indice) - '0') * (peso - indice);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private record MembroMedicao(long id, String nome, String cpf) {
    }

    private record Consulta(String nome, String rota, String conteudoEsperado) {
    }
}