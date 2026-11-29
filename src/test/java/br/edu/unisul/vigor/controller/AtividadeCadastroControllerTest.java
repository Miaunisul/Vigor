package br.edu.unisul.vigor.controller;

import br.edu.unisul.vigor.model.HistoricoAtividade;
import br.edu.unisul.vigor.model.Membro;
import br.edu.unisul.vigor.security.FuncionarioPrincipal;
import br.edu.unisul.vigor.service.HistoricoAtividadeService;
import br.edu.unisul.vigor.service.MembroService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class AtividadeCadastroControllerTest {

    private static final Long ID_MEMBRO = 10L;
    private static final Long ID_FUNCIONARIO = 27L;
    private static final LocalDate DATA_ATIVIDADE = LocalDate.of(2026, 11, 12);
    private static final FuncionarioPrincipal FUNCIONARIO =
            new FuncionarioPrincipal(ID_FUNCIONARIO, "Camila Martins", "Administradora", "camila");

    private HistoricoAtividadeService historicoService;
    private MembroService membroService;
    private LocalValidatorFactoryBean validator;
    private MockMvc mockMvc;
    private List<Membro> membros;

    @BeforeEach
    void configurar() {
        historicoService = mock(HistoricoAtividadeService.class);
        membroService = mock(MembroService.class);
        Membro membro = new Membro();
        membro.setNome("Ana Beatriz Costa");
        ReflectionTestUtils.setField(membro, "id", ID_MEMBRO);
        membros = List.of(membro);
        when(membroService.listarTodos()).thenReturn(membros);

        validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(new AtividadeController(historicoService, membroService))
                .setValidator(validator)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
        autenticarFuncionario();
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
        validator.destroy();
    }

    @Test
    void abreCadastroComMembrosEDadosDoFuncionarioAutenticado() throws Exception {
        mockMvc.perform(get("/atividades/nova"))
                .andExpect(status().isOk())
                .andExpect(view().name("atividades/formulario"))
                .andExpect(model().attributeExists("atividadeForm"))
                .andExpect(model().attribute("membros", membros))
                .andExpect(model().attribute("funcionarioResponsavelNome", "Camila Martins"));

        verify(membroService).listarTodos();
        verify(historicoService, never()).registrar(any(), any(), any());
    }

    @Test
    void registraAtividadeComDataInformadaEMembroEFuncionarioDaSessao() throws Exception {
        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", ID_MEMBRO.toString())
                        .param("atividade", "Aula de bicicleta")
                        .param("dataAtividade", DATA_ATIVIDADE.toString())
                        .param("tempoExecucaoMinutos", "35")
                        .param("funcionarioResponsavelId", "999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/atividades?membroId=10&dataInicial=2026-11-12&dataFinal=2026-11-12"))
                .andExpect(flash().attribute("sucesso", "Atividade registrada com sucesso."));

        var captor = org.mockito.ArgumentCaptor.forClass(HistoricoAtividade.class);
        verify(historicoService).registrar(captor.capture(), eq(ID_MEMBRO), eq(ID_FUNCIONARIO));
        HistoricoAtividade atividade = captor.getValue();
        assertEquals("Aula de bicicleta", atividade.getAtividade());
        assertEquals(DATA_ATIVIDADE, atividade.getDataAtividade());
        assertEquals(35, atividade.getTempoExecucaoMinutos());
    }

    @Test
    void rejeitaTodosOsCamposObrigatoriosSemChamarOServico() throws Exception {
        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", "")
                        .param("atividade", " ")
                        .param("dataAtividade", "")
                        .param("tempoExecucaoMinutos", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("atividades/formulario"))
                .andExpect(model().attributeHasFieldErrors("atividadeForm",
                        "membroId", "atividade", "dataAtividade", "tempoExecucaoMinutos"))
                .andExpect(model().attribute("membros", membros));

        verify(historicoService, never()).registrar(any(), any(), any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5"})
    void rejeitaDuracaoNaoPositiva(String duracao) throws Exception {
        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", ID_MEMBRO.toString())
                        .param("atividade", "Aula de bicicleta")
                        .param("dataAtividade", DATA_ATIVIDADE.toString())
                        .param("tempoExecucaoMinutos", duracao))
                .andExpect(status().isOk())
                .andExpect(view().name("atividades/formulario"))
                .andExpect(model().attributeHasFieldErrors(
                        "atividadeForm", "tempoExecucaoMinutos"));

        verify(historicoService, never()).registrar(any(), any(), any());
    }

    @Test
    void rejeitaDuracaoQueNaoSejaInteiroComMensagemClara() throws Exception {
        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", ID_MEMBRO.toString())
                        .param("atividade", "Aula de bicicleta")
                        .param("dataAtividade", DATA_ATIVIDADE.toString())
                        .param("tempoExecucaoMinutos", "abc"))
                .andExpect(status().isOk())
                .andExpect(view().name("atividades/formulario"))
                .andExpect(model().attributeHasFieldErrors(
                        "atividadeForm", "tempoExecucaoMinutos"));

        verify(historicoService, never()).registrar(any(), any(), any());
    }

    @Test
    void rejeitaMembroInexistenteEExibeErroSemSalvar() throws Exception {
        when(historicoService.registrar(any(HistoricoAtividade.class), eq(404L), eq(ID_FUNCIONARIO)))
                .thenThrow(new IllegalArgumentException("Membro não encontrado."));

        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", "404")
                        .param("atividade", "Aula de bicicleta")
                        .param("dataAtividade", DATA_ATIVIDADE.toString())
                        .param("tempoExecucaoMinutos", "35"))
                .andExpect(status().isOk())
                .andExpect(view().name("atividades/formulario"))
                .andExpect(model().attributeHasFieldErrors("atividadeForm", "membroId"));

        verify(historicoService).registrar(any(HistoricoAtividade.class), eq(404L), eq(ID_FUNCIONARIO));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-1"})
    void rejeitaReferenciaDeMembroInvalidaAntesDeSalvar(String referencia) throws Exception {
        mockMvc.perform(post("/atividades/nova")
                        .param("membroId", referencia)
                        .param("atividade", "Aula de bicicleta")
                        .param("dataAtividade", DATA_ATIVIDADE.toString())
                        .param("tempoExecucaoMinutos", "35"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("atividadeForm", "membroId"));

        verify(historicoService, never()).registrar(any(), any(), any());
    }

    private void autenticarFuncionario() {
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                FUNCIONARIO, null, List.of());
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
    }
}
