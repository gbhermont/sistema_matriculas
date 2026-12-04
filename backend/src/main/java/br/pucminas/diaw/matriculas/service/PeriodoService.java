package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import br.pucminas.diaw.matriculas.domain.enums.StatusDisciplina;
import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.dto.PeriodoDtos.PeriodoRequest;
import br.pucminas.diaw.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.MatriculaRepository;
import br.pucminas.diaw.matriculas.repository.PeriodoMatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PeriodoService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;

    public PeriodoService(PeriodoMatriculaRepository periodoRepository,
                          DisciplinaRepository disciplinaRepository,
                          MatriculaRepository matriculaRepository) {
        this.periodoRepository = periodoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public PeriodoMatricula criar(PeriodoRequest req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new RegraNegocioException("A data de fim não pode ser anterior à data de início.");
        }
        PeriodoMatricula periodo = PeriodoMatricula.builder()
                .semestre(req.semestre())
                .dataInicio(req.dataInicio())
                .dataFim(req.dataFim())
                .aberto(false)
                .build();
        return periodoRepository.save(periodo);
    }

    public List<PeriodoMatricula> listar() {
        return periodoRepository.findAll();
    }

    public PeriodoMatricula buscar(String id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período não encontrado: " + id));
    }

    public PeriodoMatricula abrir(String id) {
        PeriodoMatricula periodo = buscar(id);
        periodo.setAberto(true);
        return periodoRepository.save(periodo);
    }

    /**
     * Fecha o período e processa o resultado das disciplinas:
     * disciplinas com pelo menos {@code minimoParaAtivar} matrículas ativas tornam-se ATIVA;
     * as demais são CANCELADA.
     */
    public List<Disciplina> fecharEProcessar(String id) {
        PeriodoMatricula periodo = buscar(id);
        periodo.setAberto(false);
        periodoRepository.save(periodo);

        List<Disciplina> disciplinas = disciplinaRepository.findAll();
        for (Disciplina d : disciplinas) {
            // Processa apenas disciplinas da oferta corrente (ainda não decididas).
            if (d.getStatus() != StatusDisciplina.PLANEJADA && d.getStatus() != StatusDisciplina.ENCERRADA) {
                continue;
            }
            long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
            if (inscritos >= d.getMinimoParaAtivar()) {
                d.setStatus(StatusDisciplina.ATIVA);
            } else {
                d.setStatus(StatusDisciplina.CANCELADA);
            }
            disciplinaRepository.save(d);
        }
        return disciplinas;
    }

    public PeriodoMatricula periodoAbertoAtual() {
        return periodoRepository.findByAberto(true).stream().findFirst()
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrícula aberto no momento."));
    }
}
