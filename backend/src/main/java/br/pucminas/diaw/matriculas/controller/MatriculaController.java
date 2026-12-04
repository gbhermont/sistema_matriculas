package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.MatriculaDtos.MatricularRequest;
import br.pucminas.diaw.matriculas.dto.MatriculaDtos.MatriculaResponse;
import br.pucminas.diaw.matriculas.security.AuthUtils;
import br.pucminas.diaw.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    /** Aluno se matricula em uma disciplina no período aberto. */
    @PostMapping
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<MatriculaResponse> matricular(@Valid @RequestBody MatricularRequest req) {
        String alunoId = AuthUtils.idUsuarioLogado();
        return ResponseEntity.ok(matriculaService.matricular(alunoId, req.disciplinaId(), req.tipo()));
    }

    /** Aluno lista suas matrículas no período aberto (ou histórico, se não houver período). */
    @GetMapping("/minhas")
    @PreAuthorize("hasRole('ALUNO')")
    public List<MatriculaResponse> minhas() {
        return matriculaService.minhasMatriculas(AuthUtils.idUsuarioLogado());
    }

    /** Aluno cancela uma de suas matrículas no período aberto. */
    @DeleteMapping("/{matriculaId}")
    @PreAuthorize("hasRole('ALUNO')")
    public ResponseEntity<Void> cancelar(@PathVariable String matriculaId) {
        matriculaService.cancelar(AuthUtils.idUsuarioLogado(), matriculaId);
        return ResponseEntity.noContent().build();
    }
}
