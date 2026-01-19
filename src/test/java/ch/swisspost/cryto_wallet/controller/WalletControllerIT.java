package ch.swisspost.cryto_wallet.controller;

import ch.swisspost.cryto_wallet.model.entity.Asset;
import ch.swisspost.cryto_wallet.model.entity.AssetPrice;
import ch.swisspost.cryto_wallet.model.entity.Wallet;
import ch.swisspost.cryto_wallet.repository.AssetPriceRepository;
import ch.swisspost.cryto_wallet.repository.AssetRepository;
import ch.swisspost.cryto_wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WalletControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private AssetRepository assetRepository;

    @Autowired
    private AssetPriceRepository assetPriceRepository;

    @Test
    void testCreateWalletEndpoint() throws Exception {
        mockMvc.perform(post("/api/v1/wallets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{ \"email\": \"dummy@email.com\" }"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("dummy@email.com"));
    }

    @Test
    void testGetWalletInfoEndpoint() throws Exception {
        Wallet wallet = new Wallet();
        wallet.setEmail("test@email.com");
        wallet.setCreatedAt(LocalDateTime.now());
        walletRepository.save(wallet);

        Asset asset = new Asset();
        asset.setWallet(wallet);
        asset.setSymbol("BTC");
        asset.setPurchasePrice(new BigDecimal("5000"));
        asset.setQuantity(new BigDecimal("1.5"));
        asset.setCreatedAt(LocalDateTime.now());
        assetRepository.save(asset);

        // Create price
        AssetPrice price = new AssetPrice();
        price.setSymbol("BTC");
        price.setPrice(new BigDecimal("10000"));
        price.setUpdatedAt(LocalDateTime.now());
        assetPriceRepository.save(price);

        mockMvc.perform(get("/api/v1/wallets/" + wallet.getUuid()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(wallet.getUuid().toString()))
                .andExpect(jsonPath("$.total").value("15000.00000000"))
                .andExpect(jsonPath("$.assets[0].symbol").value("BTC"))
                .andExpect(jsonPath("$.assets[0].quantity").value("1.50000000"))
                .andExpect(jsonPath("$.assets[0].value").value("15000.00000000"));
    }
}
