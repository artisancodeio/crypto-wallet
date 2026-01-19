package ch.swisspost.cryto_wallet.exception.domain;

public class AssetPriceNotFoundException extends DomainException {
    public AssetPriceNotFoundException(String symbol) {
        super("Price not found for asset: " + symbol);
    }
}