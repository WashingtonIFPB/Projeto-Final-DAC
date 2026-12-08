package br.edu.dac.manager.business;

/** Violação de regra de negócio; a camada api converte o tipo em status HTTP. */
public class NegocioException extends RuntimeException {

    public enum Tipo { VALIDACAO, CONFLITO, NAO_ENCONTRADO }

    private final Tipo tipo;

    public NegocioException(Tipo tipo, String mensagem) {
        super(mensagem);
        this.tipo = tipo;
    }

    public Tipo tipo() {
        return tipo;
    }
}
