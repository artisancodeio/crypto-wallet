package ch.swisspost.cryto_wallet.exception;

import ch.swisspost.cryto_wallet.exception.domain.AssetPriceNotFoundException;
import ch.swisspost.cryto_wallet.exception.domain.DomainException;
import ch.swisspost.cryto_wallet.exception.domain.DuplicatedEmailException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidAssetPriceException;
import ch.swisspost.cryto_wallet.exception.domain.InvalidSymbolException;
import ch.swisspost.cryto_wallet.exception.domain.WalletNotFoundException;
import ch.swisspost.cryto_wallet.exception.infrastructure.ExternalProviderException;
import ch.swisspost.cryto_wallet.exception.infrastructure.InfrastructureException;
import ch.swisspost.cryto_wallet.model.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles all domain/business exceptions.
     * These represent user errors or invalid operations.
     */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(
            DomainException ex, HttpServletRequest request) {

        log.warn("Domain error: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                ex.getClass().getSimpleName(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Fallback for any unexpected or uncaught exception
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(
            Exception ex, HttpServletRequest request) {

        log.error("Unexpected error:", ex);

        var body = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred",
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }

    /**
     * Handles validation errors triggered by @Valid on request DTOs.
     * This exception occurs when the client sends invalid data that violates
     * Bean Validation constraints (e.g. @NotNull, @Email, @Positive).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        log.warn("Argument Validation error: {}", ex.getMessage());

        var message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Validation error");

        var body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                message,
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles the case where a user attempts to create a wallet with an email
     * that already exists in the system.
     */
    @ExceptionHandler(DuplicatedEmailException.class)
    public ResponseEntity<?> handleDuplicatedEmailException(
            DuplicatedEmailException ex, HttpServletRequest request) {

        log.warn("Duplicated email error: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }

    /**
     * Handles the case where a wallet is not found in the database.
     */
    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<?> handleWalletNotFound(
            WalletNotFoundException ex, HttpServletRequest request) {

        log.warn("Wallet not found: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles the case where a token price cannot be found in the external provider.
     * This usually means the symbol is unsupported.
     */
    @ExceptionHandler(AssetPriceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAssetPriceNotFound(
            AssetPriceNotFoundException ex, HttpServletRequest request) {

        log.warn("Asset price not found: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

    /**
     * Handles cases where the client provides an invalid asset symbol.
     * <p>
     * This exception indicates that the symbol does not match the expected
     * format (e.g., contains invalid characters, is too short/long, or does
     * not follow the uppercase alphanumeric pattern). Since this is a domain
     * validation error caused by incorrect client input, we return HTTP 400.
     */
    @ExceptionHandler(InvalidSymbolException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSymbolException(
            InvalidSymbolException ex,
            HttpServletRequest request) {

        log.warn("Invalid asset symbol provided: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles the case where the user provides an invalid asset price,
     * such as zero, negative values, or any price that violates business rules.
     */
    @ExceptionHandler(InvalidAssetPriceException.class)
    public ResponseEntity<ErrorResponse> handleInvalidAssetPriceException(
            InvalidAssetPriceException ex, HttpServletRequest request) {

        log.warn("Invalid asset price: {}", ex.getMessage());

        var body = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    /**
     * Handles infrastructure errors such as external API failures,
     * timeout, network issues, provider unavailability.
     * */
    public ResponseEntity<ErrorResponse> handleInfrastructureException(
            InfrastructureException ex, HttpServletRequest request) {

        log.error("Infrastructure error: {}", ex.getMessage(), ex);

        var body = new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                ex.getMessage(),
                ex.getClass().getSimpleName(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
    }

    /**
     * Handles infrastructure-level failures such as:
     * - external API downtime
     * - network issues
     * - timeouts
     * - unexpected provider errors
     *
     * These are NOT the client's fault.
     */
    @ExceptionHandler(ExternalProviderException.class)
    public ResponseEntity<ErrorResponse> handleExternalProviderException(
            ExternalProviderException ex, HttpServletRequest request) {

        log.error("External provider error: {}", ex.getMessage());

        var error = new ErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI(),
                Instant.now()
        );

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);

    }
}