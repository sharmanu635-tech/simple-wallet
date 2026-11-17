package com.as.simplewallet.repository;

import com.as.simplewallet.entity.BlacklistedTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface
BlacklistedTokenRepository extends JpaRepository<BlacklistedTokenEntity, Integer> {

    boolean existsByTokenHash(String tokenHash);

    @Modifying
    @Query("delete from BlacklistedTokenEntity b where b.expiresAt < :now")
    int deleteExpired(@Param("now") LocalDateTime now);
}