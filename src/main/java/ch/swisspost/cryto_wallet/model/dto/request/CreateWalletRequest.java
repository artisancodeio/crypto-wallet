package ch.swisspost.cryto_wallet.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record CreateWalletRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email) {
}