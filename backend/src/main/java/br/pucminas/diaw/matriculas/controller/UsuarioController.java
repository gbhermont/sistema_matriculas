package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import br.pucminas.diaw.matriculas.dto.UsuarioDtos.CriarUsuarioRequest;
import br.pucminas.diaw.matriculas.dto.UsuarioDtos.UsuarioResponse;
import br.pucminas.diaw.matriculas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public List<UsuarioResponse> listar(@RequestParam(required = false) Role role) {
        return role == null ? usuarioService.listar() : usuarioService.listarPorRole(role);
    }

    @PostMapping
    @PreAuthorize("hasRole('SECRETARIA')")
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody CriarUsuarioRequest req) {
        return ResponseEntity.ok(usuarioService.criar(req));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('SECRETARIA')")
    public UsuarioResponse buscar(@PathVariable String id) {
        return usuarioService.buscar(id);
    }
}
