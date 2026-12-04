package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.domain.enums.StatusMatricula;
import br.pucminas.diaw.matriculas.domain.enums.TipoMatricula;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public class MatriculaDtos {

    public record MatricularRequest(
            @NotNull String disciplinaId,
            @NotNull TipoMatricula tipo) {
    }

    public record MatriculaResponse(
            String id,
            String alunoId,
            String disciplinaId,
            String disciplinaNome,
            String periodoId,
            TipoMatricula tipo,
            StatusMatricula status,
            LocalDateTime dataMatricula) {
    }

    public record AlunoMatriculadoResponse(
            String alunoId,
            String nome,
            String matricula,
            TipoMatricula tipo) {
    }
}
