package ch.swisspost.cryto_wallet.exception.infrastructure;

public class ExternalProviderException extends InfrastructureException {
    public ExternalProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}