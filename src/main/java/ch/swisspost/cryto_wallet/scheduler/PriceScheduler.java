package ch.swisspost.cryto_wallet.scheduler;

import ch.swisspost.cryto_wallet.scheduler.orquestrator.PriceUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Scheduler responsible for periodically triggering the asset price update workflow.
 *
 * <p>This component runs at a fixed interval (configured via
 * {@code price-update.interval-ms}) and delegates the actual update logic to
 * {@link PriceUpdateService}. The execution is performed asynchronously using a
 * dedicated {@link ThreadPoolTaskExecutor} to avoid blocking the main scheduler thread.</p>
 *
 * <p>To prevent overlapping executions, the scheduler uses an {@link AtomicBoolean}
 * flag to ensure that only one job runs at a time. If a previous execution is still
 * in progress, the next scheduled run is skipped.</p>
 */
@Slf4j
@Component
public class PriceScheduler {

    /**
     * Flag used to ensure that only one scheduler execution runs at a time.
     * Prevents overlapping executions when the previous job takes longer than the interval.
     */
    private final AtomicBoolean running = new AtomicBoolean(false);

    private final ThreadPoolTaskExecutor priceSchedulerExecutor;
    private final PriceUpdateService priceUpdateService;

    /**
     * Creates a new scheduler using the provided executor and update service.
     *
     * @param priceSchedulerExecutor executor used to run the job asynchronously
     * @param priceUpdateService     orchestrator responsible for updating asset prices
     */
    public PriceScheduler(
            @Qualifier("priceSchedulerExecutor") ThreadPoolTaskExecutor priceSchedulerExecutor,
            PriceUpdateService priceUpdateService) {
        this.priceSchedulerExecutor = priceSchedulerExecutor;
        this.priceUpdateService = priceUpdateService;
    }

    /**
     * Scheduled task that triggers the price update workflow.
     *
     * <p>The method performs the following steps:</p>
     * <ol>
     *     <li>Checks whether a previous job is still running</li>
     *     <li>If free, marks the scheduler as running</li>
     *     <li>Executes the update asynchronously using the configured executor</li>
     *     <li>Logs execution time and handles failures</li>
     *     <li>Resets the running flag when finished</li>
     * </ol>
     *
     * <p>If the scheduler detects that a previous execution is still in progress,
     * it logs a warning and skips the current run.</p>
     */
    @Scheduled(fixedDelayString = "${price-update.interval-ms}")
    public void run() {
        log.debug("Starting PriceScheduler");

        // Prevent overlapping executions
        if (!running.compareAndSet(false, true)) {
            log.warn("Skipping price update — previous job still running");
            return;
        }

        log.info("PriceScheduler started");

        // Execute the job asynchronously
        CompletableFuture.runAsync(() -> {
            long start = System.currentTimeMillis();

            try {
                priceUpdateService.refreshAssetPrices();
                long duration = System.currentTimeMillis() - start;
                log.info("PriceScheduler finished in {} ms", duration);
            } catch (Exception ex) {
                log.error("Price update job failed", ex);
            } finally {
                running.set(false);
            }

        }, priceSchedulerExecutor).exceptionally(ex -> {
            log.error("Unexpected scheduler failure", ex);
            running.set(false);
            return null;
        });
    }
}