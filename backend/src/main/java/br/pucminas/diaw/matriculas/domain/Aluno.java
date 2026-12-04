package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Aluno extends Usuario {

    /** Número de matrícula acadêmica. */
    private String matricula;

    /** Curso ao qual o aluno pertence. */
    private String cursoId;

    @Override
    public Role getRole() {
        return Role.ALUNO;
    }
}
