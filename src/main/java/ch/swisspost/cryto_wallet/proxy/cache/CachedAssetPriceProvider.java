package ch.swisspost.cryto_wallet.proxy.cache;

import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Decorator that adds caching for currentPrices and historical prices.
 */
@Component("cachedAssetPriceProvider")
public class CachedAssetPriceProvider implements AssetPriceProvider {

    private final AssetPriceProvider delegate;

    public CachedAssetPriceProvider(@Qualifier("coinCapPriceProvider") AssetPriceProvider delegate) {
        this.delegate = delegate;
    }

    @Override
    @Cacheable(value = "currentPrices", key = "#symbol")
    public CoinCapAssetInfo getAssetInfo(String symbol) {
        return delegate.getAssetInfo(symbol);
    }

    @Override
    @Cacheable(value = "historicalPrices", key = "#slug + ':' + #date")
    public BigDecimal getHistoricalPrice(String slug, LocalDate date) {
        return delegate.getHistoricalPrice(slug, date);
    }
}