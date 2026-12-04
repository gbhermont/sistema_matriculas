package br.pucminas.diaw.matriculas.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "periodos")
public class PeriodoMatricula {

    @Id
    private String id;

    /** Ex.: "2026/1". */
    private String semestre;

    private LocalDate dataInicio;

    private LocalDate dataFim;

    @Builder.Default
    private boolean aberto = false;
}
