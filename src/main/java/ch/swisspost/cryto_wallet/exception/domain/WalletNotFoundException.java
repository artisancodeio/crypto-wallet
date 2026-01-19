package ch.swisspost.cryto_wallet.exception.domain;

import java.util.UUID;

public class WalletNotFoundException extends DomainException {
    public WalletNotFoundException(UUID walletId) {
        super("Wallet not found with ID: " + walletId);
    }
}