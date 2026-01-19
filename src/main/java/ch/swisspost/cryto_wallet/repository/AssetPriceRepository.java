package ch.swisspost.cryto_wallet.repository;

import ch.swisspost.cryto_wallet.model.entity.AssetPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssetPriceRepository extends JpaRepository<AssetPrice, Long> {
    List<AssetPrice> findBySymbolIn(List<String> symbols);
}