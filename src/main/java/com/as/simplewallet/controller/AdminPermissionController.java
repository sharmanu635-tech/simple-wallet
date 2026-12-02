package com.as.simplewallet.controller;

import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.MyPermissionsResponseDTO;
import com.as.simplewallet.payload.response.PermissionResponseDTO;
import com.as.simplewallet.payload.request.RolePermissionsRequestDTO;
import com.as.simplewallet.payload.response.RoleResponseDTO;
import com.as.simplewallet.payload.response.WalletResponse;
import com.as.simplewallet.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Admin - roles and permissions")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminPermissionController {

    private static final String ROLE_PREFIX = "ROLE_";
    private static final String PERMISSION_PREFIX = "PER_";

    private final PermissionService permissionService;

    @Operation(summary = "All the permissions of the system")
    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('PER_VIEW_PERMISSION')")
    public ResponseEntity<WalletResponse<List<PermissionResponseDTO>>> getPermissions() {
        return ResponseEntity.ok(WalletResponse.successResponse("PER101",
                permissionService.getAllPermissions()));
    }

    // the roles and permissions of admins
    @Operation(summary = "The roles and permissions of the logged-in admin")
    @GetMapping("/permissions/me")
    @PreAuthorize("hasRole('ADMIN')")
    //authentication is the logged in user
    public ResponseEntity<WalletResponse<MyPermissionsResponseDTO>> getMyPermissions(
            Authentication authentication) {
        List<String> authorities = authentication.getAuthorities().stream()
                //a->a.getauthorities()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();

        List<String> roles = authorities.stream()
                .filter(a -> a.startsWith(ROLE_PREFIX))
                .map(a -> a.substring(ROLE_PREFIX.length()))
                .toList();
        List<String> permissions = authorities.stream()
                .filter(a -> a.startsWith(PERMISSION_PREFIX))
                .toList();

        return ResponseEntity.ok(WalletResponse.successResponse("PER102",
                MyPermissionsResponseDTO.builder().roles(roles).permissions(permissions).build()));
    }

    @Operation(summary = "Every role with its permissions")
    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('PER_VIEW_ROLE')")
    public ResponseEntity<WalletResponse<List<RoleResponseDTO>>> getRoles() {
        return ResponseEntity.ok(WalletResponse.successResponse("PER103", permissionService.getRoles()));
    }

    @Operation(summary = "Replace the permissions of a role (not for SUPER_ADMIN)")
    @PutMapping("/roles/{role}/permissions")
    @PreAuthorize("hasAuthority('PER_UPDATE_ROLE_PERMISSIONS')")
    public ResponseEntity<WalletResponse<RoleResponseDTO>> updateRolePermissions(
            @PathVariable AdminRoleEnums role,
            @Valid @RequestBody RolePermissionsRequestDTO requestDTO) throws WalletException {
        RoleResponseDTO updated = permissionService.updateRolePermissions(role, requestDTO);
        return ResponseEntity.ok(WalletResponse.successResponse("PER104", updated));
    }
}