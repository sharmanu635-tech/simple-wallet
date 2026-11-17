package com.as.simplewallet.repository;

import com.as.simplewallet.entity.RewardPointHistoryEntity;
import com.as.simplewallet.entity.WalletEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RewardPointHistoryRepository extends JpaRepository<RewardPointHistoryEntity, Integer> {

    Page<RewardPointHistoryEntity> findByWallet(WalletEntity wallet, Pageable pageable);

    // one row: [number of entries, total points (null when there are none)]
    @Query("select count(h), sum(h.points) from RewardPointHistoryEntity h "
            + "where h.createdAt >= :start and h.createdAt < :end")
    List<Object[]> summarize(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}