package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.TransactionLimitEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.repository.TransactionLimitRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.service.LimitService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LimitServiceImpl implements LimitService {

    // only money going out counts for the daily and monthly limits
    private static final List<TransactionTypeEnums> OUTGOING_TYPES =
            List.of(TransactionTypeEnums.TRANSFER, TransactionTypeEnums.WITHDRAWAL);

    // a pending withdrawal has already taken the money, so it counts too
    private static final List<TransactionStatusEnums> COUNTED_STATUSES =
            List.of(TransactionStatusEnums.SUCCESS, TransactionStatusEnums.PENDING);

    private final TransactionLimitRepository limitRepository;
    private final WalletTransactionRepository transactionRepository;

    @Override
    public TransactionLimitEntity getLimit(TransactionTypeEnums type) throws WalletException {
        return limitRepository.findByType(type)
                .orElseThrow(() -> GenericExceptions.limitNotFound(type));
    }

    @Override
    public void checkAmountRange(TransactionLimitEntity limit, BigDecimal amount) throws WalletException {
        if (amount.compareTo(limit.getMinAmount()) < 0) {
            throw GenericExceptions.amountBelowMinimum(limit.getMinAmount());
        }
        if (amount.compareTo(limit.getMaxAmount()) > 0) {
            throw GenericExceptions.amountAboveMaximum(limit.getMaxAmount());
        }
    }

    // The caller has locked the wallet, so two payments cannot both pass the same limit.
    @Override
    public void checkOutgoing(WalletEntity wallet, TransactionLimitEntity limit, BigDecimal amount)
            throws WalletException {
        BigDecimal today = sentToday(wallet);
        if (today.add(amount).compareTo(limit.getDailyLimit()) > 0) {
            throw GenericExceptions.dailyLimitExceeded(limit.getDailyLimit(),
                    remaining(limit.getDailyLimit(), today));
        }

        BigDecimal month = sentThisMonth(wallet);
        if (month.add(amount).compareTo(limit.getMonthlyLimit()) > 0) {
            throw GenericExceptions.monthlyLimitExceeded(limit.getMonthlyLimit(),
                    remaining(limit.getMonthlyLimit(), month));
        }
    }

    @Override
    public BigDecimal sentToday(WalletEntity wallet) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        return sent(wallet, start, start.plusDays(1));
    }

    @Override
    public BigDecimal sentThisMonth(WalletEntity wallet) {
        LocalDateTime start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        return sent(wallet, start, start.plusMonths(1));
    }

    // ---------- helpers ----------

    private BigDecimal sent(WalletEntity wallet, LocalDateTime start, LocalDateTime end) {
        BigDecimal total = transactionRepository.sumSentBetween(
                wallet, OUTGOING_TYPES, COUNTED_STATUSES, start, end);
        return total == null ? BigDecimal.ZERO : total;
    }

    private BigDecimal remaining(BigDecimal limit, BigDecimal used) {
        return limit.subtract(used).max(BigDecimal.ZERO);
    }
}