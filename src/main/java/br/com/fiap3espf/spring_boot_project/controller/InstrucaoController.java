package br.com.fiap3espf.spring_boot_project.controller;

import br.com.fiap3espf.spring_boot_project.domain.instrucao.AgendaDeInstrucoes;
import br.com.fiap3espf.spring_boot_project.domain.instrucao.DadosAgendamentoInstrucao;
import br.com.fiap3espf.spring_boot_project.domain.instrucao.DadosCancelamento;
import br.com.fiap3espf.spring_boot_project.domain.instrucao.DadosDetalhamentoInstrucao;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/instrucoes")
public class InstrucaoController {

    @Autowired
    private AgendaDeInstrucoes agenda;

    // ✅ Endpoint de agendamento
    @PostMapping
    public ResponseEntity agendarInstrucao(@RequestBody @Valid DadosAgendamentoInstrucao dados) {
        DadosDetalhamentoInstrucao dto = agenda.agendar(dados);
        return ResponseEntity.ok(dto);
    }

    // ✅ NOVO: Endpoint de cancelamento (Checkpoint 3)
    @PutMapping("/cancelar")
    public ResponseEntity cancelarInstrucao(@RequestBody @Valid DadosCancelamento dados) {
        agenda.cancelar(dados);
        return ResponseEntity.noContent().build();
    }
}
