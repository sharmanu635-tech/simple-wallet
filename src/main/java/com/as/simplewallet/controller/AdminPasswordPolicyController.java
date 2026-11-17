package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.request.PasswordPolicyRequestDTO;
import com.as.simplewallet.payload.response.PasswordPolicyResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.PasswordPolicyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin - password policy")
@RestController
@RequestMapping("/admin/password-policy")
@RequiredArgsConstructor
public class AdminPasswordPolicyController {

    private final PasswordPolicyService passwordPolicyService;

    @Operation(summary = "View the password policy")
    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_PASSWORD_POLICY')")
    public ResponseEntity<WalletResponse<PasswordPolicyResponseDTO>> getPasswordPolicy()
            throws WalletException {
        PasswordPolicyResponseDTO policy = passwordPolicyService.getPasswordPolicy();
        return ResponseEntity.ok(WalletResponse.successResponse("POL101", policy));
    }

    @Operation(summary = "Update the password policy (it applies to new passwords only)")
    @PutMapping
    @PreAuthorize("hasAuthority('PER_UPDATE_PASSWORD_POLICY')")
    public ResponseEntity<WalletResponse<PasswordPolicyResponseDTO>> updatePasswordPolicy(
            @Valid @RequestBody PasswordPolicyRequestDTO requestDTO) throws WalletException {
        PasswordPolicyResponseDTO updated = passwordPolicyService.updatePasswordPolicy(requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("POL102", updated));
    }
}