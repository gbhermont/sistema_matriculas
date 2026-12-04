package br.pucminas.diaw.matriculas.controller;

import br.pucminas.diaw.matriculas.dto.AuthDtos.LoginRequest;
import br.pucminas.diaw.matriculas.dto.AuthDtos.LoginResponse;
import br.pucminas.diaw.matriculas.dto.UsuarioDtos.UsuarioResponse;
import br.pucminas.diaw.matriculas.security.AuthUtils;
import br.pucminas.diaw.matriculas.service.AuthService;
import br.pucminas.diaw.matriculas.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> me() {
        return ResponseEntity.ok(UsuarioService.toResponse(AuthUtils.usuarioLogado().getUsuario()));
    }
}
