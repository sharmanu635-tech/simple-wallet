package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.PermissionEntity;
import com.as.simplewallet.entity.RolePermissionEntity;
import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.PermissionMapper;
import com.as.simplewallet.payload.response.PermissionResponseDTO;
import com.as.simplewallet.payload.request.RolePermissionsRequestDTO;
import com.as.simplewallet.payload.response.RoleResponseDTO;
import com.as.simplewallet.repository.PermissionRepository;
import com.as.simplewallet.repository.RolePermissionRepository;
import com.as.simplewallet.service.PermissionService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionMapper permissionMapper;

    // kept in memory so the login filter does not hit the database on every request
    private volatile Map<AdminRoleEnums, Set<String>> cache;

    @Override
    public Set<String> getPermissionCodes(AdminRoleEnums adminRole) {
        if (adminRole == null) {
            return Set.of();
        }
        Map<AdminRoleEnums, Set<String>> current = cache;
        if (current == null) {
            reload();
            current = cache;
        }
        return current.getOrDefault(adminRole, Set.of());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> getAllPermissions() {
        return permissionMapper.toResponseList(permissionRepository.findAllByOrderByCodeAsc());
    }

    @Override
    public List<RoleResponseDTO> getRoles() {
        List<RoleResponseDTO> roles = new ArrayList<>();
        for (AdminRoleEnums role : AdminRoleEnums.values()) {
            List<String> codes = new ArrayList<>(getPermissionCodes(role));
            codes.sort(String::compareTo);
            roles.add(RoleResponseDTO.builder().role(role).permissions(codes).build());
        }
        return roles;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleResponseDTO updateRolePermissions(AdminRoleEnums role, RolePermissionsRequestDTO requestDTO)
            throws WalletException {
        if (role == AdminRoleEnums.SUPER_ADMIN) {
            throw GenericExceptions.superAdminRoleFixed();
        }

        // every code must exist, and the same code twice counts once
        Set<String> codes = new LinkedHashSet<>();
        for (String code : requestDTO.getPermissions()) {
            codes.add(code.trim().toUpperCase());
        }

        List<PermissionEntity> permissions = new ArrayList<>();
        for (String code : codes) {
            permissions.add(permissionRepository.findByCode(code)
                    .orElseThrow(() -> GenericExceptions.permissionNotFound(code)));
        }

        rolePermissionRepository.deleteByAdminRole(role);
        for (PermissionEntity permission : permissions) {
            rolePermissionRepository.save(RolePermissionEntity.builder()
                    .adminRole(role)
                    .permission(permission)
                    .build());
        }

        reload();

        List<String> saved = new ArrayList<>(getPermissionCodes(role));
        saved.sort(String::compareTo);
        return RoleResponseDTO.builder().role(role).permissions(saved).build();
    }

    @Override
    public void reload() {
        Set<String> all = new HashSet<>();
        for (PermissionEntity permission : permissionRepository.findAll()) {
            all.add(permission.getCode());
        }

        Map<AdminRoleEnums, Set<String>> fresh = new EnumMap<>(AdminRoleEnums.class);
        for (AdminRoleEnums role : AdminRoleEnums.values()) {
            if (role == AdminRoleEnums.SUPER_ADMIN) {
                // the super admin always holds every permission
                fresh.put(role, Set.copyOf(all));
            } else {
                fresh.put(role, Set.copyOf(rolePermissionRepository.findCodesByAdminRole(role)));
            }
        }
        cache = fresh;
    }
}