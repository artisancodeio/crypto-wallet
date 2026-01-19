package ch.swisspost.cryto_wallet.scheduler.batch;

import ch.swisspost.cryto_wallet.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/**
 * Service responsible for retrieving batches of distinct asset symbols.
 *
 * <p>This service is typically used by scheduled batch jobs that need to
 * process symbols in chunks (pagination), for example when updating prices,
 * synchronizing data with external providers, or performing maintenance tasks.</p>
 *
 * <p>The batching mechanism relies on the {@link AssetRepository} to fetch
 * unique symbols stored in the database, returning them in a paginated form.</p>
 */
@Service
@RequiredArgsConstructor
public class SymbolBatchService {

    private final AssetRepository assetRepository;

    /**
     * Retrieves a paginated batch of distinct asset symbols.
     *
     * <p>This method delegates to {@link AssetRepository#findDistinctSymbols}
     * and wraps the pagination logic using {@link PageRequest}.</p>
     *
     * @param page the zero-based page index to retrieve
     * @param size the number of symbols to include in the batch
     * @return a {@link Page} containing distinct asset symbols
     */
    public Page<String> getNextBatch(int page, int size) {
        return assetRepository.findDistinctSymbols(PageRequest.of(page, size));
    }
}