package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.domain.Curso;
import br.pucminas.diaw.matriculas.dto.CursoDtos.CursoRequest;
import br.pucminas.diaw.matriculas.service.CursoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public List<Curso> listar() {
        return cursoService.listar();
    }

    @GetMapping("/{id}")
    public Curso buscar(@PathVariable String id) {
        return cursoService.buscar(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<Curso> criar(@Valid @RequestBody CursoRequest req) {
        return ResponseEntity.ok(cursoService.criar(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public Curso atualizar(@PathVariable String id, @Valid @RequestBody CursoRequest req) {
        return cursoService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        cursoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
