package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.config.AppProperties;
import br.pucminas.diaw.matriculas.domain.Curso;
import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.enums.StatusDisciplina;
import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.dto.DisciplinaDtos.DisciplinaRequest;
import br.pucminas.diaw.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.diaw.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final CursoRepository cursoRepository;
    private final MatriculaRepository matriculaRepository;
    private final AppProperties appProperties;

    public DisciplinaService(DisciplinaRepository disciplinaRepository,
                             CursoRepository cursoRepository,
                             MatriculaRepository matriculaRepository,
                             AppProperties appProperties) {
        this.disciplinaRepository = disciplinaRepository;
        this.cursoRepository = cursoRepository;
        this.matriculaRepository = matriculaRepository;
        this.appProperties = appProperties;
    }

    public DisciplinaResponse criar(DisciplinaRequest req) {
        Disciplina d = Disciplina.builder()
                .nome(req.nome())
                .codigo(req.codigo())
                .creditos(req.creditos())
                .cursoId(req.cursoId())
                .professorId(req.professorId())
                .capacidadeMaxima(appProperties.getMatricula().getCapacidadeMaximaDisciplina())
                .minimoParaAtivar(appProperties.getMatricula().getMinimoParaAtivar())
                .build();
        d = disciplinaRepository.save(d);
        vincularAoCurso(d);
        return toResponse(d);
    }

    private void vincularAoCurso(Disciplina d) {
        if (d.getCursoId() == null) {
            return;
        }
        Curso curso = cursoRepository.findById(d.getCursoId()).orElse(null);
        if (curso != null && !curso.getDisciplinaIds().contains(d.getId())) {
            curso.getDisciplinaIds().add(d.getId());
            cursoRepository.save(curso);
        }
    }

    public List<DisciplinaResponse> listar() {
        return disciplinaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<DisciplinaResponse> listarPorProfessor(String professorId) {
        return disciplinaRepository.findByProfessorId(professorId).stream().map(this::toResponse).toList();
    }

    public Disciplina buscarEntidade(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada: " + id));
    }

    public DisciplinaResponse buscar(String id) {
        return toResponse(buscarEntidade(id));
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest req) {
        Disciplina d = buscarEntidade(id);
        d.setNome(req.nome());
        d.setCodigo(req.codigo());
        d.setCreditos(req.creditos());
        d.setCursoId(req.cursoId());
        d.setProfessorId(req.professorId());
        d = disciplinaRepository.save(d);
        vincularAoCurso(d);
        return toResponse(d);
    }

    public void remover(String id) {
        Disciplina d = buscarEntidade(id);
        disciplinaRepository.delete(d);
    }

    /**
     * Sincroniza o status de lotação da disciplina durante o período de matrículas:
     * marca como ENCERRADA quando atinge a capacidade máxima e reverte para PLANEJADA
     * quando volta a ter vaga. Só atua sobre disciplinas que ainda não foram processadas
     * no fim do período (PLANEJADA/ENCERRADA).
     */
    public void sincronizarLotacao(String disciplinaId) {
        Disciplina d = buscarEntidade(disciplinaId);
        if (d.getStatus() != StatusDisciplina.PLANEJADA && d.getStatus() != StatusDisciplina.ENCERRADA) {
            return;
        }
        long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        StatusDisciplina novo = inscritos >= d.getCapacidadeMaxima()
                ? StatusDisciplina.ENCERRADA
                : StatusDisciplina.PLANEJADA;
        if (novo != d.getStatus()) {
            d.setStatus(novo);
            disciplinaRepository.save(d);
        }
    }

    public DisciplinaResponse toResponse(Disciplina d) {
        long total = matriculaRepository.countByDisciplinaIdAndStatus(d.getId(), StatusMatricula.ATIVA);
        return new DisciplinaResponse(
                d.getId(), d.getNome(), d.getCodigo(), d.getCreditos(), d.getCursoId(), d.getProfessorId(),
                d.getStatus(), d.getCapacidadeMaxima(), d.getMinimoParaAtivar(),
                total, total < d.getCapacidadeMaxima());
    }
}
