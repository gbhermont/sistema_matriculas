package br.pucminas.diaw.matriculas.domain.enums;

public enum StatusDisciplina {
    /** Disciplina criada, ainda no período de matrículas. */
    PLANEJADA,
    /** Capacidade máxima (60) atingida: inscrições encerradas. */
    ENCERRADA,
    /** Confirmada para o próximo semestre (≥ 3 alunos ao fim do período). */
    ATIVA,
    /** Cancelada (menos de 3 alunos ao fim do período). */
    CANCELADA
}
