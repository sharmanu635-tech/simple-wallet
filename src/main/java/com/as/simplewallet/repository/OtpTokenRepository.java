package com.as.simplewallet.repository;

import com.as.simplewallet.entity.OtpTokenEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.enums.OtpPurposeEnums;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpTokenEntity, Integer> {

    // the newest OTP of this user for this purpose
    Optional<OtpTokenEntity> findFirstByUserAndPurposeOrderByCreatedAtDesc(
            UserEntity user, OtpPurposeEnums purpose);

    // how many OTPs were sent after a time
    long countByUserAndPurposeAndCreatedAtAfter(
            UserEntity user, OtpPurposeEnums purpose, LocalDateTime after);

    // the oldest OTP inside the last hour, used to tell the user how long to wait
    Optional<OtpTokenEntity> findFirstByUserAndPurposeAndCreatedAtAfterOrderByCreatedAtAsc(
            UserEntity user, OtpPurposeEnums purpose, LocalDateTime after);
}