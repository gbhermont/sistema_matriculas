package br.pucminas.diaw.matriculas.service;

import br.pucminas.diaw.matriculas.config.AppProperties;
import br.pucminas.diaw.matriculas.domain.Aluno;
import br.pucminas.diaw.matriculas.domain.Disciplina;
import br.pucminas.diaw.matriculas.domain.Matricula;
import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import br.pucminas.diaw.matriculas.domain.Usuario;
import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.domain.enums.TipoMatricula;
import br.pucminas.diaw.matriculas.dto.MatriculaDtos.AlunoMatriculadoResponse;
import br.pucminas.diaw.matriculas.dto.MatriculaDtos.MatriculaResponse;
import br.pucminas.diaw.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.diaw.matriculas.exception.RegraNegocioException;
import br.pucminas.diaw.matriculas.repository.MatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaService disciplinaService;
    private final PeriodoService periodoService;
    private final CobrancaService cobrancaService;
    private final UsuarioService usuarioService;
    private final AppProperties appProperties;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            DisciplinaService disciplinaService,
                            PeriodoService periodoService,
                            CobrancaService cobrancaService,
                            UsuarioService usuarioService,
                            AppProperties appProperties) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaService = disciplinaService;
        this.periodoService = periodoService;
        this.cobrancaService = cobrancaService;
        this.usuarioService = usuarioService;
        this.appProperties = appProperties;
    }

    /**
     * Matricula um aluno em uma disciplina no período atualmente aberto, aplicando as regras:
     * <ul>
     *   <li>Precisa haver período aberto.</li>
     *   <li>Máximo de 4 disciplinas obrigatórias e 2 optativas por período.</li>
     *   <li>Não permite matrícula duplicada ativa na mesma disciplina.</li>
     *   <li>Respeita a capacidade máxima da disciplina (60).</li>
     *   <li>Notifica o sistema de cobrança após concretizar.</li>
     * </ul>
     */
    public MatriculaResponse matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        PeriodoMatricula periodo = periodoService.periodoAbertoAtual();
        Disciplina disciplina = disciplinaService.buscarEntidade(disciplinaId);

        boolean jaMatriculado = matriculaRepository
                .existsByAlunoIdAndDisciplinaIdAndPeriodoIdAndStatus(
                        alunoId, disciplinaId, periodo.getId(), StatusMatricula.ATIVA);
        if (jaMatriculado) {
            throw new RegraNegocioException("Você já está matriculado nesta disciplina neste período.");
        }

        validarLimitePorTipo(alunoId, periodo.getId(), tipo);
        validarCapacidade(disciplina);

        Matricula matricula = Matricula.builder()
                .alunoId(alunoId)
                .disciplinaId(disciplinaId)
                .periodoId(periodo.getId())
                .tipo(tipo)
                .status(StatusMatricula.ATIVA)
                .build();
        matricula = matriculaRepository.save(matricula);

        // Atualiza o status de lotação (ENCERRADA ao atingir a capacidade máxima).
        disciplinaService.sincronizarLotacao(disciplinaId);

        // Notifica o sistema de cobrança (requisito do PO).
        cobrancaService.notificar(alunoId, disciplinaId, periodo.getId());

        return toResponse(matricula, disciplina.getNome());
    }

    private void validarLimitePorTipo(String alunoId, String periodoId, TipoMatricula tipo) {
        long atual = matriculaRepository.countByAlunoIdAndPeriodoIdAndTipoAndStatus(
                alunoId, periodoId, tipo, StatusMatricula.ATIVA);
        int limite = tipo == TipoMatricula.OBRIGATORIA
                ? appProperties.getMatricula().getMaxObrigatorias()
                : appProperties.getMatricula().getMaxOptativas();
        if (atual >= limite) {
            String rotulo = tipo == TipoMatricula.OBRIGATORIA ? "obrigatórias" : "optativas";
            throw new RegraNegocioException(
                    "Limite de " + limite + " disciplinas " + rotulo + " já atingido neste período.");
        }
    }

    private void validarCapacidade(Disciplina disciplina) {
        long inscritos = matriculaRepository.countByDisciplinaIdAndStatus(
                disciplina.getId(), StatusMatricula.ATIVA);
        if (inscritos >= disciplina.getCapacidadeMaxima()) {
            throw new RegraNegocioException(
                    "A disciplina atingiu a capacidade máxima de " + disciplina.getCapacidadeMaxima()
                            + " alunos. Inscrições encerradas.");
        }
    }

    public void cancelar(String alunoId, String matriculaId) {
        PeriodoMatricula periodo = periodoService.periodoAbertoAtual();
        Matricula matricula = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: " + matriculaId));

        if (!matricula.getAlunoId().equals(alunoId)) {
            throw new RegraNegocioException("Você só pode cancelar as suas próprias matrículas.");
        }
        if (!matricula.getPeriodoId().equals(periodo.getId())) {
            throw new RegraNegocioException("Só é possível cancelar matrículas do período aberto.");
        }
        if (matricula.getStatus() == StatusMatricula.CANCELADA) {
            throw new RegraNegocioException("Esta matrícula já está cancelada.");
        }

        matricula.setStatus(StatusMatricula.CANCELADA);
        matriculaRepository.save(matricula);

        // Liberou vaga: reverte ENCERRADA -> PLANEJADA se aplicável.
        disciplinaService.sincronizarLotacao(matricula.getDisciplinaId());
    }

    public List<MatriculaResponse> minhasMatriculas(String alunoId) {
        PeriodoMatricula periodo;
        try {
            periodo = periodoService.periodoAbertoAtual();
        } catch (RegraNegocioException e) {
            // Sem período aberto: retorna o histórico completo do aluno.
            return matriculaRepository.findByAlunoId(alunoId)
                    .stream().map(this::toResponseComNome).toList();
        }
        return matriculaRepository
                .findByAlunoIdAndPeriodoId(alunoId, periodo.getId())
                .stream().map(this::toResponseComNome).toList();
    }

    public List<AlunoMatriculadoResponse> alunosDaDisciplina(String disciplinaId) {
        disciplinaService.buscarEntidade(disciplinaId); // valida existência
        List<Matricula> matriculas = matriculaRepository
                .findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
        return matriculas.stream().map(m -> {
            Usuario usuario = usuarioService.buscarEntidade(m.getAlunoId());
            String matricula = (usuario instanceof Aluno a) ? a.getMatricula() : null;
            return new AlunoMatriculadoResponse(
                    usuario.getId(), usuario.getNome(), matricula, m.getTipo());
        }).toList();
    }

    private MatriculaResponse toResponseComNome(Matricula m) {
        String nome;
        try {
            nome = disciplinaService.buscarEntidade(m.getDisciplinaId()).getNome();
        } catch (RecursoNaoEncontradoException e) {
            nome = "(disciplina removida)";
        }
        return toResponse(m, nome);
    }

    private MatriculaResponse toResponse(Matricula m, String disciplinaNome) {
        return new MatriculaResponse(
                m.getId(), m.getAlunoId(), m.getDisciplinaId(), disciplinaNome,
                m.getPeriodoId(), m.getTipo(), m.getStatus(), m.getDataMatricula());
    }
}
