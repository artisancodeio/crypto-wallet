package ch.swisspost.cryto_wallet.exception.domain;

public class DuplicatedEmailException extends DomainException {
    public DuplicatedEmailException(String email) {
        super("A wallet already exists with this email: " + email);
    }
}