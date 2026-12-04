package br.pucminas.diaw.matriculas.exception;

/** Lançada quando uma regra de negócio é violada (ex.: limite de disciplinas, período fechado). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
