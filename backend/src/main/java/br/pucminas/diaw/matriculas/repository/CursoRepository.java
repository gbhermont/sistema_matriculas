package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.domain.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepository extends MongoRepository<Curso, String> {
}
