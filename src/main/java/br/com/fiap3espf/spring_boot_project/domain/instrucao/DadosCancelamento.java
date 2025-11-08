package br.com.fiap3espf.spring_boot_project.domain.instrucao;
import jakarta.validation.constraints.NotNull;

public record DadosCancelamento( @NotNull
                                 Long idInstrucao,

                                 @NotNull
                                 String motivo) {
}
