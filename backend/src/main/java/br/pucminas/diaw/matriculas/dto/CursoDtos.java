package br.pucminas.diaw.matriculas.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class CursoDtos {

    public record CursoRequest(
            @NotBlank String nome,
            @Min(0) int creditos) {
    }
}
