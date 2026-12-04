package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.domain.Aluno;
import br.pucminas.diaw.matriculas.domain.Professor;
import br.pucminas.diaw.matriculas.domain.Secretaria;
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
        Usuario u = instanciarPorPerfil(req);
        u.setNome(req.nome());
        u.setLogin(req.login());
        u.setSenha(passwordEncoder.encode(req.senha()));
        return toResponse(usuarioRepository.save(u));
    }

    /** Cria a subclasse concreta de {@link Usuario} de acordo com o perfil informado. */
    private Usuario instanciarPorPerfil(CriarUsuarioRequest req) {
        if (req.role() == null) {
            throw new RegraNegocioException("O perfil (role) é obrigatório.");
        }
        return switch (req.role()) {
            case ALUNO -> {
                Aluno a = new Aluno();
                a.setMatricula(req.matricula());
                a.setCursoId(req.cursoId());
                yield a;
            }
            case PROFESSOR -> {
                Professor p = new Professor();
                p.setRegistro(req.registro());
                yield p;
            }
            case SECRETARIA -> {
                Secretaria s = new Secretaria();
                s.setSetor(req.setor());
                yield s;
            }
        };
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(UsuarioService::toResponse).toList();
    }

    public List<UsuarioResponse> listarPorRole(Role role) {
        return usuarioRepository.findAll().stream()
                .filter(u -> u.getRole() == role)
                .map(UsuarioService::toResponse)
                .toList();
    }

    public Usuario buscarEntidade(String id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: " + id));
    }

    public UsuarioResponse buscar(String id) {
        return toResponse(buscarEntidade(id));
    }

    public static UsuarioResponse toResponse(Usuario u) {
        String matricula = null, cursoId = null, registro = null, setor = null;
        if (u instanceof Aluno a) {
            matricula = a.getMatricula();
            cursoId = a.getCursoId();
        } else if (u instanceof Professor p) {
            registro = p.getRegistro();
        } else if (u instanceof Secretaria s) {
            setor = s.getSetor();
        }
        return new UsuarioResponse(
                u.getId(), u.getNome(), u.getLogin(), u.getRole(),
                matricula, cursoId, registro, setor);
    }
}
