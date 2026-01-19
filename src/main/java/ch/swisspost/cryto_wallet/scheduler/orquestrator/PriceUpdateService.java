package ch.swisspost.cryto_wallet.scheduler.orquestrator;

import ch.swisspost.cryto_wallet.model.dto.SymbolPrice;
import ch.swisspost.cryto_wallet.scheduler.fetch.PriceFetchService;
import ch.swisspost.cryto_wallet.scheduler.persist.PricePersistService;
import ch.swisspost.cryto_wallet.scheduler.batch.SymbolBatchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Orchestrates the full price update workflow for all tracked asset symbols.
 *
 * <p>This service coordinates three main steps:</p>
 * <ol>
 *     <li>Retrieve the next batch of distinct asset symbols from the database</li>
 *     <li>Fetch the latest prices for those symbols using an external provider</li>
 *     <li>Persist the updated prices into storage</li>
 * </ol>
 *
 * <p>The process is executed in paginated chunks to avoid loading all symbols
 * into memory at once and to allow efficient parallel processing.</p>
 *
 * <p>This class is typically triggered by a scheduled job that periodically
 * refreshes asset prices.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceUpdateService {

    private final SymbolBatchService symbolBatchService;
    private final PriceFetchService priceFetchService;
    private final PricePersistService pricePersistService;

    /**
     * Number of symbols to process per batch.
     * Loaded from the configuration property {@code price-update.chunk-size}.
     */
    @Value("${price-update.chunk-size}")
    private int chunkSize;

    /**
     * Executes the full price update process for all known asset symbols.
     *
     * <p>The method iterates through all symbols in paginated batches. For each batch:</p>
     * <ul>
     *     <li>Fetches the next page of symbols</li>
     *     <li>Retrieves their latest prices asynchronously</li>
     *     <li>Persists the results</li>
     * </ul>
     *
     * <p>The loop terminates when no more symbols are available.</p>
     */
    public void refreshAssetPrices() {
        int page = 0;
        Page<String> symbolsPage;

        // Retrieve the next batch of distinct symbols
        do {
            symbolsPage = symbolBatchService.getNextBatch(page, chunkSize);

            List<String> symbols = symbolsPage.getContent();
            if (symbols.isEmpty()) {
                break;
            }

            // Fetch latest prices for the batch
            List<SymbolPrice> symbolPrices = priceFetchService.fetchPrices(symbols);

            // Persist the updated prices
            pricePersistService.persist(symbolPrices);

            page++;
        } while (!symbolsPage.isEmpty());
    }
}