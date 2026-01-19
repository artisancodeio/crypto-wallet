package ch.swisspost.cryto_wallet.scheduler.fetch;

import ch.swisspost.cryto_wallet.model.dto.SymbolPrice;
import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Service responsible for asynchronously fetching the latest prices for a list of asset symbols.
 *
 * <p>This service is typically used by scheduled batch jobs that need to retrieve
 * real-time prices from an external provider (e.g., CoinCap) in parallel. It leverages
 * a {@link ThreadPoolTaskExecutor} to execute requests concurrently and applies
 * per-task timeouts to prevent long-running or stuck external calls.</p>
 *
 * <p>Each symbol is processed independently using {@link CompletableFuture}, allowing
 * the system to continue fetching other symbols even if one of them fails or times out.</p>
 */
@Slf4j
@Service
public class PriceFetchService {

    /**
     * Maximum number of seconds allowed for each individual price fetch operation.
     * If exceeded, the task is cancelled and logged as a timeout.
     */
    @Value("${price-update.timeout-seconds}")
    private long timeoutSeconds;

    private final ThreadPoolTaskExecutor executor;
    private final AssetPriceProvider priceProvider;

    /**
     * Constructs the service with a dedicated executor for price updates and a price provider
     * implementation (typically CoinCap).
     *
     * @param executor      thread pool used to execute price fetch tasks asynchronously
     * @param priceProvider provider responsible for retrieving asset price information
     */
    public PriceFetchService(
            @Qualifier("priceUpdateExecutor") ThreadPoolTaskExecutor executor,
            @Qualifier("coinCapPriceProvider") AssetPriceProvider priceProvider) {
        this.executor = executor;
        this.priceProvider = priceProvider;
    }

    /**
     * Fetches the latest prices for the given list of asset symbols.
     *
     * <p>Each symbol is processed asynchronously with a timeout. If a task fails or times out,
     * the error is logged and the result for that symbol is omitted from the final list.</p>
     *
     * @param symbols list of asset symbols to fetch prices for
     * @return a list of successfully retrieved {@link SymbolPrice} objects
     */
    public List<SymbolPrice> fetchPrices(List<String> symbols) {

        // Create asynchronous tasks for each symbol
        List<CompletableFuture<SymbolPrice>> futures = symbols.stream()
                .map(symbol -> CompletableFuture
                        .supplyAsync(() -> fetch(symbol), executor)
                        .orTimeout(timeoutSeconds, TimeUnit.SECONDS)
                        .exceptionally(ex -> {
                            log.error("Timeout fetching price for {}", symbol);
                            return null;
                        })
                )
                .toList();

        // Wait for all tasks to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        // Collect successful results only
        return futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Fetches the price for a single symbol using the configured {@link AssetPriceProvider}.
     *
     * <p>If the external provider throws an exception (network error, invalid symbol, etc.),
     * the error is logged and {@code null} is returned so the caller can safely ignore it.</p>
     *
     * @param symbol the asset symbol to fetch
     * @return a {@link SymbolPrice} instance, or {@code null} if the fetch failed
     */
    private SymbolPrice fetch(String symbol) {
        try {
            CoinCapAssetInfo assetInfo = priceProvider.getAssetInfo(symbol);
            log.info("Fetch price for {}", symbol);
            
            return new SymbolPrice(symbol, assetInfo.priceUsd(), LocalDateTime.now());
        } catch (Exception e) {
            log.error("Failed to fetch price for {}", symbol, e);
            return null;
        }
    }
}