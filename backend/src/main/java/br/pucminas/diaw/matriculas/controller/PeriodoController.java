package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import br.pucminas.diaw.matriculas.dto.PeriodoDtos.PeriodoRequest;
import br.pucminas.diaw.matriculas.service.PeriodoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periodos")
public class PeriodoController {

    private final PeriodoService periodoService;

    public PeriodoController(PeriodoService periodoService) {
        this.periodoService = periodoService;
    }

    @GetMapping
    public List<PeriodoMatricula> listar() {
        return periodoService.listar();
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<PeriodoMatricula> criar(@Valid @RequestBody PeriodoRequest req) {
        return ResponseEntity.ok(periodoService.criar(req));
    }

    @PatchMapping("/{id}/abrir")
    @PreAuthorize("hasRole('SECRETARIA')")
    public PeriodoMatricula abrir(@PathVariable String id) {
        return periodoService.abrir(id);
    }

    /** Fecha o período e processa a ativação/cancelamento das disciplinas. */
    @PatchMapping("/{id}/fechar")
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<Disciplina> fechar(@PathVariable String id) {
        return periodoService.fecharEProcessar(id);
    }
}
