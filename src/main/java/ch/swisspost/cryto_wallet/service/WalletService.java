package ch.swisspost.cryto_wallet.service;

import ch.swisspost.cryto_wallet.model.dto.request.AddAssetRequest;
import ch.swisspost.cryto_wallet.model.dto.request.CreateWalletRequest;
import ch.swisspost.cryto_wallet.model.dto.response.AddAssetResponse;
import ch.swisspost.cryto_wallet.model.dto.response.CreateWalletResponse;
import ch.swisspost.cryto_wallet.model.dto.response.WalletInfoResponse;

import java.util.UUID;

/**
 * Service interface defining the core operations for managing crypto wallets.
 *
 * <p>This service provides functionality for creating wallets, retrieving wallet
 * information, and adding assets to an existing wallet. Implementations of this
 * interface are responsible for enforcing business rules such as wallet existence,
 * asset validation, and balance updates.</p>
 */
public interface WalletService {

    /**
     * Creates a new wallet based on the provided request data.
     *
     * <p>Implementations should validate the request, initialize the wallet with
     * default values, and persist it in the underlying storage.</p>
     *
     * @param request the data required to create a new wallet
     * @return a response containing the newly created wallet's details
     */
    CreateWalletResponse createWallet(CreateWalletRequest request);

    /**
     * Retrieves detailed information about a specific wallet.
     *
     * <p>If the wallet does not exist, implementations should throw an appropriate
     * exception (e.g., {@code WalletNotFoundException}).</p>
     *
     * @param walletId the unique identifier of the wallet
     * @return a response containing wallet metadata and asset information
     */
    WalletInfoResponse getWalletInfo(UUID walletId);

    /**
     * Adds a new asset to an existing wallet.
     *
     * <p>Implementations should validate the asset, ensure the wallet exists,
     * and update the wallet's asset list accordingly.</p>
     *
     * @param walletId the wallet to which the asset will be added
     * @param request  the asset details to add
     * @return a response containing the updated asset information for the wallet
     */
    AddAssetResponse addAssetToWallet(UUID walletId, AddAssetRequest request);
}
