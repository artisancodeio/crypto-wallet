package ch.swisspost.cryto_wallet.model.dto.response;

import ch.swisspost.cryto_wallet.config.CryptoDecimalSerializer;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record WalletInfoResponse(
        UUID id,

        @JsonSerialize(using = CryptoDecimalSerializer.class)
        BigDecimal total,

        List<WalletAssetInfo> assets) {
}
