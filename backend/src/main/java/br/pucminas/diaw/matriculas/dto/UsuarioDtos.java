package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UsuarioDtos {

    public record CriarUsuarioRequest(
            @NotBlank String nome,
            @NotBlank String login,
            @NotBlank String senha,
            @NotNull Role role,
            String matricula,
            String cursoId,
            String registro,
            String setor) {
    }

    public record UsuarioResponse(
            String id,
            String nome,
            String login,
            Role role,
            String matricula,
            String cursoId,
            String registro,
            String setor) {
    }
}
