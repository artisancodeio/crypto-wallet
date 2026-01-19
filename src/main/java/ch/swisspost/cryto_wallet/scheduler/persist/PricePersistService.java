package ch.swisspost.cryto_wallet.scheduler.persist;

import ch.swisspost.cryto_wallet.model.dto.SymbolPrice;
import ch.swisspost.cryto_wallet.model.entity.AssetPrice;
import ch.swisspost.cryto_wallet.repository.AssetPriceRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service responsible for persisting asset price updates in an efficient,
 * batch-oriented manner.
 *
 * <p>This service receives a list of {@link SymbolPrice} objects and
 * stores them in the database. Existing records are updated, while
 * new symbols result in new {@link AssetPrice} entities being created.</p>
 *
 * <p>To optimize performance, the service uses manual batching with
 * {@link EntityManager#flush()} and {@link EntityManager#clear()} to avoid
 * excessive memory usage and reduce the overhead of large persistence operations.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PricePersistService {

    private final AssetPriceRepository assetPriceRepository;
    private final EntityManager entityManager;

    /**
     * Number of entities to process before triggering a manual flush/clear.
     * Helps prevent memory buildup during large batch operations.
     */
    @Value("${price-update.persist-batch-size}")
    private int batchSize;


    /**
     * Persists a list of price updates into the database.
     *
     * <p>The method performs the following steps:</p>
     * <ol>
     *     <li>Normalizes symbol names to uppercase</li>
     *     <li>Loads existing {@link AssetPrice} records for comparison</li>
     *     <li>Updates existing records or creates new ones</li>
     *     <li>Flushes changes in batches to optimize performance</li>
     * </ol>
     *
     * <p>If the input list is empty, the method logs a warning and exits
     * without performing any database operations.</p>
     *
     * @param prices list of symbol price updates to persist
     */
    @Transactional
    public void persist(List<SymbolPrice> prices) {

        if (prices.isEmpty()) {
            log.warn("No prices to persist");
            return;
        }

        // Normalize symbols to uppercase to ensure consistent storage
        Map<String, SymbolPrice> normalized = prices.stream()
                .collect(Collectors.toMap(
                        sp -> sp.symbol().toUpperCase(),
                        sp -> sp
                ));

        List<String> symbols = normalized.keySet().stream().toList();

        // Load existing AssetPrice records for the given symbols
        Map<String, AssetPrice> existing = assetPriceRepository.findBySymbolIn(symbols).stream()
                .collect(Collectors.toMap(AssetPrice::getSymbol, ap -> ap));

        int count = 0;

        // Process each symbol and persist updates
        for (String symbol : symbols) {

            SymbolPrice sp = normalized.get(symbol);
            AssetPrice ap = existing.getOrDefault(symbol, new AssetPrice());

            ap.setSymbol(symbol);
            ap.setPrice(sp.price());
            ap.setUpdatedAt(sp.updateAt());

            entityManager.merge(ap);

            // Flush and clear the persistence context every batch operations
            if (++count % batchSize == 0) {
                entityManager.flush();
                entityManager.clear();
            }
        }

        // Final flush to ensure all remaining changes are persisted
        entityManager.flush();
        entityManager.clear();

        log.info("Persisted {} prices ({} new, {} updated)",
                symbols.size(),
                symbols.size() - existing.size(),
                existing.size());
    }
}
