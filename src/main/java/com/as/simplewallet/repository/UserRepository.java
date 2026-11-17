package com.as.simplewallet.repository;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.UserRoleEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<UserEntity, Integer>, JpaSpecificationExecutor<UserEntity> {

    Optional<UserEntity> findByMobileNumber(String mobileNumber);

    Optional<UserEntity> findByEmailIgnoreCase(String email);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByRole(UserRoleEnums role);

    List<UserEntity> findByRoleOrderByUserIdAsc(UserRoleEnums role);

    long countByRole(UserRoleEnums role);

    // finds a user by the mobile number or by the email
    default Optional<UserEntity> findByIdentifier(String identifier) {
        String value = identifier.trim();
        if (value.contains("@")) {
            return findByEmailIgnoreCase(value);
        }
        return findByMobileNumber(value);
    }
}