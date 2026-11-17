package com.as.simplewallet.controller;

import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.FeeSettingRequestDTO;
import com.as.simplewallet.payload.response.FeeSettingResponseDTO;
import com.as.simplewallet.payload.request.LimitRequestDTO;
import com.as.simplewallet.payload.response.LimitResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminSettingsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin - fees and limits")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminSettingsController {

    private final AdminSettingsService adminSettingsService;

    @Operation(summary = "View the fee settings")
    @GetMapping("/fees")
    @PreAuthorize("hasAuthority('PER_VIEW_FEE')")
    public ResponseEntity<WalletResponse<List<FeeSettingResponseDTO>>> getFees() {
        return ResponseEntity.ok(WalletResponse.successResponse("FEE101", adminSettingsService.getFees()));
    }

    @Operation(summary = "Update the fee of a transaction type (TRANSFER or WITHDRAWAL)")
    @PutMapping("/fees/{type}")
    @PreAuthorize("hasAuthority('PER_UPDATE_FEE')")
    public ResponseEntity<WalletResponse<FeeSettingResponseDTO>> updateFee(
            @PathVariable TransactionTypeEnums type,
            @Valid @RequestBody FeeSettingRequestDTO requestDTO) throws WalletException {
        FeeSettingResponseDTO fee = adminSettingsService.updateFee(type, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("FEE102", fee));
    }

    @Operation(summary = "View the transaction limits")
    @GetMapping("/limits")
    @PreAuthorize("hasAuthority('PER_VIEW_LIMIT')")
    public ResponseEntity<WalletResponse<List<LimitResponseDTO>>> getLimits() {
        return ResponseEntity.ok(WalletResponse.successResponse("LIM101", adminSettingsService.getLimits()));
    }

    @Operation(summary = "Update the limits of a transaction type")
    @PutMapping("/limits/{type}")
    @PreAuthorize("hasAuthority('PER_UPDATE_LIMIT')")
    public ResponseEntity<WalletResponse<LimitResponseDTO>> updateLimit(
            @PathVariable TransactionTypeEnums type,
            @Valid @RequestBody LimitRequestDTO requestDTO) throws WalletException {
        LimitResponseDTO limit = adminSettingsService.updateLimit(type, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("LIM102", limit));
    }
}