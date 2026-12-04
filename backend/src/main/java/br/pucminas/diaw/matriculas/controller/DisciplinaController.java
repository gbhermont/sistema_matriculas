package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.DisciplinaDtos.DisciplinaRequest;
import br.pucminas.diaw.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.diaw.matriculas.dto.MatriculaDtos.AlunoMatriculadoResponse;
import br.pucminas.diaw.matriculas.service.DisciplinaService;
import br.pucminas.diaw.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;
    private final MatriculaService matriculaService;

    public DisciplinaController(DisciplinaService disciplinaService, MatriculaService matriculaService) {
        this.disciplinaService = disciplinaService;
        this.matriculaService = matriculaService;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return disciplinaService.listar();
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable String id) {
        return disciplinaService.buscar(id);
    }

    @GetMapping("/professor/{professorId}")
    @PreAuthorize("hasAnyRole('PROFESSOR','SECRETARIA')")
    public List<DisciplinaResponse> porProfessor(@PathVariable String professorId) {
        return disciplinaService.listarPorProfessor(professorId);
    }

    /** Professor (ou secretaria) consulta os alunos matriculados em uma disciplina. */
    @GetMapping("/{id}/alunos")
    @PreAuthorize("hasAnyRole('PROFESSOR','SECRETARIA')")
    public List<AlunoMatriculadoResponse> alunos(@PathVariable String id) {
        return matriculaService.alunosDaDisciplina(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<DisciplinaResponse> criar(@Valid @RequestBody DisciplinaRequest req) {
        return ResponseEntity.ok(disciplinaService.criar(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest req) {
        return disciplinaService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        disciplinaService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
