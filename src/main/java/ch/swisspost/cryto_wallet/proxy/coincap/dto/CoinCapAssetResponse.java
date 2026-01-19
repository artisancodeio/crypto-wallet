package ch.swisspost.cryto_wallet.proxy.coincap.dto;

import java.util.List;

public record CoinCapAssetResponse(
        long timestamp,
        List<CoinCapAssetInfo> data) {
}