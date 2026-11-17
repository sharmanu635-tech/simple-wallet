package com.as.simplewallet.repository;

import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface WalletTransactionRepository extends JpaRepository<WalletTransactionEntity, Integer> {

    Optional<WalletTransactionEntity> findByReferenceNo(String referenceNo);

    long countByCreatedAtGreaterThanEqualAndCreatedAtLessThan(LocalDateTime start, LocalDateTime end);

    // total sent from a wallet in a time window (null when there is nothing yet)
    @Query("select sum(t.amount) from WalletTransactionEntity t "
            + "where t.senderWallet = :wallet and t.type in :types and t.status in :statuses "
            + "and t.createdAt >= :start and t.createdAt < :end")
    BigDecimal sumSentBetween(@Param("wallet") WalletEntity wallet,
                              @Param("types") List<TransactionTypeEnums> types,
                              @Param("statuses") List<TransactionStatusEnums> statuses,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end);

    // one row per type: [type, count, total amount], for the daily report
    @Query("select t.type, count(t), sum(t.amount) from WalletTransactionEntity t "
            + "where t.status = :status and t.createdAt >= :start and t.createdAt < :end "
            + "group by t.type")
    List<Object[]> summarizeByType(@Param("status") TransactionStatusEnums status,
                                   @Param("start") LocalDateTime start,
                                   @Param("end") LocalDateTime end);
}