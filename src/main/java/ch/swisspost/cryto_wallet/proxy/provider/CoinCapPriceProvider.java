package ch.swisspost.cryto_wallet.proxy.provider;

import ch.swisspost.cryto_wallet.exception.domain.AssetPriceNotFoundException;
import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.CoinCapProxy;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapHistoryData;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * AssetPriceProvider implementation backed by the CoinCap API.
 */
@RequiredArgsConstructor
@Component("coinCapPriceProvider")
public class CoinCapPriceProvider implements AssetPriceProvider {

    private final CoinCapProxy coinCapProxy;

    @Override
    public CoinCapAssetInfo getAssetInfo(String symbol) {
        return coinCapProxy.getAssetInfo(symbol);
    }

    @Override
    public BigDecimal getHistoricalPrice(String slug, LocalDate date) {
        var response = coinCapProxy.getHistoricalPrice(slug, date);

        return response.data().stream()
                .filter(data -> data.getCorrectedDate().equals(date))
                .findFirst()
                .map(CoinCapHistoryData::priceUsd)
                .orElseThrow(() -> new AssetPriceNotFoundException(slug));
    }
}