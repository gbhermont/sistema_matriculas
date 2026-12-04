package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.StatusDisciplina;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "disciplinas")
public class Disciplina {

    @Id
    private String id;

    private String nome;

    private String codigo;

    /** Número de créditos (carga) da disciplina. */
    @Builder.Default
    private int creditos = 4;

    private String cursoId;

    private String professorId;

    @Builder.Default
    private StatusDisciplina status = StatusDisciplina.PLANEJADA;

    @Builder.Default
    private int capacidadeMaxima = 60;

    @Builder.Default
    private int minimoParaAtivar = 3;
}
