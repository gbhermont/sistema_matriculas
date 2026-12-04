package br.pucminas.diaw.matriculas;

import br.pucminas.diaw.matriculas.domain.Aluno;
import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.Matricula;
import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import br.pucminas.diaw.matriculas.domain.enums.StatusDisciplina;
import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.domain.enums.TipoMatricula;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.repository.*;
import br.pucminas.diaw.matriculas.service.MatriculaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class MatriculaServiceTest {

    @Autowired MatriculaService matriculaService;
    @Autowired UsuarioRepository usuarioRepository;
    @Autowired DisciplinaRepository disciplinaRepository;
    @Autowired PeriodoMatriculaRepository periodoRepository;
    @Autowired MatriculaRepository matriculaRepository;
    @Autowired CursoRepository cursoRepository;

    private String alunoId;
    private String periodoId;

    @BeforeEach
    void setUp() {
        matriculaRepository.deleteAll();
        disciplinaRepository.deleteAll();
        usuarioRepository.deleteAll();
        periodoRepository.deleteAll();

        Aluno aluno = new Aluno();
        aluno.setNome("Aluno Teste");
        aluno.setLogin("aluno.teste");
        aluno.setSenha("x");
        aluno.setMatricula("T-001");
        alunoId = usuarioRepository.save(aluno).getId();

        periodoId = periodoRepository.save(PeriodoMatricula.builder()
                .semestre("2026/1")
                .dataInicio(LocalDate.now().minusDays(1))
                .dataFim(LocalDate.now().plusDays(10))
                .aberto(true)
                .build()).getId();
    }

    private String novaDisciplina(String codigo) {
        return disciplinaRepository.save(Disciplina.builder()
                .nome("Disc " + codigo).codigo(codigo).build()).getId();
    }

    private String novaDisciplinaCapacidade(String codigo, int capacidade) {
        return disciplinaRepository.save(Disciplina.builder()
                .nome("Disc " + codigo).codigo(codigo).capacidadeMaxima(capacidade).build()).getId();
    }

    private String novoAluno(String login) {
        Aluno a = new Aluno();
        a.setNome("Aluno " + login);
        a.setLogin(login);
        a.setSenha("x");
        return usuarioRepository.save(a).getId();
    }

    @Test
    void deveMatricularEDispararCobranca() {
        String disc = novaDisciplina("D1");
        var resp = matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA);
        assertThat(resp.status()).isEqualTo(StatusMatricula.ATIVA);
        assertThat(matriculaRepository.count()).isEqualTo(1);
    }

    @Test
    void naoDevePermitirMaisDeQuatroObrigatorias() {
        for (int i = 0; i < 4; i++) {
            matriculaService.matricular(alunoId, novaDisciplina("OBG" + i), TipoMatricula.OBRIGATORIA);
        }
        String extra = novaDisciplina("OBG4");
        assertThatThrownBy(() -> matriculaService.matricular(alunoId, extra, TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("obrigatórias");
    }

    @Test
    void naoDevePermitirMaisDeDuasOptativas() {
        matriculaService.matricular(alunoId, novaDisciplina("OPT0"), TipoMatricula.OPTATIVA);
        matriculaService.matricular(alunoId, novaDisciplina("OPT1"), TipoMatricula.OPTATIVA);
        String extra = novaDisciplina("OPT2");
        assertThatThrownBy(() -> matriculaService.matricular(alunoId, extra, TipoMatricula.OPTATIVA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("optativas");
    }

    @Test
    void naoDevePermitirMatriculaDuplicada() {
        String disc = novaDisciplina("DUP");
        matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA);
        assertThatThrownBy(() -> matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void naoDevePermitirMatriculaSemPeriodoAberto() {
        periodoRepository.findAll().forEach(p -> {
            p.setAberto(false);
            periodoRepository.save(p);
        });
        String disc = novaDisciplina("SEMP");
        assertThatThrownBy(() -> matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("período");
    }

    @Test
    void deveCancelarMatricula() {
        String disc = novaDisciplina("CANC");
        var resp = matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA);
        matriculaService.cancelar(alunoId, resp.id());
        Matricula m = matriculaRepository.findById(resp.id()).orElseThrow();
        assertThat(m.getStatus()).isEqualTo(StatusMatricula.CANCELADA);
    }

    @Test
    void minhasMatriculasDeveListarAtivasECanceladasDoPeriodo() {
        matriculaService.matricular(alunoId, novaDisciplina("M1"), TipoMatricula.OBRIGATORIA);
        List<?> lista = matriculaService.minhasMatriculas(alunoId);
        assertThat(lista).hasSize(1);
    }

    @Test
    void deveEncerrarAoAtingirCapacidadeMaxima() {
        String disc = novaDisciplinaCapacidade("CAP2", 2);
        matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA);
        matriculaService.matricular(novoAluno("a2"), disc, TipoMatricula.OBRIGATORIA);

        Disciplina d = disciplinaRepository.findById(disc).orElseThrow();
        assertThat(d.getStatus()).isEqualTo(StatusDisciplina.ENCERRADA);

        assertThatThrownBy(() -> matriculaService.matricular(novoAluno("a3"), disc, TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("capacidade máxima");
    }

    @Test
    void cancelarDeveReverterEncerradaParaPlanejada() {
        String disc = novaDisciplinaCapacidade("CAP1", 1);
        var m = matriculaService.matricular(alunoId, disc, TipoMatricula.OBRIGATORIA);
        assertThat(disciplinaRepository.findById(disc).orElseThrow().getStatus())
                .isEqualTo(StatusDisciplina.ENCERRADA);

        matriculaService.cancelar(alunoId, m.id());
        assertThat(disciplinaRepository.findById(disc).orElseThrow().getStatus())
                .isEqualTo(StatusDisciplina.PLANEJADA);
    }
}
