package br.pucminas.diaw.matriculas.dto;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String senha) {
    }

    public record LoginResponse(
            String token,
            String tipo,
            String id,
            String nome,
            String login,
            Role role) {
    }
}
