package ch.swisspost.cryto_wallet.controller;

import ch.swisspost.cryto_wallet.model.dto.request.AddAssetRequest;
import ch.swisspost.cryto_wallet.model.dto.request.CreateWalletRequest;
import ch.swisspost.cryto_wallet.model.dto.response.AddAssetResponse;
import ch.swisspost.cryto_wallet.model.dto.response.CreateWalletResponse;
import ch.swisspost.cryto_wallet.model.dto.response.WalletInfoResponse;
import ch.swisspost.cryto_wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final WalletService walletService;

    @PostMapping
    public ResponseEntity<CreateWalletResponse> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(walletService.createWallet(request));
    }

    @GetMapping("/{walletId}")
    public WalletInfoResponse getWallet(@PathVariable UUID walletId) {
        return walletService.getWalletInfo(walletId);
    }

    @PostMapping("/{walletId}/assets")
    public ResponseEntity<AddAssetResponse> addAsset(
            @PathVariable UUID walletId,
            @Valid @RequestBody AddAssetRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(walletService.addAssetToWallet(walletId, request));
    }
}