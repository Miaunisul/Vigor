package br.edu.unisul.vigor.controller;

import br.edu.unisul.vigor.model.Funcionario;
import br.edu.unisul.vigor.model.HistoricoAtividade;
import br.edu.unisul.vigor.model.Membro;
import br.edu.unisul.vigor.repository.FuncionarioRepository;
import br.edu.unisul.vigor.repository.HistoricoAtividadeRepository;
import br.edu.unisul.vigor.repository.MembroRepository;
import br.edu.unisul.vigor.service.HistoricoAtividadeService;
import br.edu.unisul.vigor.validation.CpfUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.unbescape.html.HtmlEscape;

import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnabledIfEnvironmentVariable(named = "DB_PASSWORD", matches = ".+")
class AtividadeControllerPostgresIntegrationTest {

    private static final LocalDate DATA_INICIAL = LocalDate.of(2026, 11, 10);
    private static final LocalDate DATA_FINAL = LocalDate.of(2026, 11, 11);

    @LocalServerPort
    private int porta;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MembroRepository membroRepository;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private HistoricoAtividadeRepository historicoRepository;

    @Autowired
    private HistoricoAtividadeService historicoService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final String identificador = UUID.randomUUID().toString();
    private final String senha = "Senha-teste-" + identificador;
    private Funcionario funcionario;
    private Membro ana;
    private Membro bruno;
    private Membro semAtividades;
    private Membro soForaDoPeriodo;
    private FuncionarioHttpTestClient cliente;

    @BeforeEach
    void prepararDadosESessao() throws Exception {
        funcionario = funcionarioRepository.saveAndFlush(new Funcionario(
                "Atividades " + identificador, "Administradora", "atividades-" + identificador,
                passwordEncoder.encode(senha)));
        ana = criarMembro("Ana " + identificador);
        bruno = criarMembro("Bruno " + identificador);
        semAtividades = criarMembro("Sem atividades " + identificador);
        soForaDoPeriodo = criarMembro("Atividade fora do período " + identificador);
        cliente = new FuncionarioHttpTestClient(porta);
        cliente.autenticar(funcionario.getLogin(), senha);
    }

    @AfterEach
    void removerSomenteDadosDoTeste() {
        if (cliente != null) {
            cliente.close();
        }
        for (Membro membro : new Membro[]{ana, bruno, semAtividades, soForaDoPeriodo}) {
            if (membro != null) {
                jdbcTemplate.update("DELETE FROM historico_atividades WHERE membro_id = ?", membro.getId());
                jdbcTemplate.update("DELETE FROM membros WHERE id = ?", membro.getId());
            }
        }
        if (funcionario != null) {
            jdbcTemplate.update("DELETE FROM funcionarios WHERE id = ?", funcionario.getId());
        }
    }

    @Test
    void consultaHttpPaginadaAplicaMembroPeriodoLimitesEPreservaFiltros() throws Exception {
        registrar("Na data inicial", DATA_INICIAL, ana);
        for (int indice = 0; indice < 10; indice++) {
            registrar("Atividade no período " + indice, DATA_INICIAL, ana);
        }
        registrar("Na data final", DATA_FINAL, ana);
        registrar("Antes do período", DATA_INICIAL.minusDays(1), ana);
        registrar("Depois do período", DATA_FINAL.plusDays(1), ana);
        registrar("Atividade de Bruno", DATA_INICIAL, bruno);
        historicoRepository.flush();

        String busca = ana.getNome();
        String filtros = "membroId=" + ana.getId()
                + "&q=" + codificar(busca)
                + "&dataInicial=" + DATA_INICIAL
                + "&dataFinal=" + DATA_FINAL;
        var primeiraPagina = cliente.get("/atividades?" + filtros + "&pagina=0");

        assertFalse(primeiraPagina.body().contains("Na data inicial"));
        assertTrue(primeiraPagina.body().contains("Na data final"));
        assertFalse(primeiraPagina.body().contains("Antes do período"));
        assertFalse(primeiraPagina.body().contains("Depois do período"));
        assertFalse(primeiraPagina.body().contains("Atividade de Bruno"));
        assertTrue(primeiraPagina.body().contains("dataInicial=" + DATA_INICIAL));
        assertTrue(primeiraPagina.body().contains("dataFinal=" + DATA_FINAL));

        Matcher proxima = Pattern.compile(
                "<a[^>]*href=\"([^\"]*pagina=1[^\"]*)\"[^>]*>Próxima</a>")
                .matcher(primeiraPagina.body());
        assertTrue(proxima.find(), "A segunda página deve ser navegável.");
        String href = HtmlEscape.unescapeHtml(proxima.group(1));
        String query = URI.create(href).getRawQuery();
        assertEquals(ana.getId().toString(), parametro(query, "membroId"));
        assertEquals(busca, parametro(query, "q"));
        assertEquals(DATA_INICIAL.toString(), parametro(query, "dataInicial"));
        assertEquals(DATA_FINAL.toString(), parametro(query, "dataFinal"));
        assertEquals("1", parametro(query, "pagina"));

        var segundaPagina = cliente.get(href);
        assertTrue(segundaPagina.body().contains("Na data inicial"));
        assertFalse(segundaPagina.body().contains("Atividade de Bruno"));
        assertFalse(segundaPagina.body().contains("Antes do período"));
        assertFalse(segundaPagina.body().contains("Depois do período"));

        var trocaDeMembro = cliente.get("/atividades?membroId=" + bruno.getId()
                + "&dataInicial=" + DATA_INICIAL + "&dataFinal=" + DATA_FINAL);
        assertTrue(trocaDeMembro.body().contains("Atividade de Bruno"));
        assertFalse(trocaDeMembro.body().contains("Na data inicial"));
        assertFalse(trocaDeMembro.body().contains("Na data final"));

        var semResultados = cliente.get("/atividades?membroId=" + semAtividades.getId()
                + "&dataInicial=" + DATA_INICIAL + "&dataFinal=" + DATA_FINAL);
        assertTrue(semResultados.body().contains(
                "Este membro ainda não possui atividades registradas."));

        registrar("Atividade fora do período", DATA_FINAL.plusDays(1), soForaDoPeriodo);
        var semResultadosNoPeriodo = cliente.get("/atividades?membroId=" + soForaDoPeriodo.getId()
                + "&dataInicial=" + DATA_INICIAL + "&dataFinal=" + DATA_FINAL);
        assertTrue(semResultadosNoPeriodo.body().contains(
                "Nenhuma atividade encontrada para este membro com os filtros informados."));
        assertFalse(semResultadosNoPeriodo.body().contains("Atividade fora do período."));

        var referenciaInvalida = cliente.get("/atividades?membroId=abc");
        assertTrue(referenciaInvalida.body().contains("A referência do membro é inválida."));
        assertFalse(referenciaInvalida.body().contains("Na data inicial"));

        var membroInexistente = cliente.get("/atividades?membroId=" + Long.MAX_VALUE);
        assertTrue(membroInexistente.body().contains("Membro não encontrado."));
        assertFalse(membroInexistente.body().contains("Na data inicial"));

        var semMembro = cliente.get("/atividades");
        assertTrue(semMembro.body().contains(
                "Selecione um membro para consultar o histórico de atividades."));
        assertFalse(semMembro.body().contains("Na data inicial"));
    }

    @Test
    void formularioRegistraNoPostgresComMembroEFuncionarioDaSessaoEExibeNoHistorico()
            throws Exception {
        var formulario = cliente.get("/atividades/nova");
        assertTrue(formulario.body().contains("Registrar atividade"));
        assertTrue(formulario.body().contains("Ana " + identificador + " — ID " + ana.getId()));
        assertTrue(formulario.body().contains(funcionario.getNome()));
        assertTrue(formulario.body().contains("readonly"));
        assertTrue(formulario.body().contains("name=\"membroId\""));
        assertTrue(formulario.body().contains("name=\"dataAtividade\""));

        String descricao = "Atividade salva " + identificador;
        String corpo = "membroId=" + ana.getId()
                + "&atividade=" + codificar(descricao)
                + "&dataAtividade=" + DATA_INICIAL
                + "&tempoExecucaoMinutos=35"
                + "&funcionarioResponsavelId=-999";
        var resposta = cliente.post("/atividades/nova", corpo);

        assertEquals(302, resposta.statusCode());
        String destino = resposta.headers().firstValue("Location").orElseThrow();
        assertTrue(destino.contains("/atividades?membroId=" + ana.getId()));
        assertTrue(destino.contains("dataInicial=" + DATA_INICIAL));
        assertTrue(destino.contains("dataFinal=" + DATA_INICIAL));

        var persistida = jdbcTemplate.queryForMap(
                "SELECT membro_id, funcionario_responsavel_id, data_atividade, "
                        + "tempo_execucao_minutos FROM historico_atividades WHERE atividade = ?",
                descricao);
        assertEquals(ana.getId().longValue(), ((Number) persistida.get("membro_id")).longValue());
        assertEquals(funcionario.getId().longValue(),
                ((Number) persistida.get("funcionario_responsavel_id")).longValue());
        assertEquals(java.sql.Date.valueOf(DATA_INICIAL), persistida.get("data_atividade"));
        assertEquals(35, ((Number) persistida.get("tempo_execucao_minutos")).intValue());

        var historico = cliente.get(destino);
        assertEquals(200, historico.statusCode());
        assertTrue(historico.body().contains(descricao));
        assertTrue(historico.body().contains(
                DATA_INICIAL.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
        assertTrue(historico.body().contains(funcionario.getNome()));
        assertTrue(historico.body().contains("Atividade registrada com sucesso."));

        var historicoDeOutroMembro = cliente.get("/atividades?membroId=" + bruno.getId()
                + "&dataInicial=" + DATA_INICIAL + "&dataFinal=" + DATA_INICIAL);
        assertFalse(historicoDeOutroMembro.body().contains(descricao));
    }

    @Test
    void cancelarEEnviarFormularioInvalidoNaoGravamAtividade() throws Exception {
        var formulario = cliente.get("/atividades/nova");
        assertTrue(formulario.body().contains("href=\"/atividades\">Cancelar</a>"));
        assertTrue(formulario.body().contains("Voltar para atividades"));
        long quantidadeInicial = quantidadeDeAtividadesDe(ana);
        assertEquals(200, cliente.get("/atividades").statusCode());
        assertEquals(quantidadeInicial, quantidadeDeAtividadesDe(ana));

        var camposVazios = cliente.post("/atividades/nova",
                "membroId=&atividade=&dataAtividade=&tempoExecucaoMinutos=");
        assertEquals(200, camposVazios.statusCode());
        assertTrue(camposVazios.body().contains("Selecione um membro cadastrado."));
        assertTrue(camposVazios.body().contains("Informe o nome da atividade."));
        assertTrue(camposVazios.body().contains("Informe a data em que a atividade foi realizada."));
        assertTrue(camposVazios.body().contains("Informe o tempo de execução em minutos."));

        for (String duracao : List.of("0", "-5")) {
            var invalida = cliente.post("/atividades/nova",
                    "membroId=" + ana.getId()
                            + "&atividade=Atividade+inv%C3%A1lida"
                            + "&dataAtividade=" + DATA_INICIAL
                            + "&tempoExecucaoMinutos=" + duracao);
            assertEquals(200, invalida.statusCode());
            assertTrue(invalida.body().contains("O tempo de execução deve ser um número positivo."));
        }

        var duracaoMalformada = cliente.post("/atividades/nova",
                "membroId=" + ana.getId()
                        + "&atividade=Atividade+inv%C3%A1lida"
                        + "&dataAtividade=" + DATA_INICIAL
                        + "&tempoExecucaoMinutos=abc");
        assertEquals(200, duracaoMalformada.statusCode());
        assertTrue(duracaoMalformada.body().contains(
                "Informe o tempo em minutos como um número inteiro positivo."));

        var membroInexistente = cliente.post("/atividades/nova",
                "membroId=9223372036854775807"
                        + "&atividade=Atividade+inv%C3%A1lida"
                        + "&dataAtividade=" + DATA_INICIAL
                        + "&tempoExecucaoMinutos=30");
        assertEquals(200, membroInexistente.statusCode());
        assertTrue(membroInexistente.body().contains("Selecione um membro cadastrado."));
        assertEquals(quantidadeInicial, quantidadeDeAtividadesDe(ana));
    }

    private Membro criarMembro(String nome) {
        Membro membro = new Membro();
        membro.setNome(nome);
        membro.setCpf(cpfDisponivel());
        membro.setTelefone("48999990000");
        membro.setEndereco("Rua de teste de atividades");
        return membroRepository.saveAndFlush(membro);
    }

    private void registrar(String descricao, LocalDate data, Membro membro) {
        HistoricoAtividade atividade = new HistoricoAtividade();
        atividade.setAtividade(descricao);
        atividade.setDataAtividade(data);
        atividade.setTempoExecucaoMinutos(30);
        historicoService.registrar(atividade, membro.getId(), funcionario.getId());
    }

    private String cpfDisponivel() {
        for (int tentativa = 0; tentativa < 100; tentativa++) {
            String base = String.format("%09d",
                    ThreadLocalRandom.current().nextInt(100_000_000, 1_000_000_000));
            int primeiroDigito = calcularDigito(base, 10);
            int segundoDigito = calcularDigito(base + primeiroDigito, 11);
            String cpf = base + primeiroDigito + segundoDigito;
            if (CpfUtils.ehValido(cpf) && !membroRepository.existsByCpf(cpf)) {
                return cpf;
            }
        }
        throw new IllegalStateException("Não foi possível gerar CPF de teste disponível.");
    }

    private int calcularDigito(String base, int pesoInicial) {
        int soma = 0;
        for (int indice = 0; indice < base.length(); indice++) {
            soma += (base.charAt(indice) - '0') * (pesoInicial - indice);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }

    private String codificar(String valor) {
        return URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }

    private String parametro(String query, String nome) {
        for (String campo : query.split("&")) {
            String[] partes = campo.split("=", 2);
            if (partes.length == 2
                    && URLDecoder.decode(partes[0], StandardCharsets.UTF_8).equals(nome)) {
                return URLDecoder.decode(partes[1], StandardCharsets.UTF_8);
            }
        }
        throw new AssertionError("Parâmetro ausente na navegação: " + nome);
    }

    private long quantidadeDeAtividadesDe(Membro membro) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM historico_atividades WHERE membro_id = ? AND funcionario_responsavel_id = ?",
                Long.class,
                membro.getId(),
                funcionario.getId());
    }
}
