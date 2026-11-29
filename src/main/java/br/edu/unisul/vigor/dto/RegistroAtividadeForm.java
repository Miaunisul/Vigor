package br.edu.unisul.vigor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class RegistroAtividadeForm {

    @NotBlank(message = "Selecione um membro cadastrado.")
    private String membroId;

    @NotBlank(message = "Informe o nome da atividade.")
    private String atividade;

    @NotNull(message = "Informe a data em que a atividade foi realizada.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataAtividade;

    @NotNull(message = "Informe o tempo de execução em minutos.")
    @Positive(message = "O tempo de execução deve ser um número positivo.")
    private Integer tempoExecucaoMinutos;

    public String getMembroId() {
        return membroId;
    }

    public void setMembroId(String membroId) {
        this.membroId = membroId;
    }

    public String getAtividade() {
        return atividade;
    }

    public void setAtividade(String atividade) {
        this.atividade = atividade;
    }

    public LocalDate getDataAtividade() {
        return dataAtividade;
    }

    public void setDataAtividade(LocalDate dataAtividade) {
        this.dataAtividade = dataAtividade;
    }

    public Integer getTempoExecucaoMinutos() {
        return tempoExecucaoMinutos;
    }

    public void setTempoExecucaoMinutos(Integer tempoExecucaoMinutos) {
        this.tempoExecucaoMinutos = tempoExecucaoMinutos;
    }
}
