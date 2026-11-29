package br.edu.unisul.vigor.controller;

import br.edu.unisul.vigor.dto.RegistroAtividadeForm;
import br.edu.unisul.vigor.model.HistoricoAtividade;
import br.edu.unisul.vigor.security.FuncionarioPrincipal;
import br.edu.unisul.vigor.service.HistoricoAtividadeService;
import br.edu.unisul.vigor.service.MembroService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import org.springframework.beans.PropertyAccessException;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.DefaultBindingErrorProcessor;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class AtividadeController {

    private static final int TAMANHO_PAGINA = 10;

    private static final String MENSAGEM_MEMBRO_OBRIGATORIO =
            "Selecione um membro para consultar o histórico de atividades.";
    private static final String MENSAGEM_REFERENCIA_MEMBRO_INVALIDA =
            "A referência do membro é inválida. Selecione um membro cadastrado.";
    private static final String MENSAGEM_MEMBRO_NAO_ENCONTRADO = "Membro não encontrado.";

    private final HistoricoAtividadeService historicoAtividadeService;
    private final MembroService membroService;

    public AtividadeController(
            HistoricoAtividadeService historicoAtividadeService,
            MembroService membroService) {
        this.historicoAtividadeService = historicoAtividadeService;
        this.membroService = membroService;
    }

    @InitBinder("atividadeForm")
    public void configurarFormulario(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, "atividade", new StringTrimmerEditor(false));
        binder.registerCustomEditor(Integer.class, "tempoExecucaoMinutos", new PropertyEditorSupport() {
            @Override
            public void setAsText(String valor) {
                if (valor == null || valor.isBlank()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(Integer.valueOf(valor.strip()));
                } catch (NumberFormatException excecao) {
                    throw new IllegalArgumentException(
                            "Informe o tempo em minutos como um número inteiro positivo.", excecao);
                }
            }
        });
        binder.registerCustomEditor(LocalDate.class, "dataAtividade", new PropertyEditorSupport() {
            @Override
            public void setAsText(String valor) {
                if (valor == null || valor.isBlank()) {
                    setValue(null);
                    return;
                }
                try {
                    setValue(LocalDate.parse(valor.strip()));
                } catch (RuntimeException excecao) {
                    throw new IllegalArgumentException("Informe uma data válida.", excecao);
                }
            }
        });
        binder.setAllowedFields(
                "membroId", "atividade", "dataAtividade", "tempoExecucaoMinutos");
        binder.setBindingErrorProcessor(new DefaultBindingErrorProcessor() {
            @Override
            public void processPropertyAccessException(
                    PropertyAccessException excecao, BindingResult resultado) {
                String campo = excecao.getPropertyChangeEvent().getPropertyName();
                String mensagem = switch (campo) {
                    case "dataAtividade" -> "Informe uma data válida.";
                    case "tempoExecucaoMinutos" ->
                            "Informe o tempo em minutos como um número inteiro positivo.";
                    default -> null;
                };
                if (mensagem == null) {
                    super.processPropertyAccessException(excecao, resultado);
                    return;
                }
                String[] codigos = resultado.resolveMessageCodes("typeMismatch", campo);
                resultado.addError(new FieldError(
                        resultado.getObjectName(),
                        campo,
                        excecao.getPropertyChangeEvent().getNewValue(),
                        true,
                        codigos,
                        null,
                        mensagem));
            }
        });
    }

    @GetMapping("/atividades/nova")
    public String nova(
            Model model,
            @AuthenticationPrincipal FuncionarioPrincipal funcionario) {
        prepararFormulario(model, new RegistroAtividadeForm(), nomeFuncionario(funcionario));
        return "atividades/formulario";
    }

    @PostMapping("/atividades/nova")
    public String registrar(
            @Valid @ModelAttribute("atividadeForm") RegistroAtividadeForm formulario,
            BindingResult resultado,
            Model model,
            RedirectAttributes atributos,
            @AuthenticationPrincipal FuncionarioPrincipal funcionario) {
        Long membroId = interpretarMembroId(formulario.getMembroId(), resultado);
        if (funcionario == null || funcionario.getId() == null) {
            resultado.reject("atividade.funcionario.autenticado", "Funcionário autenticado não identificado.");
        }
        if (resultado.hasErrors()) {
            prepararFormulario(model, formulario, nomeFuncionario(funcionario));
            return "atividades/formulario";
        }

        HistoricoAtividade atividade = new HistoricoAtividade();
        atividade.setAtividade(formulario.getAtividade());
        atividade.setDataAtividade(formulario.getDataAtividade());
        atividade.setTempoExecucaoMinutos(formulario.getTempoExecucaoMinutos());

        try {
            historicoAtividadeService.registrar(atividade, membroId, funcionario.getId());
        } catch (ConstraintViolationException excecao) {
            adicionarViolacoes(resultado, excecao);
            prepararFormulario(model, formulario, nomeFuncionario(funcionario));
            return "atividades/formulario";
        } catch (IllegalArgumentException excecao) {
            tratarErroDeRegistro(resultado, excecao);
            prepararFormulario(model, formulario, nomeFuncionario(funcionario));
            return "atividades/formulario";
        }

        atributos.addFlashAttribute("sucesso", "Atividade registrada com sucesso.");
        return "redirect:/atividades?membroId=" + membroId
                + "&dataInicial=" + formulario.getDataAtividade()
                + "&dataFinal=" + formulario.getDataAtividade();
    }

    @GetMapping("/atividades")
    public String listar(
            @RequestParam(name = "membroId", required = false) String membroId,
            @RequestParam(required = false, name = "q") String busca,
            @RequestParam(name = "dataInicial", required = false) String dataInicial,
            @RequestParam(name = "dataFinal", required = false) String dataFinal,
            @RequestParam(name = "pagina", required = false, defaultValue = "0") int pagina,
            Model model) {
        List<HistoricoAtividade> atividades = List.of();
        String erro = null;
        Long membroSelecionadoId = null;
        LocalDate inicio = null;
        LocalDate fim = null;
        String termoBusca = busca == null ? "" : busca.strip();
        boolean consultaExecutada = false;
        boolean membroSemAtividades = false;
        boolean membroEncontrado = false;
        boolean referenciaMembroValida = false;
        Page<HistoricoAtividade> paginaAtividades = Page.empty(
                PageRequest.of(Math.max(0, pagina), TAMANHO_PAGINA));

        if (membroId == null || membroId.isBlank()) {
            erro = MENSAGEM_MEMBRO_OBRIGATORIO;
        } else {
            try {
                membroSelecionadoId = interpretarId(membroId);
                referenciaMembroValida = true;
            } catch (NumberFormatException excecao) {
                erro = MENSAGEM_REFERENCIA_MEMBRO_INVALIDA;
            }
        }

        try {
            inicio = interpretarData(dataInicial);
            fim = interpretarData(dataFinal);
        } catch (DateTimeParseException excecao) {
            if (erro == null) {
                erro = "Informe um período válido.";
            }
        }

        if (erro == null && inicio != null && fim != null && inicio.isAfter(fim)) {
            erro = "A data inicial não pode ser posterior à data final.";
        }

        if (erro == null) {
            try {
                paginaAtividades = historicoAtividadeService.consultarPaginado(
                        membroSelecionadoId, termoBusca, inicio, fim,
                        PageRequest.of(Math.max(0, pagina), TAMANHO_PAGINA));
                atividades = paginaAtividades.getContent();
                consultaExecutada = true;
                membroEncontrado = true;
                membroSemAtividades = atividades.isEmpty()
                        && !historicoAtividadeService.possuiAtividadesPorMembro(membroSelecionadoId);
            } catch (IllegalArgumentException excecao) {
                erro = MENSAGEM_MEMBRO_NAO_ENCONTRADO.equals(excecao.getMessage())
                        ? excecao.getMessage()
                        : "Não foi possível aplicar os filtros informados.";
            }
        }

        model.addAttribute("moduloAtivo", "atividades");
        model.addAttribute("membros", membroService.listarTodos());
        model.addAttribute("atividades", atividades);
        model.addAttribute("paginaAtual", paginaAtividades.getNumber());
        model.addAttribute("totalPaginas", paginaAtividades.getTotalPages());
        model.addAttribute("membroSelecionadoId", membroSelecionadoId);
        model.addAttribute("membroIdInformado", membroId == null ? "" : membroId);
        model.addAttribute("referenciaMembroValida", referenciaMembroValida);
        model.addAttribute("referenciaMembroEncontrada", membroEncontrado);
        model.addAttribute("consultaExecutada", consultaExecutada);
        model.addAttribute("membroSemAtividades", membroSemAtividades);
        model.addAttribute("busca", busca == null ? "" : busca);
        model.addAttribute("dataInicial", dataInicial == null ? "" : dataInicial);
        model.addAttribute("dataFinal", dataFinal == null ? "" : dataFinal);
        model.addAttribute("erro", erro);
        return "atividades/lista";
    }

    private Long interpretarId(String valor) {
        long id = Long.parseLong(valor);
        if (id <= 0) {
            throw new NumberFormatException("ID deve ser positivo.");
        }
        return id;
    }

    private LocalDate interpretarData(String valor) {
        return valor == null || valor.isBlank() ? null : LocalDate.parse(valor);
    }

    private Long interpretarMembroId(String membroId, BindingResult resultado) {
        if (membroId == null || membroId.isBlank()) {
            return null;
        }
        try {
            long id = Long.parseLong(membroId.strip());
            if (id <= 0) {
                throw new NumberFormatException("ID deve ser positivo.");
            }
            return id;
        } catch (NumberFormatException excecao) {
            resultado.rejectValue(
                    "membroId", "atividade.membro.invalido", "Selecione um membro cadastrado.");
            return null;
        }
    }

    private void prepararFormulario(
            Model model, RegistroAtividadeForm formulario, String nomeFuncionario) {
        model.addAttribute("atividadeForm", formulario);
        model.addAttribute("membros", membroService.listarTodos());
        model.addAttribute("funcionarioResponsavelNome", nomeFuncionario);
    }

    private String nomeFuncionario(FuncionarioPrincipal funcionario) {
        return funcionario == null ? "" : funcionario.getNome();
    }

    private void tratarErroDeRegistro(BindingResult resultado, IllegalArgumentException excecao) {
        if ("Membro não encontrado.".equals(excecao.getMessage())
                || "O membro é obrigatório.".equals(excecao.getMessage())) {
            resultado.rejectValue(
                    "membroId", "atividade.membro.invalido", "Selecione um membro cadastrado.");
        } else if ("Funcionário responsável não encontrado.".equals(excecao.getMessage())
                || "O funcionário responsável é obrigatório.".equals(excecao.getMessage())) {
            resultado.reject("atividade.funcionario.invalido",
                    "Não foi possível identificar o funcionário autenticado.");
        } else {
            resultado.reject("atividade.invalida",
                    "Não foi possível registrar a atividade. Confira os dados informados.");
        }
    }

    private void adicionarViolacoes(
            BindingResult resultado, ConstraintViolationException excecao) {
        for (ConstraintViolation<?> violacao : excecao.getConstraintViolations()) {
            String campo = violacao.getPropertyPath().toString();
            switch (campo) {
                case "atividade", "dataAtividade", "tempoExecucaoMinutos" ->
                        resultado.rejectValue(campo, "atividade.invalida", violacao.getMessage());
                case "membro" -> resultado.rejectValue(
                        "membroId", "atividade.membro.invalido", violacao.getMessage());
                case "funcionarioResponsavel" -> resultado.reject(
                        "atividade.funcionario.invalido", violacao.getMessage());
                default -> resultado.reject("atividade.invalida",
                        "Não foi possível registrar a atividade. Confira os dados informados.");
            }
        }
    }
}
