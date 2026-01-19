package ch.swisspost.cryto_wallet.proxy.cache;

import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class CachedAssetPriceProviderTest {

    @Test
    void testDelegatesHistoricalPrice() {
        AssetPriceProvider delegate = Mockito.mock(AssetPriceProvider.class);
        CachedAssetPriceProvider provider = new CachedAssetPriceProvider(delegate);

        LocalDate date = LocalDate.of(2025, 1, 18);
        when(delegate.getHistoricalPrice("bitcoin", date))
                .thenReturn(BigDecimal.TWO);

        assertThat(provider.getHistoricalPrice("bitcoin", date))
                .isEqualTo(BigDecimal.TWO);
    }

}