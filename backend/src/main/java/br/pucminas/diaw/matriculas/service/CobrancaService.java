package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.NotificacaoCobranca;
import br.pucminas.diaw.matriculas.repository.NotificacaoCobrancaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Simula o sistema de cobrança. Ao concretizar uma matrícula, o sistema de matrículas
 * notifica este serviço para que o aluno possa ser cobrado pelas disciplinas do semestre.
 */
@Service
public class CobrancaService {

    private static final Logger log = LoggerFactory.getLogger(CobrancaService.class);

    /** Valor base cobrado por disciplina (simulação). */
    private static final double VALOR_POR_DISCIPLINA = 500.0;

    private final NotificacaoCobrancaRepository notificacaoRepository;

    public CobrancaService(NotificacaoCobrancaRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    public NotificacaoCobranca notificar(String alunoId, String disciplinaId, String periodoId) {
        NotificacaoCobranca notificacao = NotificacaoCobranca.builder()
                .alunoId(alunoId)
                .disciplinaId(disciplinaId)
                .periodoId(periodoId)
                .valor(VALOR_POR_DISCIPLINA)
                .build();
        notificacao = notificacaoRepository.save(notificacao);
        log.info("Cobrança notificada: aluno={} disciplina={} periodo={} valor={}",
                alunoId, disciplinaId, periodoId, VALOR_POR_DISCIPLINA);
        return notificacao;
    }

    public List<NotificacaoCobranca> listarPorAluno(String alunoId) {
        return notificacaoRepository.findByAlunoId(alunoId);
    }
}
