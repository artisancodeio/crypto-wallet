package ch.swisspost.cryto_wallet.model.dto.response;

import java.math.BigDecimal;

public record WalletSimulationResponse(
        BigDecimal total,
        String best_asset,
        BigDecimal best_performance,
        String worst_asset,
        BigDecimal worst_performance) {
}
