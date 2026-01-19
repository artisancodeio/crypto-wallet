package ch.swisspost.cryto_wallet.model.dto.response;

import ch.swisspost.cryto_wallet.config.CryptoDecimalSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.math.BigDecimal;

public record AddAssetResponse(
        Long id,
        String symbol,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal quantity,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal price,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal value) {
}
