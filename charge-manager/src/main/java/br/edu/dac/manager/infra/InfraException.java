package br.edu.dac.manager.infra;

/** Falha de infraestrutura (banco, Proxy indisponível etc.). */
public class InfraException extends RuntimeException {
    public InfraException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
