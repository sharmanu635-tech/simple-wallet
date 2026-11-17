package com.as.simplewallet.repository;

import com.as.simplewallet.entity.RolePermissionEntity;
import com.as.simplewallet.enums.AdminRoleEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Integer> {

    // the permission codes of one role
    @Query("select rp.permission.code from RolePermissionEntity rp where rp.adminRole = :role")
    List<String> findCodesByAdminRole(@Param("role") AdminRoleEnums role);

    @Modifying
    @Query("delete from RolePermissionEntity rp where rp.adminRole = :role")
    void deleteByAdminRole(@Param("role") AdminRoleEnums role);
}