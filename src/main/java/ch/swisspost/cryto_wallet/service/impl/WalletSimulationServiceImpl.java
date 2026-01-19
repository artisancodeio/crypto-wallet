package ch.swisspost.cryto_wallet.service.impl;

import ch.swisspost.cryto_wallet.model.dto.request.SimulationAssetRequest;
import ch.swisspost.cryto_wallet.model.dto.request.WalletSimulationRequest;
import ch.swisspost.cryto_wallet.model.dto.response.WalletSimulationResponse;
import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import ch.swisspost.cryto_wallet.service.WalletSimulationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Service responsible for simulating the performance of a set of assets
 * either for today's date or for a historical date.
 *
 * <p>The simulation calculates:</p>
 * <ul>
 *     <li>Total current value of all assets</li>
 *     <li>Best performing asset</li>
 *     <li>Worst performing asset</li>
 * </ul>
 */
@Slf4j
@Service
public class WalletSimulationServiceImpl implements WalletSimulationService {

    private final AssetPriceProvider assetPriceProvider;

    public WalletSimulationServiceImpl(
            @Qualifier("simulationPriceProvider") AssetPriceProvider assetPriceProvider) {
        this.assetPriceProvider = assetPriceProvider;
    }

    @Override
    public WalletSimulationResponse simulate(WalletSimulationRequest request, LocalDate targetDate) {
        BigDecimal total = BigDecimal.ZERO;

        String bestAsset = null;
        BigDecimal bestPerformance = BigDecimal.valueOf(-999999);

        String worstAsset = null;
        BigDecimal worstPerformance = BigDecimal.valueOf(999999);

        for (SimulationAssetRequest asset : request.assets()) {

            // 1. Historical price ALWAYS comes from the input
            BigDecimal oldPrice = asset.value()
                    .divide(asset.quantity(), 8, RoundingMode.HALF_UP);

            // 2. Current price ALWAYS comes from CoinCap (today)
            CoinCapAssetInfo assetInfo = assetPriceProvider.getAssetInfo(asset.symbol());
            BigDecimal newPrice = targetDate.equals(LocalDate.now())
                            ? assetInfo.priceUsd()
                            : assetPriceProvider.getHistoricalPrice(assetInfo.id(), targetDate);

            // 3. Performance calculation
            BigDecimal performance = newPrice
                    .subtract(oldPrice)
                    .divide(oldPrice, 8, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));

            // 4. Current total value of this position
            BigDecimal currentValue = newPrice.multiply(asset.quantity());
            total = total.add(currentValue);

            // 5. Track best performer
            if (performance.compareTo(bestPerformance) > 0) {
                bestPerformance = performance;
                bestAsset = asset.symbol();
            }

            // 6. Track worst performer
            if (performance.compareTo(worstPerformance) < 0) {
                worstPerformance = performance;
                worstAsset = asset.symbol();
            }
        }

        return new WalletSimulationResponse(
                total.setScale(2, RoundingMode.HALF_UP),
                bestAsset,
                bestPerformance.setScale(2, RoundingMode.HALF_UP),
                worstAsset,
                worstPerformance.setScale(2, RoundingMode.HALF_UP)
        );
    }
}