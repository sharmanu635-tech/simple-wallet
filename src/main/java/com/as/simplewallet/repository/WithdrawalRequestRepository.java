package com.as.simplewallet.repository;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WithdrawalRequestEntity;
import com.as.simplewallet.enums.WithdrawalStatusEnums;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface WithdrawalRequestRepository extends JpaRepository<WithdrawalRequestEntity, Integer> {

    Page<WithdrawalRequestEntity> findByUser(UserEntity user, Pageable pageable);

    Page<WithdrawalRequestEntity> findByUserAndStatus(UserEntity user, WithdrawalStatusEnums status,
                                                      Pageable pageable);

    Page<WithdrawalRequestEntity> findByStatus(WithdrawalStatusEnums status, Pageable pageable);

    Optional<WithdrawalRequestEntity> findByWithdrawalIdAndUser(Integer withdrawalId, UserEntity user);

    long countByStatus(WithdrawalStatusEnums status);

    // locks the request row, so two admins cannot approve or reject the same request
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<WithdrawalRequestEntity> findWithLockByWithdrawalId(Integer withdrawalId);
}