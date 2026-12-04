package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.domain.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {
    List<Disciplina> findByCursoId(String cursoId);
    List<Disciplina> findByProfessorId(String professorId);
}
