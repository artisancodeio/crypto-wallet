package ch.swisspost.cryto_wallet.service.impl;

import ch.swisspost.cryto_wallet.exception.domain.AssetPriceNotFoundException;
import ch.swisspost.cryto_wallet.exception.domain.DuplicatedEmailException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidAssetPriceException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidSymbolException;
import ch.swisspost.cryto_wallet.exception.domain.WalletNotFoundException;
import ch.swisspost.cryto_wallet.model.dto.request.AddAssetRequest;
import ch.swisspost.cryto_wallet.model.dto.request.CreateWalletRequest;
import ch.swisspost.cryto_wallet.model.dto.response.AddAssetResponse;
import ch.swisspost.cryto_wallet.model.dto.response.WalletAssetInfo;
import ch.swisspost.cryto_wallet.model.entity.Asset;
import ch.swisspost.cryto_wallet.model.entity.Wallet;
import ch.swisspost.cryto_wallet.proxy.AssetPriceProvider;
import ch.swisspost.cryto_wallet.proxy.coincap.dto.CoinCapAssetInfo;
import ch.swisspost.cryto_wallet.repository.AssetRepository;
import ch.swisspost.cryto_wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WalletServiceImplTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private AssetRepository assetRepository;

    @Mock
    private AssetPriceProvider assetPriceProvider;

    @InjectMocks
    private WalletServiceImpl service;

    @Test
    void shouldCreateWalletSuccessfully() {
        var request = CreateWalletRequest.builder()
                .email("email@swisspost.ch")
                .build();

        var saved = new Wallet();
        saved.setUuid(UUID.randomUUID());
        saved.setEmail(request.email());
        saved.setCreatedAt(LocalDateTime.now());

        when(walletRepository.findByEmail(request.email()))
                .thenReturn(Optional.empty());

        when(walletRepository.save(any(Wallet.class)))
                .thenReturn(saved);

        var response = service.createWallet(request);

        assertEquals(saved.getUuid(), response.id());
        assertEquals(saved.getEmail(), response.email());
    }

    @Test
    void shouldThrowWhenEmailExists() {
        var request = CreateWalletRequest.builder()
                .email("duplicate@swisspost.ch")
                .build();

        when(walletRepository.findByEmail(request.email()))
                .thenReturn(Optional.of(new Wallet()));

        assertThrows(DuplicatedEmailException.class,
                () -> service.createWallet(request));
    }

    @Test
    void shouldGetWalletInfoSuccessfully() {
        var walletUuid = UUID.randomUUID();

        var wallet = new Wallet();
        wallet.setUuid(walletUuid);

        when(walletRepository.findById(walletUuid))
                .thenReturn(Optional.of(wallet));

        var btc = WalletAssetInfo.builder()
                .symbol("BTC")
                .quantity(new BigDecimal("0.5"))
                .price(new BigDecimal("40000"))
                .value(new BigDecimal("20000"))
                .build();

        var eth = WalletAssetInfo.builder()
                .symbol("ETH")
                .quantity(new BigDecimal("1.0"))
                .price(new BigDecimal("2000"))
                .value(new BigDecimal("2000"))
                .build();

        when(assetRepository.findWalletAssetInfo(walletUuid))
                .thenReturn(List.of(btc, eth));

        var response = service.getWalletInfo(walletUuid);

        assertEquals(walletUuid, response.id());
        assertEquals(new BigDecimal(22000), response.total());
        assertEquals(2, response.assets().size());
    }

    @Test
    void shouldThrownWhenWalletNotFound() {
        var walletUuid = UUID.randomUUID();

        when(walletRepository.findById(walletUuid))
                .thenReturn(Optional.empty());

        assertThrows(WalletNotFoundException.class,
                () -> service.getWalletInfo(walletUuid));
    }

    @Test
    void shouldGetWalletInfoWithEmptyAssets() {
        var walletUuid = UUID.randomUUID();

        var wallet = new Wallet();
        wallet.setUuid(walletUuid);

        when(walletRepository.findById(walletUuid))
                .thenReturn(Optional.of(wallet));

        when(assetRepository.findWalletAssetInfo(walletUuid))
                .thenReturn(List.of());

        var response = service.getWalletInfo(walletUuid);

        assertEquals(BigDecimal.ZERO, response.total());
        assertTrue(response.assets().isEmpty());
    }

    @Test
    void shouldAddAssetToWalletAndCreatesNewAsset() {
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setUuid(walletId);

        AddAssetRequest request = new AddAssetRequest("BTC", BigDecimal.valueOf(30000), BigDecimal.ONE);

        when(walletRepository.findById(walletId))
                .thenReturn(Optional.of(wallet));

        when(assetRepository.findByWalletAndSymbol(wallet, "BTC"))
                .thenReturn(Optional.empty());

        when(assetPriceProvider.getAssetInfo("BTC"))
                .thenReturn(new CoinCapAssetInfo("bitcoin", BigDecimal.valueOf(40000)));

        Asset saved = new Asset();
        saved.setId(1L);
        saved.setSymbol("BTC");
        saved.setQuantity(BigDecimal.ONE);
        saved.setPurchasePrice(BigDecimal.valueOf(30000));

        when(assetRepository.save(any(Asset.class)))
                .thenReturn(saved);

        AddAssetResponse response = service.addAssetToWallet(walletId, request);

        assertThat(response.symbol()).isEqualTo("BTC");
        assertThat(response.quantity()).isEqualTo(BigDecimal.ONE);
        assertThat(response.price()).isEqualTo(BigDecimal.valueOf(30000));
    }

    @Test
    void shouldAddAssetToWalletAndMergesExistingAsset() {
        UUID walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setUuid(walletId);

        AddAssetRequest request = new AddAssetRequest("BTC", BigDecimal.valueOf(20000), BigDecimal.ONE);

        Asset existing = new Asset();
        existing.setSymbol("BTC");
        existing.setQuantity(BigDecimal.ONE);
        existing.setPurchasePrice(BigDecimal.valueOf(30000));

        when(walletRepository.findById(walletId))
                .thenReturn(Optional.of(wallet));

        when(assetRepository.findByWalletAndSymbol(wallet, "BTC"))
                .thenReturn(Optional.of(existing));

        when(assetPriceProvider.getAssetInfo("BTC"))
                .thenReturn(new CoinCapAssetInfo("bitcoin", BigDecimal.valueOf(40000)));

        when(assetRepository.save(any(Asset.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        var response = service.addAssetToWallet(walletId, request);

        assertThat(response.quantity()).isEqualTo(BigDecimal.valueOf(2));
        assertThat(response.price()).isEqualTo(BigDecimal.valueOf(25000).setScale(8));
    }

    @Test
    void shouldAddAssetToWalletAndInvalidSymbolFormat() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId))
                .thenReturn(Optional.of(new Wallet()));

        AddAssetRequest request = new AddAssetRequest("bt$", BigDecimal.TEN, BigDecimal.ONE);

        assertThatThrownBy(() -> service.addAssetToWallet(walletId, request))
                .isInstanceOf(InvalidSymbolException.class);
    }

    @Test
    void shouldAddAssetToWalletAndSymbolDoesNotExist() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId)).thenReturn(Optional.of(new Wallet()));

        AddAssetRequest request = new AddAssetRequest("BTC", BigDecimal.TEN, BigDecimal.ONE);

        when(assetPriceProvider.getAssetInfo("BTC"))
                .thenThrow(new AssetPriceNotFoundException("BTC"));

        assertThatThrownBy(() -> service.addAssetToWallet(walletId, request))
                .isInstanceOf(AssetPriceNotFoundException.class);
    }

    @Test
    void addAssetToWalletInvalidPrice() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId))
                .thenReturn(Optional.of(new Wallet()));

        AddAssetRequest request = new AddAssetRequest("BTC", BigDecimal.ZERO, BigDecimal.ONE);

        assertThatThrownBy(() -> service.addAssetToWallet(walletId, request))
                .isInstanceOf(InvalidAssetPriceException.class);
    }

    @Test
    void shouldTestAddAssetToWalletNotFound() {
        UUID walletId = UUID.randomUUID();

        when(walletRepository.findById(walletId))
                .thenReturn(Optional.empty());

        AddAssetRequest request = new AddAssetRequest("BTC", BigDecimal.TEN, BigDecimal.ONE);

        assertThatThrownBy(() -> service.addAssetToWallet(walletId, request))
                .isInstanceOf(WalletNotFoundException.class);
    }
}