package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.domain.enums.TipoMatricula;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "matriculas")
public class Matricula {

    @Id
    private String id;

    private String alunoId;

    private String disciplinaId;

    private String periodoId;

    private TipoMatricula tipo;

    @Builder.Default
    private StatusMatricula status = StatusMatricula.ATIVA;

    @Builder.Default
    private LocalDateTime dataMatricula = LocalDateTime.now();
}
