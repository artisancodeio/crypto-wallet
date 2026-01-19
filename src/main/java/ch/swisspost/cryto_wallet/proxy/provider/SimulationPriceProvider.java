package ch.swisspost.cryto_wallet.proxy.provider;

import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.cache.CachedAssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Price provider used by the simulation service.
 *
 * <p>This provider delegates:</p>
 * <ul>
 *     <li>Current price → real provider
 *     {@link ch.swisspost.cryto_wallet.proxy.provider.CoinCapPriceProvider CoinCapPriceProvider}</li>
 *     <li>Historical price → cached provider
 *     {@link CachedAssetPriceProvider CachedAssetPriceProvider}</li>
 * </ul>
 *
 * <p>Historical prices are not used in the simulation logic, but the method is
 * implemented for interface compatibility.</p>
 */
@Component("simulationPriceProvider")
public class SimulationPriceProvider implements AssetPriceProvider {

    private final AssetPriceProvider real;
    private final AssetPriceProvider cached;

    public SimulationPriceProvider(
            @Qualifier("coinCapPriceProvider") AssetPriceProvider real,
            @Qualifier("cachedAssetPriceProvider") AssetPriceProvider cached) {
        this.real = real;
        this.cached = cached;
    }

    @Override
    public CoinCapAssetInfo getAssetInfo(String symbol) {
        return real.getAssetInfo(symbol);
    }

    @Override
    public BigDecimal getHistoricalPrice(String slug, LocalDate date) {
        return cached.getHistoricalPrice(slug, date);
    }
}