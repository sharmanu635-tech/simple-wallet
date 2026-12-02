package com.as.simplewallet.controller;

import com.as.simplewallet.enums.UserStatusEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.AdminUserDetailResponseDTO;
import com.as.simplewallet.payload.response.AdminUserResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin - users")
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;
    //View all users/search
    @Operation(summary = "Search the users (email, mobile number or name) with an optional status filter")
    @GetMapping
    @PreAuthorize("hasAuthority('PER_LIST_USERS')")
    public ResponseEntity<WalletResponse<PageResponseDTO<AdminUserResponseDTO>>> searchUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserStatusEnums status) throws WalletException {
        PageResponseDTO<AdminUserResponseDTO> users =
                adminUserService.searchUsers(page, size, sortBy, sortDir, search, status);
        return ResponseEntity.ok(WalletResponse.successResponse("ADM106", users));
    }
    //View one user
    @Operation(summary = "View one user: wallet, reward points and latest transactions")
    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('PER_VIEW_USER')")
    public ResponseEntity<WalletResponse<AdminUserDetailResponseDTO>> getUser(
            @PathVariable Integer userId) throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("ADM107", adminUserService.getUser(userId)));
    }
    //Block a User
    @Operation(summary = "Block a user")
    @PostMapping("/{userId}/block")
    @PreAuthorize("hasAuthority('PER_BLOCK_USER')")
    public ResponseEntity<WalletResponse<AdminUserResponseDTO>> blockUser(
            @PathVariable Integer userId) throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("ADM108", adminUserService.blockUser(userId)));
    }

    @Operation(summary = "Unblock a user")
    @PostMapping("/{userId}/unblock")
    @PreAuthorize("hasAuthority('PER_UNBLOCK_USER')")
    public ResponseEntity<WalletResponse<AdminUserResponseDTO>> unblockUser(
            @PathVariable Integer userId) throws WalletException {
        return ResponseEntity.ok(WalletResponse.successResponse("ADM109", adminUserService.unblockUser(userId)));
    }
}