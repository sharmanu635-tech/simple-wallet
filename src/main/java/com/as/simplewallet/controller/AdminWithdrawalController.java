package com.as.simplewallet.controller;

import com.as.simplewallet.enums.WithdrawalStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminWithdrawalResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.request.RejectWithdrawalRequestDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminWithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

@Tag(name = "Admin - withdrawals")
@RestController
@RequestMapping("/admin/withdrawals")
@RequiredArgsConstructor
public class AdminWithdrawalController {

    private final AdminWithdrawalService adminWithdrawalService;

    @Operation(summary = "List the withdrawal requests (optional status filter)")
    @GetMapping
    @PreAuthorize("hasAuthority('PER_LIST_WITHDRAWALS')")
    public ResponseEntity<WalletResponse<PageResponseDTO<AdminWithdrawalResponseDTO>>> getWithdrawals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) WithdrawalStatusEnums status) throws WalletException {
        PageResponseDTO<AdminWithdrawalResponseDTO> withdrawals =
                adminWithdrawalService.getWithdrawals(page, size, sortBy, sortDir, status);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR107", withdrawals));
    }

    @Operation(summary = "View one withdrawal request")
    @GetMapping("/{withdrawalId}")
    @PreAuthorize("hasAuthority('PER_VIEW_WITHDRAWAL')")
    public ResponseEntity<WalletResponse<AdminWithdrawalResponseDTO>> getWithdrawal(
            @PathVariable Integer withdrawalId) throws WalletException {
        AdminWithdrawalResponseDTO withdrawal = adminWithdrawalService.getWithdrawal(withdrawalId);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR108", withdrawal));
    }

    @Operation(summary = "Approve a withdrawal request")
    @PostMapping("/{withdrawalId}/approve")
    @PreAuthorize("hasAuthority('PER_APPROVE_WITHDRAWAL')")
    public ResponseEntity<WalletResponse<AdminWithdrawalResponseDTO>> approve(
            Authentication authentication,
            @PathVariable Integer withdrawalId) throws WalletException {
        AdminWithdrawalResponseDTO withdrawal =
                adminWithdrawalService.approve(authentication.getName(), withdrawalId);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR105", withdrawal));
    }

    @Operation(summary = "Reject a withdrawal request (a reason is required, the money goes back)")
    @PostMapping("/{withdrawalId}/reject")
    @PreAuthorize("hasAuthority('PER_REJECT_WITHDRAWAL')")
    public ResponseEntity<WalletResponse<AdminWithdrawalResponseDTO>> reject(
            Authentication authentication,
            @PathVariable Integer withdrawalId,
            @Valid @RequestBody RejectWithdrawalRequestDTO requestDTO) throws WalletException {
        AdminWithdrawalResponseDTO withdrawal =
                adminWithdrawalService.reject(authentication.getName(), withdrawalId, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("WDR106", withdrawal));
    }
}