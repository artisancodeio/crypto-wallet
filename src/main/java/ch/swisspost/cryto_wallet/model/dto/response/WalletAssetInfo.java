package ch.swisspost.cryto_wallet.model.dto.response;

import ch.swisspost.cryto_wallet.config.CryptoDecimalSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record WalletAssetInfo(
        String symbol,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal quantity,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal price,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal value) {
}