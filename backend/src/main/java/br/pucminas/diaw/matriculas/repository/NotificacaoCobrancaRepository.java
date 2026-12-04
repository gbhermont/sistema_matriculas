package br.pucminas.diaw.matriculas.repository;

import br.pucminas.diaw.matriculas.domain.NotificacaoCobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificacaoCobrancaRepository extends MongoRepository<NotificacaoCobranca, String> {
    List<NotificacaoCobranca> findByAlunoId(String alunoId);
}
