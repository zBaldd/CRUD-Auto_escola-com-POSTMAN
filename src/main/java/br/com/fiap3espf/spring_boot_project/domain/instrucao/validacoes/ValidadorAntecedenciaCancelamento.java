package br.com.fiap3espf.spring_boot_project.domain.instrucao.validacoes;

import br.com.fiap3espf.spring_boot_project.domain.instrucao.InstrucaoRepository;
import br.com.fiap3espf.spring_boot_project.domain.instrucao.DadosCancelamento;
import br.com.fiap3espf.spring_boot_project.infra.exception.ValidacaoException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ValidadorAntecedenciaCancelamento extends ValidadorCancelamentoInstrucao {

    @Autowired
    private InstrucaoRepository repository;

    @Override
    public void validar(DadosCancelamento dados) {

        var instrucao = repository.getReferenceById(dados.idInstrucao());


        var agora = LocalDateTime.now();
        var diferencaEmHoras = Duration.between(agora, instrucao.getData()).toHours();


        if (diferencaEmHoras < 24) {
            throw new ValidacaoException("Instrução somente pode ser cancelada com antecedência mínima de 24 horas.");
        }
    }
}
