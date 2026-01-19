package ch.swisspost.cryto_wallet.exception.domain;

import java.math.BigDecimal;

public class InvalidAssetPriceException extends DomainException {
    public InvalidAssetPriceException(BigDecimal price) {
        super("Invalid asset price: " + price);
    }
}
