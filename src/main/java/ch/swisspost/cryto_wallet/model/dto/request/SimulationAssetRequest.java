package ch.swisspost.cryto_wallet.model.dto.request;

import java.math.BigDecimal;

public record SimulationAssetRequest(
        String symbol,
        BigDecimal quantity,
        BigDecimal value) {
}