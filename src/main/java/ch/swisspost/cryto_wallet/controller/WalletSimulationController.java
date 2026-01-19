package ch.swisspost.cryto_wallet.controller;

import ch.swisspost.cryto_wallet.model.dto.request.WalletSimulationRequest;
import ch.swisspost.cryto_wallet.model.dto.response.WalletSimulationResponse;
import ch.swisspost.cryto_wallet.service.WalletSimulationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/simulation")
public class WalletSimulationController {

    private final WalletSimulationService walletSimulationService;

    @PostMapping
    public WalletSimulationResponse simulate(
            @RequestBody WalletSimulationRequest request,
            @RequestParam(required = false) String date) {

        LocalDate targetDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        return walletSimulationService.simulate(request, targetDate);
    }
}
