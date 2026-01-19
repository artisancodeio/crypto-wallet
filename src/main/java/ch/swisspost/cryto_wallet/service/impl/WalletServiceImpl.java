package ch.swisspost.cryto_wallet.service.impl;

import ch.swisspost.cryto_wallet.exception.domain.AssetPriceNotFoundException;
import ch.swisspost.cryto_wallet.exception.domain.DuplicatedEmailException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidAssetPriceException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidSymbolException;
import ch.swisspost.cryto_wallet.exception.domain.WalletNotFoundException;
import ch.swisspost.cryto_wallet.exception.infrastructure.ExternalProviderException;
import ch.swisspost.cryto_wallet.model.dto.request.AddAssetRequest;
import ch.swisspost.cryto_wallet.model.dto.request.CreateWalletRequest;
import ch.swisspost.cryto_wallet.model.dto.response.AddAssetResponse;
import ch.swisspost.cryto_wallet.model.dto.response.CreateWalletResponse;
import ch.swisspost.cryto_wallet.model.dto.response.WalletAssetInfo;
import ch.swisspost.cryto_wallet.model.dto.response.WalletInfoResponse;
import ch.swisspost.cryto_wallet.model.entity.Asset;
import ch.swisspost.cryto_wallet.model.entity.Wallet;
import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.repository.AssetRepository;
import ch.swisspost.cryto_wallet.repository.WalletRepository;
import ch.swisspost.cryto_wallet.service.WalletService;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class WalletServiceImpl implements WalletService {

    public static final String SYMBOL_PATTERN = "^[A-Z0-9]{2,10}$";

    private final WalletRepository walletRepository;
    private final AssetRepository assetRepository;
    private final AssetPriceProvider assetPriceProvider;

    public WalletServiceImpl(
            WalletRepository walletRepository,
            AssetRepository assetRepository,
            @Qualifier("cachedAssetPriceProvider") AssetPriceProvider assetPriceProvider) {

        this.walletRepository = walletRepository;
        this.assetRepository = assetRepository;
        this.assetPriceProvider = assetPriceProvider;
    }

    @Override
    @Transactional
    public CreateWalletResponse createWallet(CreateWalletRequest request) {
        Optional<Wallet> byEmail = walletRepository.findByEmail(request.email());
        if (byEmail.isPresent()) {
            throw new DuplicatedEmailException(request.email());
        }

        Wallet wallet = new Wallet();
        wallet.setEmail(request.email());

        Wallet saved = walletRepository.save(wallet);
        return new CreateWalletResponse(saved.getUuid(), saved.getEmail());
    }

    @Override
    public WalletInfoResponse getWalletInfo(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        List<WalletAssetInfo> assets = assetRepository.findWalletAssetInfo(walletId);

        BigDecimal total = assets.stream()
                .map(WalletAssetInfo::value)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new WalletInfoResponse(wallet.getUuid(), total, assets);
    }

    @Override
    @Transactional
    public AddAssetResponse addAssetToWallet(UUID walletId, AddAssetRequest request) {

        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        String symbol = normalizeSymbol(request.symbol());

        validateSymbolFormat(symbol);
        validateSymbolExists(symbol);
        validatePrice(request.price());

        Asset asset = assetRepository.findByWalletAndSymbol(wallet, symbol)
                .map(existing -> mergeAsset(existing, request))
                .orElseGet(() -> createNewAsset(wallet, symbol, request));

        Asset saved = assetRepository.save(asset);

        return new AddAssetResponse(
                saved.getId(),
                saved.getSymbol(),
                saved.getQuantity(),
                saved.getPurchasePrice(),
                saved.getQuantity().multiply(saved.getPurchasePrice()));
    }

    private static String normalizeSymbol(String symbol) {
        return symbol.toUpperCase();
    }

    private void validateSymbolFormat(String symbol) {
        if (!symbol.matches(SYMBOL_PATTERN)) {
            throw new InvalidSymbolException(symbol);
        }
    }

    private void validateSymbolExists(String symbol) {
        try {
            assetPriceProvider.getAssetInfo(symbol);
        } catch (AssetPriceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ExternalProviderException("Error validating asset price", e);
        }
    }

    private static void validatePrice(@NotNull(message = "Price is required") BigDecimal price) {
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAssetPriceException(price);
        }
    }

    private Asset mergeAsset(Asset asset, AddAssetRequest request) {
        BigDecimal oldQuantity = asset.getQuantity();
        BigDecimal oldPrice = asset.getPurchasePrice();

        BigDecimal newQuantity = request.quantity();
        BigDecimal newPrice = request.price();

        BigDecimal totalQuantity = oldQuantity.add(newQuantity);

        BigDecimal weightedAvgPrice = (oldQuantity.multiply(oldPrice)
                .add(newQuantity.multiply(newPrice)))
                .divide(totalQuantity, 8, RoundingMode.HALF_UP);

        asset.setQuantity(totalQuantity);
        asset.setPurchasePrice(weightedAvgPrice);
        asset.setUpdatedAt(LocalDateTime.now());

        return asset;
    }

    private Asset createNewAsset(Wallet wallet, String symbol, AddAssetRequest request) {
        Asset asset = new Asset();
        asset.setSymbol(symbol);
        asset.setPurchasePrice(request.price());
        asset.setQuantity(request.quantity());
        asset.setWallet(wallet);
        return asset;
    }
}