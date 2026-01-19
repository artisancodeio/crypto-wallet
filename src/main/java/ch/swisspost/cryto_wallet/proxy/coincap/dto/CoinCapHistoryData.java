package ch.swisspost.cryto_wallet.proxy.coincap.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public record CoinCapHistoryData(
        BigDecimal priceUsd,
        long time,
        LocalDate date) {

    public LocalDate getCorrectedDate() {
        Instant instant = Instant.ofEpochMilli(time);
        var zdt = instant.atZone(ZoneOffset.UTC);

        if (zdt.getHour() < 3) {
            return zdt.toLocalDate().minusDays(1);
        }

        return zdt.toLocalDate();
    }
}
