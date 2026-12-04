package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.Usuario;
import br.pucminas.diaw.matriculas.dto.AuthDtos.LoginRequest;
import br.pucminas.diaw.matriculas.dto.AuthDtos.LoginResponse;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import br.pucminas.diaw.matriculas.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtService jwtService,
                       UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    public LoginResponse login(LoginRequest req) {
        // Lança BadCredentialsException se login/senha inválidos (tratada no handler global).
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.login(), req.senha()));

        Usuario usuario = usuarioRepository.findByLogin(req.login()).orElseThrow();
        String token = jwtService.gerarToken(
                usuario.getLogin(), usuario.getRole().name(), usuario.getId());

        return new LoginResponse(
                token, "Bearer", usuario.getId(), usuario.getNome(),
                usuario.getLogin(), usuario.getRole());
    }
}
