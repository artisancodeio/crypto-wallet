package ch.swisspost.cryto_wallet.service;

import ch.swisspost.cryto_wallet.model.dto.request.WalletSimulationRequest;
import ch.swisspost.cryto_wallet.model.dto.response.WalletSimulationResponse;

import java.time.LocalDate;

/**
 * Service interface responsible for simulating the projected value of a wallet
 * at a given point in time.
 *
 * <p>This service allows clients to estimate how a wallet's value would evolve
 * based on historical or hypothetical price data. Implementations may use
 * external price providers, cached historical data, or internal calculation
 * rules to compute the simulation result.</p>
 */
public interface WalletSimulationService {

    /**
     * Simulates the value of a wallet for a specific target date.
     *
     * <p>Implementations should validate the request, retrieve the necessary
     * asset price information, and compute the projected wallet value based on
     * the provided date. If the target date is in the past or future, the
     * simulation logic may differ depending on the business rules.</p>
     *
     * @param request    the simulation parameters, including wallet ID and assets
     * @param targetDate the date for which the wallet value should be simulated
     * @return a response containing the computed simulation result
     */
    WalletSimulationResponse simulate(WalletSimulationRequest request, LocalDate targetDate);
}