package com.as.simplewallet.controller;

import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.request.AssignRoleRequestDTO;
import com.as.simplewallet.payload.request.CreateAdminRequestDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminAccountService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin - accounts")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAccountController {

    private final AdminAccountService adminAccountService;

    @Operation(summary = "Create an admin. A temporary password and a token are emailed to the admin")
    @PostMapping("/admins")
    @PreAuthorize("hasAuthority('PER_CREATE_ADMIN')")
    public ResponseEntity<WalletResponse<AdminUserResponseDTO>> createAdmin(
            @Valid @RequestBody CreateAdminRequestDTO requestDTO) throws WalletException {
        AdminUserResponseDTO admin = adminAccountService.createAdmin(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WalletResponse.successResponse("ADM101", admin));
    }

    @Operation(summary = "List the admins")
    @GetMapping("/admins")
    @PreAuthorize("hasAuthority('PER_LIST_ADMINS')")
    public ResponseEntity<WalletResponse<List<AdminUserResponseDTO>>> getAdmins() {
        return ResponseEntity.ok(WalletResponse.successResponse("ADM102", adminAccountService.getAdmins()));
    }

    @Operation(summary = "Change the role of an admin")
    @PutMapping("/admins/{userId}/role")
    @PreAuthorize("hasAuthority('PER_ASSIGN_ROLE')")
    public ResponseEntity<WalletResponse<AdminUserResponseDTO>> assignRole(
            @PathVariable Integer userId,
            @Valid @RequestBody AssignRoleRequestDTO requestDTO) throws WalletException {
        AdminUserResponseDTO admin = adminAccountService.assignRole(userId, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("ADM103", admin));
    }

    @Operation(summary = "Reset the password of a user or an admin. A temporary password and a token are emailed")
    @PostMapping("/users/{userId}/reset-password")
    @PreAuthorize("hasAuthority('PER_RESET_PASSWORD')")
    public ResponseEntity<WalletResponse<Void>> resetPassword(
            Authentication authentication,
            @PathVariable Integer userId) throws WalletException {
        adminAccountService.resetPassword(authentication.getName(), userId);
        return ResponseEntity.ok(WalletResponse.successResponse("ADM104", null));
    }
}