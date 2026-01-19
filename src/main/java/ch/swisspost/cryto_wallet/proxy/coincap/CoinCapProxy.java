package ch.swisspost.cryto_wallet.proxy.coincap;

import ch.swisspost.cryto_wallet.exception.domain.AssetPriceNotFoundException;
import ch.swisspost.cryto_wallet.exception.infrastructure.ExternalProviderException;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetResponse;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapHistoryResponse;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.function.Function;

@Slf4j
@RequiredArgsConstructor
@Component
public class CoinCapProxy {

    private final RestClient restClient;

    @Retry(name = "coin-cap")
    public CoinCapAssetInfo getAssetInfo(String symbol) {
        CoinCapAssetResponse response = executeGet(
                "/assets",
                uri -> uri.queryParam("search", symbol).queryParam("limit", 1),
                CoinCapAssetResponse.class,
                symbol
        );

        return response.data().stream()
                .findFirst()
                .orElseThrow(() -> new AssetPriceNotFoundException(symbol));
    }

    @Retry(name = "coin-cap")
    public CoinCapHistoryResponse getHistoricalPrice(String symbol, LocalDate date) {

        long start = toEpochMillis(date);
        long end = toEpochMillis(date.plusDays(1));

        CoinCapHistoryResponse response = executeGet(
                "/assets/{symbol}/history",
                uri -> uri.queryParam("interval", "d1")
                        .queryParam("start", start)
                        .queryParam("end", end),
                CoinCapHistoryResponse.class,
                symbol
        );

        if (response.data().isEmpty()) {
            throw new AssetPriceNotFoundException(symbol);
        }

        return response;
    }

    private <T> T executeGet(String path, Function<UriBuilder,
            UriBuilder> uriCustomizer, Class<T> responseType, String symbol) {

        try {
            return restClient.get()
                    .uri(uriBuilder -> uriCustomizer.apply(uriBuilder.path(path)).build(symbol))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                        throw new AssetPriceNotFoundException(symbol);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
                        throw new ExternalProviderException("CoinCap API error", null);
                    })
                    .body(responseType);

        } catch (RestClientException e) {
            throw new ExternalProviderException("Error calling CoinCap API", e);
        }
    }

    private long toEpochMillis(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }
}