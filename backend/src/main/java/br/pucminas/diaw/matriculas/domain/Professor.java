package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Professor extends Usuario {

    /** Registro funcional do professor. */
    private String registro;

    @Override
    public Role getRole() {
        return Role.PROFESSOR;
    }
}
