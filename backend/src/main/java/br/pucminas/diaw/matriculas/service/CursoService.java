package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.Curso;
import br.pucminas.diaw.matriculas.dto.CursoDtos.CursoRequest;
import br.pucminas.diaw.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public Curso criar(CursoRequest req) {
        Curso curso = Curso.builder()
                .nome(req.nome())
                .creditos(req.creditos())
                .build();
        return cursoRepository.save(curso);
    }

    public List<Curso> listar() {
        return cursoRepository.findAll();
    }

    public Curso buscar(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado: " + id));
    }

    public Curso atualizar(String id, CursoRequest req) {
        Curso curso = buscar(id);
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return cursoRepository.save(curso);
    }

    public void remover(String id) {
        Curso curso = buscar(id);
        cursoRepository.delete(curso);
    }
}
