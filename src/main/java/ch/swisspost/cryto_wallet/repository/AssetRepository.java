package ch.swisspost.cryto_wallet.repository;

import ch.swisspost.cryto_wallet.model.dto.response.WalletAssetInfo;
import ch.swisspost.cryto_wallet.model.entity.Asset;
import ch.swisspost.cryto_wallet.model.entity.Wallet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    @Query("SELECT DISTINCT a.symbol FROM Asset a ORDER BY a.symbol")
    Page<String> findDistinctSymbols(Pageable pageable);

    @Query("""
        SELECT new ch.swisspost.cryto_wallet.model.dto.response.WalletAssetInfo(
            a.symbol,
            a.quantity,
            p.price,
            a.quantity * p.price
        ) 
        FROM Asset a
        JOIN AssetPrice p ON p.symbol = a.symbol
        WHERE a.wallet.uuid = :walletId
    """)
    List<WalletAssetInfo> findWalletAssetInfo(UUID walletId);

    Optional<Asset> findByWalletAndSymbol(Wallet wallet, String symbol);
}
