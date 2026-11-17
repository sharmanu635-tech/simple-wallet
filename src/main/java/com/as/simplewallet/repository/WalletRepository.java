package com.as.simplewallet.repository;

import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface WalletRepository extends JpaRepository<WalletEntity, Integer> {

    Optional<WalletEntity> findByUser(UserEntity user);

    @Query("select w.walletId from WalletEntity w where w.user = :user")
    Optional<Integer> findWalletIdByUser(@Param("user") UserEntity user);

    // locks the wallet row until the transaction ends
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<WalletEntity> findWithLockByWalletId(Integer walletId);

    // all the money in the system, for the admin dashboard
    @Query("select sum(w.balance) from WalletEntity w")
    BigDecimal sumAllBalances();
}