package br.pucminas.diaw.matriculas.config;

import br.pucminas.diaw.matriculas.domain.Aluno;
import br.pucminas.diaw.matriculas.domain.Curso;
import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import br.pucminas.diaw.matriculas.domain.Professor;
import br.pucminas.diaw.matriculas.domain.Secretaria;
import br.pucminas.diaw.matriculas.domain.Usuario;
import br.pucminas.diaw.matriculas.repository.CursoRepository;
import br.pucminas.diaw.matriculas.repository.DisciplinaRepository;
import br.pucminas.diaw.matriculas.repository.PeriodoMatriculaRepository;
import br.pucminas.diaw.matriculas.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Popula dados iniciais quando o banco está vazio: um usuário de cada perfil,
 * um curso com disciplinas e um período de matrícula aberto. Facilita a demonstração.
 */
@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      CursoRepository cursoRepository,
                      DisciplinaRepository disciplinaRepository,
                      PeriodoMatriculaRepository periodoRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.periodoRepository = periodoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        log.info("Banco vazio: populando dados iniciais de demonstração...");

        Secretaria secretaria = new Secretaria();
        preencher(secretaria, "Secretaria Central", "secretaria");
        secretaria.setSetor("Secretaria Acadêmica");
        usuarioRepository.save(secretaria);

        Professor professor = new Professor();
        preencher(professor, "Prof. João Aramuni", "professor");
        professor.setRegistro("PROF-001");
        professor = usuarioRepository.save(professor);

        Curso curso = cursoRepository.save(Curso.builder()
                .nome("Engenharia de Software")
                .creditos(240)
                .build());

        Aluno aluno = new Aluno();
        preencher(aluno, "Aluno Exemplo", "aluno");
        aluno.setMatricula("2026001");
        aluno.setCursoId(curso.getId());
        usuarioRepository.save(aluno);

        List<String> nomes = List.of(
                "Desenvolvimento e Integração de Aplicações Web",
                "Arquitetura de Software",
                "Banco de Dados",
                "Programação Orientada a Objetos",
                "Engenharia de Requisitos",
                "Testes de Software");
        int i = 1;
        for (String nome : nomes) {
            Disciplina d = disciplinaRepository.save(Disciplina.builder()
                    .nome(nome)
                    .codigo(String.format("DISC%03d", i++))
                    .creditos(4)
                    .cursoId(curso.getId())
                    .professorId(professor.getId())
                    .build());
            curso.getDisciplinaIds().add(d.getId());
        }
        cursoRepository.save(curso);

        periodoRepository.save(PeriodoMatricula.builder()
                .semestre("2026/1")
                .dataInicio(LocalDate.now().minusDays(1))
                .dataFim(LocalDate.now().plusDays(30))
                .aberto(true)
                .build());

        log.info("Dados iniciais criados. Logins: secretaria/123456, professor/123456, aluno/123456");
    }

    private void preencher(Usuario u, String nome, String login) {
        u.setNome(nome);
        u.setLogin(login);
        u.setSenha(passwordEncoder.encode("123456"));
    }
}
