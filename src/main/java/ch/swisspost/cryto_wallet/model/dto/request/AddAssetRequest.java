package ch.swisspost.cryto_wallet.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record AddAssetRequest(
        @NotBlank(message = "Symbol is required")
        String symbol,

        @NotNull(message = "Price is required")
        BigDecimal price,

        @NotNull(message = "Quantity is required")
        BigDecimal quantity) {
}