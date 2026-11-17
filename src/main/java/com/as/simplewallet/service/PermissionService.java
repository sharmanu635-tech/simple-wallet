package com.as.simplewallet.service;

import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.PermissionResponseDTO;
import com.as.simplewallet.payload.request.RolePermissionsRequestDTO;
import com.as.simplewallet.payload.response.RoleResponseDTO;

import java.util.List;
import java.util.Set;

public interface PermissionService {

    // the permission codes of an admin role (SUPER_ADMIN gets all of them)
    Set<String> getPermissionCodes(AdminRoleEnums adminRole);

    List<PermissionResponseDTO> getAllPermissions();

    // every role with its permission codes
    List<RoleResponseDTO> getRoles();

    // replaces the permissions of a role (not allowed for SUPER_ADMIN)
    RoleResponseDTO updateRolePermissions(AdminRoleEnums role, RolePermissionsRequestDTO requestDTO)
            throws WalletException;

    // read the permissions from the database again
    void reload();
}