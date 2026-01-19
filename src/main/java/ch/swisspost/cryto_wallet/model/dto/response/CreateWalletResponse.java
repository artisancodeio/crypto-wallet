package ch.swisspost.cryto_wallet.model.dto.response;

import java.util.UUID;

public record CreateWalletResponse(UUID id, String email) {}