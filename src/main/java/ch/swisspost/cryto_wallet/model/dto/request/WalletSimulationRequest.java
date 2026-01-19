package ch.swisspost.cryto_wallet.model.dto.request;

import java.util.List;

public record WalletSimulationRequest(List<SimulationAssetRequest> assets) {}