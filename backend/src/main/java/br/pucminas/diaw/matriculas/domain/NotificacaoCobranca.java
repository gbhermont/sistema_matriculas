package br.pucminas.diaw.matriculas.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

/**
 * Registro gerado quando o sistema de matrículas notifica o sistema de cobrança
 * sobre as disciplinas em que um aluno se inscreveu em um período.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "notificacoes_cobranca")
public class NotificacaoCobranca {

    @Id
    private String id;

    private String alunoId;

    private String disciplinaId;

    private String periodoId;

    private double valor;

    @Builder.Default
    private LocalDateTime dataNotificacao = LocalDateTime.now();
}
