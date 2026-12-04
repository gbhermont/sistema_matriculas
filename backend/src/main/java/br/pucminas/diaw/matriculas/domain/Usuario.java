package br.pucminas.diaw.matriculas.domain;

import br.pucminas.diaw.matriculas.domain.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Entidade base de todos os usuários do sistema (Aluno, Professor, Secretaria).
 * Mapeada em uma única coleção "usuarios" com o campo {@code role} discriminando o perfil.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "usuarios")
public class Usuario {

    @Id
    private String id;

    private String nome;

    @Indexed(unique = true)
    private String login;

    /** Hash BCrypt da senha. */
    private String senha;

    private Role role;

    // --- Campos específicos por perfil (usados conforme a role) ---

    /** Aluno: número de matrícula acadêmica. */
    private String matricula;

    /** Aluno: curso ao qual pertence. */
    private String cursoId;

    /** Professor: registro funcional. */
    private String registro;

    /** Secretaria: setor. */
    private String setor;
}
