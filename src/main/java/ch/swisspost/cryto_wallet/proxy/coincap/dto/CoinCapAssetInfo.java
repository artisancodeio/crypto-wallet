package ch.swisspost.cryto_wallet.proxy.coincap.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public record CoinCapAssetInfo(
        String id,
        BigDecimal priceUsd) implements Serializable {}