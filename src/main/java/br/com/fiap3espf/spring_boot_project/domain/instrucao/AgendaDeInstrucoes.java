package br.com.fiap3espf.spring_boot_project.domain.instrucao;

import br.com.fiap3espf.spring_boot_project.domain.aluno.Aluno;
import br.com.fiap3espf.spring_boot_project.domain.aluno.AlunoRepository;
import br.com.fiap3espf.spring_boot_project.domain.instrucao.validacoes.ValidadorAgendamentoInstrucao;
import br.com.fiap3espf.spring_boot_project.domain.instrutor.Instrutor;
import br.com.fiap3espf.spring_boot_project.domain.instrutor.InstrutorRepository;
import br.com.fiap3espf.spring_boot_project.infra.exception.ValidacaoException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgendaDeInstrucoes {

    @Autowired
    private InstrucaoRepository instrucaoRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private InstrutorRepository instrutorRepository;

    @Autowired
    private List<ValidadorAgendamentoInstrucao> validadoresAgendamento;

    @Transactional
    public DadosDetalhamentoInstrucao agendar(DadosAgendamentoInstrucao dados) {
        if(!alunoRepository.existsById(dados.idAluno())) {
            throw new ValidacaoException("ID do aluno informado não existe!");
        }
        if(dados.idInstrutor() != null && !instrutorRepository.existsById(dados.idInstrutor())) {
            throw new ValidacaoException("ID do instrutor informado não existe!");
        }

        validadoresAgendamento.forEach(v -> v.validar(dados));

        Aluno aluno = alunoRepository.getReferenceById(dados.idAluno());
        Instrutor instrutor = escolherInstrutor(dados);
        if(instrutor == null) {
            throw new ValidacaoException("Não existe instrutor disponível na data / hora.");
        }

        Instrucao instrucao = new Instrucao(null, aluno, instrutor, dados.data());
        instrucaoRepository.save(instrucao);

        return new DadosDetalhamentoInstrucao(instrucao);
    }

    private Instrutor escolherInstrutor(DadosAgendamentoInstrucao dados) {
        if(dados.idInstrutor() != null) {
            return instrutorRepository.getReferenceById(dados.idInstrutor());
        }
        if(dados.especialidade() == null) {
            throw new ValidacaoException("Especialidade é obrigatória, quando o instrutor não for informado.");
        }
        return instrutorRepository.escolherInstrutorAleatorioLivreNaData(dados.especialidade(), dados.data());
    }


    @Transactional
    public void cancelar(DadosCancelamento dados) {

        var instrucao = instrucaoRepository.getReferenceById(dados.idInstrucao());


        if (!instrucao.getAtivo()) {
            throw new ValidacaoException("A instrução já está cancelada!");
        }


        instrucao.cancelar(dados.motivo());
    }
}