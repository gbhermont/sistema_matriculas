package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Secretaria extends Usuario {

    /** Setor da secretaria. */
    private String setor;

    @Override
    public Role getRole() {
        return Role.SECRETARIA;
    }
}
