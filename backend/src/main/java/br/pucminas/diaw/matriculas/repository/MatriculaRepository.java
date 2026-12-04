package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.domain.Matricula;
import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.domain.enums.TipoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoId(String alunoId);

    List<Matricula> findByAlunoIdAndPeriodoId(String alunoId, String periodoId);

    List<Matricula> findByAlunoIdAndPeriodoIdAndStatus(String alunoId, String periodoId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByAlunoIdAndPeriodoIdAndTipoAndStatus(
            String alunoId, String periodoId, TipoMatricula tipo, StatusMatricula status);

    boolean existsByAlunoIdAndDisciplinaIdAndPeriodoIdAndStatus(
            String alunoId, String disciplinaId, String periodoId, StatusMatricula status);
}
