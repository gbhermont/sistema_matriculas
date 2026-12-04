package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.domain.PeriodoMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {
    List<PeriodoMatricula> findByAberto(boolean aberto);
}
