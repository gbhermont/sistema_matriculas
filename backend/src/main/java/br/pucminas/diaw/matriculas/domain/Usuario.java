package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidade base e abstrata de todos os usuários do sistema.
 * As subclasses concretas ({@link Aluno}, {@link Professor}, {@link Secretaria})
 * são persistidas na mesma coleção "usuarios"; o Spring Data MongoDB grava o
 * tipo concreto no campo discriminador {@code _class}, refletindo a herança do
 * diagrama de classes.
 */
@Getter
@Setter
@NoArgsConstructor
@Document(collection = "usuarios")
public abstract class Usuario {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String login;

    /** Hash BCrypt da senha. */
    private String senha;

    /** Perfil do usuário, derivado do tipo concreto. */
    public abstract Role getRole();
}
