package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.domain.enums.StatusDisciplina;
import jakarta.validation.constraints.NotBlank;

public class DisciplinaDtos {

    public record DisciplinaRequest(
            @NotBlank String nome,
            @NotBlank String codigo,
            @jakarta.validation.constraints.Min(0) int creditos,
            String cursoId,
            String professorId) {
    }

    public record DisciplinaResponse(
            String id,
            String nome,
            String codigo,
            int creditos,
            String cursoId,
            String professorId,
            StatusDisciplina status,
            int capacidadeMaxima,
            int minimoParaAtivar,
            long totalMatriculados,
            boolean temVaga) {
    }
}
