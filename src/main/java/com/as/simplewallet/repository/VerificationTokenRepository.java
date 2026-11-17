package com.as.simplewallet.repository;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.VerificationTokenEntity;
import com.as.simplewallet.enums.TokenPurposeEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationTokenEntity, Integer> {

    Optional<VerificationTokenEntity> findByTokenHash(String tokenHash);

    // when a new token is made, the older unused token stop working
    @Modifying
    @Query("update VerificationTokenEntity t set t.used = true "
            + "where t.user = :user and t.purpose = :purpose and t.used = false")
    void invalidateOld(@Param("user") UserEntity user, @Param("purpose") TokenPurposeEnums purpose);
}