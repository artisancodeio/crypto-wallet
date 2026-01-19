package ch.swisspost.cryto_wallet.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SymbolPrice(String symbol, BigDecimal price, LocalDateTime updateAt) {}
