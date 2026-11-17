package com.as.simplewallet.repository;

import com.as.simplewallet.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<PermissionEntity, Integer> {

    Optional<PermissionEntity> findByCode(String code);

    List<PermissionEntity> findAllByOrderByCodeAsc();
}