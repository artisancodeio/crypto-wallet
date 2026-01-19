package ch.swisspost.cryto_wallet.proxy.provider;

import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class SimulationPriceProviderTest {

    @Test
    void testDelegatesToRealProvider() {
        AssetPriceProvider real = Mockito.mock(AssetPriceProvider.class);
        AssetPriceProvider cached = Mockito.mock(AssetPriceProvider.class);

        SimulationPriceProvider provider = new SimulationPriceProvider(real, cached);
        CoinCapAssetInfo info = new CoinCapAssetInfo("bitcoin", BigDecimal.TEN);

        when(real.getAssetInfo("BTC"))
                .thenReturn(info);

        assertThat(provider.getAssetInfo("BTC")).isEqualTo(info);
    }

}