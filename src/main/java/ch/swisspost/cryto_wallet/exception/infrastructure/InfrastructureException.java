package ch.swisspost.cryto_wallet.exception.infrastructure;

public class InfrastructureException extends RuntimeException{
    public InfrastructureException(String message, Throwable cause) {
        super(message, cause);
    }
}