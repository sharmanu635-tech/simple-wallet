package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.ChangePinRequestDTO;
import com.as.simplewallet.payload.request.ResetPinRequestDTO;
import com.as.simplewallet.payload.request.SetPinRequestDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.PinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transaction PIN")
@RestController
@RequestMapping("/pin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
public class PinController {

    private final PinService pinService;

    @Operation(summary = "Set the transaction PIN (only when no PIN exists yet)")
    @PostMapping
    public ResponseEntity<WalletResponse<Void>> setPin(
            Authentication authentication,
            @Valid @RequestBody SetPinRequestDTO requestDTO) throws WalletException {
        pinService.setPin(authentication.getName(), requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("PIN101", null));
    }

    @Operation(summary = "Change the PIN (the current PIN is needed)")
    @PutMapping
    public ResponseEntity<WalletResponse<Void>> changePin(
            Authentication authentication,
            @Valid @RequestBody ChangePinRequestDTO requestDTO) throws WalletException {
        pinService.changePin(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("PIN102", null));
    }

    @Operation(summary = "Reset the PIN with the account password, also lifts a PIN lock")
    @PostMapping("/reset")
    public ResponseEntity<WalletResponse<Void>> resetPin(
            Authentication authentication,
            @Valid @RequestBody ResetPinRequestDTO requestDTO) throws WalletException {
        pinService.resetPin(authentication.getName(), requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("PIN103", null));
    }
}