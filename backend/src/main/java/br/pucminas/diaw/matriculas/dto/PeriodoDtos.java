package br.pucminas.diaw.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class PeriodoDtos {

    public record PeriodoRequest(
            @NotBlank String semestre,
            @NotNull LocalDate dataInicio,
            @NotNull LocalDate dataFim) {
    }
}
