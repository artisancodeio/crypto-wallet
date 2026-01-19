package ch.swisspost.cryto_wallet.model.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "asset_prices",
        indexes = @Index(
                name = "idx_asset_price_symbol",
                columnList = "symbol",
                unique = true
        )
)
public class AssetPrice {

    @Id
    @SequenceGenerator(
            name = "asset_price_seq",
            sequenceName = "asset_price_sequence",
            allocationSize = 50
    )
    @GeneratedValue(strategy =
            GenerationType.SEQUENCE,
            generator = "asset_price_seq")
    private Long id;

    @Column(nullable = false, unique = true)
    private String symbol;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal price;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public void setSymbol(String symbol) {
        this.symbol = symbol.toUpperCase();
    }

}