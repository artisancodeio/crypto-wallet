package ch.swisspost.cryto_wallet.proxy.coincap.dto;

import java.util.List;

public record CoinCapHistoryResponse(
        long timestamp,
        List<CoinCapHistoryData> data) {
}
