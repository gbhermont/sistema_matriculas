package br.pucminas.diaw.matriculas.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;

    private String nome;

    private int creditos;

    @Builder.Default
    private List<String> disciplinaIds = new ArrayList<>();
}
