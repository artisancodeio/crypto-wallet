package ch.swisspost.cryto_wallet.proxy.provider;

import ch.swisspost.cryto_wallet.proxy.coincap.CoinCapProxy;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapHistoryData;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapHistoryResponse;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class CoinCapPriceProviderTest {

    @Test
    void testHistoricalPriceReturnedCorrectly() {
        CoinCapProxy proxy = Mockito.mock(CoinCapProxy.class);
        CoinCapPriceProvider provider = new CoinCapPriceProvider(proxy);

        LocalDate date = LocalDate.of(2025, 1, 18);

        CoinCapHistoryData data = Mockito.mock(CoinCapHistoryData.class);
        when(data.getCorrectedDate()).thenReturn(date);
        when(data.priceUsd()).thenReturn(BigDecimal.TEN);

        when(proxy.getHistoricalPrice("bitcoin", date))
                .thenReturn(new CoinCapHistoryResponse(1, List.of(data)));

        assertThat(provider.getHistoricalPrice("bitcoin", date))
                .isEqualTo(BigDecimal.TEN);
    }

}