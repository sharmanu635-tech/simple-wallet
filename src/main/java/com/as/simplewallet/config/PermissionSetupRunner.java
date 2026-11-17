package com.as.simplewallet.config;

import com.as.simplewallet.entity.PermissionEntity;
import com.as.simplewallet.entity.RolePermissionEntity;
import com.as.simplewallet.enums.AdminRoleEnums;
import com.as.simplewallet.payload.response.PermissionSeedDTO;
import com.as.simplewallet.repository.PermissionRepository;
import com.as.simplewallet.repository.RolePermissionRepository;
import com.as.simplewallet.service.PermissionService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class PermissionSetupRunner implements CommandLineRunner {

    private static final String FILE_NAME = "permission.json";
    private static final String CODE_PREFIX = "PER_";

    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final PermissionService permissionService;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void run(String... args) {
        List<PermissionSeedDTO> items = readFile();
        validate(items);

        int created = 0;
        for (PermissionSeedDTO item : items) {
            Optional<PermissionEntity> existing = permissionRepository.findByCode(item.getCode());

            if (existing.isPresent()) {
                // the name and the description is set, the role remains as it is
                PermissionEntity permission = existing.get();
                permission.setName(item.getName());
                permission.setDescription(item.getDescription());
                permissionRepository.save(permission);
                continue;
            }

            PermissionEntity permission = permissionRepository.save(PermissionEntity.builder()
                    .code(item.getCode())
                    .name(item.getName())
                    .description(item.getDescription())
                    .build());
            created++;

            for (String roleName : item.getRoles()) {
                AdminRoleEnums role = AdminRoleEnums.valueOf(roleName.trim().toUpperCase());
                if (role == AdminRoleEnums.SUPER_ADMIN) {
                    continue; // SUPER_ADMIN holds every permission
                }
                rolePermissionRepository.save(RolePermissionEntity.builder()
                        .adminRole(role)
                        .permission(permission)
                        .build());
            }
        }

        permissionService.reload();
        log.info("Permissions ready: {} in {}, {} new.", items.size(), FILE_NAME, created);
    }

    private List<PermissionSeedDTO> readFile() {
        try (InputStream in = new ClassPathResource(FILE_NAME).getInputStream()) {
            return objectMapper.readValue(in, new TypeReference<List<PermissionSeedDTO>>() { });
        } catch (IOException e) {
            throw new IllegalStateException(FILE_NAME + " is missing or is not valid JSON: "
                    + e.getMessage(), e);
        }
    }

    // mistake in the file stops the application at startup
    private void validate(List<PermissionSeedDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException(FILE_NAME + " has no permissions.");
        }
        Set<String> codes = new HashSet<>();
        for (PermissionSeedDTO item : items) {
            if (item.getCode() == null || !item.getCode().startsWith(CODE_PREFIX)) {
                throw new IllegalStateException(FILE_NAME + ": every code must start with "
                        + CODE_PREFIX + " (found: " + item.getCode() + ").");
            }
            if (item.getName() == null || item.getName().isBlank()) {
                throw new IllegalStateException(FILE_NAME + ": " + item.getCode() + " has no name.");
            }
            if (!codes.add(item.getCode())) {
                throw new IllegalStateException(FILE_NAME + ": duplicate code " + item.getCode() + ".");
            }
            if (item.getRoles() == null) {
                item.setRoles(List.of());
            }
            for (String roleName : item.getRoles()) {
                try {
                    AdminRoleEnums.valueOf(roleName.trim().toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalStateException(FILE_NAME + ": " + item.getCode()
                            + " has an unknown role " + roleName + ".");
                }
            }
        }
    }
}