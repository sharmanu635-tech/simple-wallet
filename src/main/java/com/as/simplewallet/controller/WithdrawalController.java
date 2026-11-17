package com.as.simplewallet.controller;

import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.payload.request.WithdrawalPreviewRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalPreviewResponseDTO;
import com.as.simplewallet.payload.request.WithdrawalRequestDTO;
import com.as.simplewallet.payload.response.WithdrawalResponseDTO;
import com.as.simplewallet.service.WithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Withdrawals")
@RestController
@RequestMapping("/withdrawals")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class WithdrawalController {

    private final WithdrawalService withdrawalService;

    @Operation(summary = "Request a withdrawal to a bank account (the PIN is needed)")
    @PostMapping
    public ResponseEntity<WalletResponse<WithdrawalResponseDTO>> requestWithdrawal(
            Authentication authentication,
            @Valid @RequestBody WithdrawalRequestDTO requestDTO) throws WalletException {
        WithdrawalResponseDTO withdrawal =
                withdrawalService.requestWithdrawal(authentication.getName(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("WDR101", withdrawal));
    }

    // the confirm screen: the fee and the total, before the PIN is asked
    @Operation(summary = "Preview a withdrawal: the fee and the total")
    @PostMapping("/preview")
    public ResponseEntity<WalletResponse<WithdrawalPreviewResponseDTO>> previewWithdrawal(
            Authentication authentication,
            @Valid @RequestBody WithdrawalPreviewRequestDTO requestDTO) throws WalletException {
        WithdrawalPreviewResponseDTO preview =
                withdrawalService.previewWithdrawal(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR102", preview));
    }

    @Operation(summary = "My withdrawal requests")
    @GetMapping
    public ResponseEntity<WalletResponse<PageResponseDTO<WithdrawalResponseDTO>>> getMyWithdrawals(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) WithdrawalStatusEnums status) throws WalletException {
        PageResponseDTO<WithdrawalResponseDTO> withdrawals = withdrawalService.getMyWithdrawals(
                authentication.getName(), page, size, sortBy, sortDir, status);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR103", withdrawals));
    }

    @Operation(summary = "One of my withdrawal requests")
    @GetMapping("/{withdrawalId}")
    public ResponseEntity<WalletResponse<WithdrawalResponseDTO>> getMyWithdrawal(
            Authentication authentication,
            @PathVariable Integer withdrawalId) throws WalletException {
        WithdrawalResponseDTO withdrawal =
                withdrawalService.getMyWithdrawal(authentication.getName(), withdrawalId);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR104", withdrawal));
    }
}