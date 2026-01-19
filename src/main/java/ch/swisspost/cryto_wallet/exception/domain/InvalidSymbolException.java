package ch.swisspost.cryto_wallet.exception.domain;

public class InvalidSymbolException extends DomainException {
    public InvalidSymbolException(String symbol) {
        super("Invalid asset symbol: " + symbol);
    }
}
