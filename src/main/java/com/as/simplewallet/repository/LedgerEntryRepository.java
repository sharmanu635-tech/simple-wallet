package com.as.simplewallet.repository;

import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
import com.as.simplewallet.enums.TransactionStatusEnums;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntryEntity, Integer>, JpaSpecificationExecutor<LedgerEntryEntity> {

    // the latest 5 entries of a wallet
    List<LedgerEntryEntity> findTop5ByWalletOrderByCreatedAtDescLedgerIdDesc(WalletEntity wallet);

    // total of the ledger entries of one kind in a time window (null when there is nothing)
    @Query("select sum(e.amount) from LedgerEntryEntity e "
            + "where e.wallet = :wallet and e.entryType = :entryType and e.purpose = :purpose "
            + "and e.transaction.status = :status "
            + "and e.createdAt >= :start and e.createdAt < :end")
    BigDecimal sumBetween(@Param("wallet") WalletEntity wallet,
                          @Param("entryType") EntryTypeEnums entryType,
                          @Param("purpose") EntryPurposeEnums purpose,
                          @Param("status") TransactionStatusEnums status,
                          @Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    // one row per transaction type: [type, count, total amount], for the fee income report
    @Query("select e.transaction.type, count(e), sum(e.amount) from LedgerEntryEntity e "
            + "where e.entryType = :entryType and e.purpose = :purpose "
            + "and e.transaction.status = :status "
            + "and e.createdAt >= :start and e.createdAt < :end "
            + "group by e.transaction.type")
    List<Object[]> summarizeByTransactionType(@Param("entryType") EntryTypeEnums entryType,
                                              @Param("purpose") EntryPurposeEnums purpose,
                                              @Param("status") TransactionStatusEnums status,
                                              @Param("start") LocalDateTime start,
                                              @Param("end") LocalDateTime end);
}