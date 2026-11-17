package com.as.simplewallet.repository;

import com.as.simplewallet.entity.RefreshTokenEntity;
import com.as.simplewallet.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Integer> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    // logs the user out of every device
    @Modifying
    @Query("update RefreshTokenEntity r set r.revoked = true where r.user = :user and r.revoked = false")
    void revokeAllByUser(@Param("user") UserEntity user);
}