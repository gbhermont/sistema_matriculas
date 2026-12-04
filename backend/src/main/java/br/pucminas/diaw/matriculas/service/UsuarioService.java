package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.Usuario;
import br.pucminas.diaw.matriculas.domain.enums.Role;
import br.pucminas.diaw.matriculas.dto.UsuarioDtos.CriarUsuarioRequest;
import br.pucminas.diaw.matriculas.dto.UsuarioDtos.UsuarioResponse;
import br.pucminas.diaw.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse criar(CriarUsuarioRequest req) {
        if (usuarioRepository.existsByLogin(req.login())) {
            throw new RegraNegocioException("Já existe um usuário com o login '" + req.login() + "'.");
        }
        Usuario u = new Usuario();
        u.setNome(req.nome());
        u.setLogin(req.login());
        u.setSenha(passwordEncoder.encode(req.senha()));
        u.setRole(req.role());
        u.setMatricula(req.matricula());
        u.setCursoId(req.cursoId());
        u.setRegistro(req.registro());
        u.setSetor(req.setor());
        return toResponse(usuarioRepository.save(u));
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioService::toResponse).toList();
    }

    public List<UsuarioResponse> listarPorRole(Role role) {
        return usuarioRepository.findByRole(role).stream().map(UsuarioService::toResponse).toList();
    }

    public Usuario buscarEntidade(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }

    public UsuarioResponse buscar(String id) {
        return toResponse(buscarEntidade(id));
    }

    public static UsuarioResponse toResponse(Usuario u) {
        return new UsuarioResponse(
                u.getId(), u.getNome(), u.getLogin(), u.getRole(),
                u.getMatricula(), u.getCursoId(), u.getRegistro(), u.getSetor());
    }
}
