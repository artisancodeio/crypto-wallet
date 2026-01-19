package ch.swisspost.cryto_wallet.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "assets")
public class Asset {

    @Id
    @SequenceGenerator(
            name = "asset_seq",
            sequenceName = "asset_sequence"
    )
    @GeneratedValue(strategy =
            GenerationType.SEQUENCE,
            generator = "asset_seq")
    private Long id;

    @Column(nullable = false)
    private String symbol;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal purchasePrice;

    @Column(nullable = false, precision = 20, scale = 8)
    private BigDecimal quantity;

    @ManyToOne
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol.toUpperCase();
    }

}
