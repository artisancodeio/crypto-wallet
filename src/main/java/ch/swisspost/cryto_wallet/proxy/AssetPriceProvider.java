package ch.swisspost.cryto_wallet.proxy;

import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Abstraction for retrieving cryptocurrency price information.
 *
 * <p>This interface defines two responsibilities:</p>
 * <ul>
 *     <li>Fetching current asset information (symbol, slug, current price)</li>
 *     <li>Fetching historical price for a given asset slug and date</li>
 * </ul>
 */
public interface AssetPriceProvider {
    /**
     * Returns asset metadata + current price (today).
     * Always uses the symbol (BTC, ETH, SOL...).
     */
    CoinCapAssetInfo getAssetInfo(String symbol);

    /**
     * Returns historical price for a given slug (bitcoin, ethereum...).
     */
    BigDecimal getHistoricalPrice(String slug, LocalDate date);
}
