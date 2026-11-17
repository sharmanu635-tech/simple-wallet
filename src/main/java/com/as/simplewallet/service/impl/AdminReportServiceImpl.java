package com.as.simplewallet.service.impl;

import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.payload.response.DailyReportResponseDTO;
import com.as.simplewallet.payload.response.DailyReportRowDTO;
import com.as.simplewallet.payload.response.PointsReportResponseDTO;
import com.as.simplewallet.payload.response.PointsReportRowDTO;
import com.as.simplewallet.repository.LedgerEntryRepository;
import com.as.simplewallet.repository.RewardPointHistoryRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.service.AdminReportService;
import com.as.simplewallet.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminReportServiceImpl implements AdminReportService {

    private static final int MAX_DAYS = 31;

    private final WalletTransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final RewardPointHistoryRepository historyRepository;

    private record Range(LocalDate from, LocalDate to) {
    }

    @Override
    @Transactional(readOnly = true)
    public DailyReportResponseDTO getDailyTransactions(LocalDate from, LocalDate to) throws WalletException {
        Range range = resolveRange(from, to);

        List<DailyReportRowDTO> rows = new ArrayList<>();
        for (LocalDate day = range.from(); !day.isAfter(range.to()); day = day.plusDays(1)) {
            LocalDateTime start = day.atStartOfDay();
            addRows(rows, day, transactionRepository.summarizeByType(
                    TransactionStatusEnums.SUCCESS, start, start.plusDays(1)));
        }
        return buildDailyResponse(range, rows);
    }

    // Fees of successful transactions only: a rejected withdrawal gives the fee back, so it
    // is not counted. The day is the day the fee was taken from the wallet.
    @Override
    @Transactional(readOnly = true)
    public DailyReportResponseDTO getFeeIncome(LocalDate from, LocalDate to) throws WalletException {
        Range range = resolveRange(from, to);

        List<DailyReportRowDTO> rows = new ArrayList<>();
        for (LocalDate day = range.from(); !day.isAfter(range.to()); day = day.plusDays(1)) {
            LocalDateTime start = day.atStartOfDay();
            addRows(rows, day, ledgerEntryRepository.summarizeByTransactionType(
                    EntryTypeEnums.DEBIT, EntryPurposeEnums.FEE, TransactionStatusEnums.SUCCESS,
                    start, start.plusDays(1)));
        }
        return buildDailyResponse(range, rows);
    }

    @Override
    @Transactional(readOnly = true)
    public PointsReportResponseDTO getPointsGiven(LocalDate from, LocalDate to) throws WalletException {
        Range range = resolveRange(from, to);

        List<PointsReportRowDTO> rows = new ArrayList<>();
        long totalPoints = 0;
        for (LocalDate day = range.from(); !day.isAfter(range.to()); day = day.plusDays(1)) {
            LocalDateTime start = day.atStartOfDay();
            List<Object[]> result = historyRepository.summarize(start, start.plusDays(1));

            // one row: [number of entries, total points], and the total is empty for a quiet day
            Object[] row = result.isEmpty() ? null : result.get(0);
            long entries = row == null || row[0] == null ? 0 : ((Number) row[0]).longValue();
            long points = row == null || row[1] == null ? 0 : ((Number) row[1]).longValue();

            if (entries > 0) {
                rows.add(PointsReportRowDTO.builder().date(day).entries(entries).pointsGiven(points).build());
                totalPoints += points;
            }
        }

        return PointsReportResponseDTO.builder()
                .from(range.from())
                .to(range.to())
                .rows(rows)
                .totalPoints(totalPoints)
                .build();
    }

    // ---------- helpers ----------

    // No dates means today. One date means that single day.
    private Range resolveRange(LocalDate from, LocalDate to) throws WalletException {
        LocalDate start = from;
        LocalDate end = to;

        if (start == null && end == null) {
            start = LocalDate.now();
            end = start;
        } else if (start == null) {
            start = end;
        } else if (end == null) {
            end = start;
        }

        if (start.isAfter(end)) {
            throw GenericExceptions.invalidDateRange();
        }
        if (ChronoUnit.DAYS.between(start, end) + 1 > MAX_DAYS) {
            throw GenericExceptions.dateRangeTooLong(MAX_DAYS);
        }
        return new Range(start, end);
    }

    // every row is [transaction type, count, total amount]
    private void addRows(List<DailyReportRowDTO> rows, LocalDate day, List<Object[]> result) {
        result.stream()
                .sorted(Comparator.comparing(row -> ((TransactionTypeEnums) row[0]).name()))
                .forEach(row -> rows.add(DailyReportRowDTO.builder()
                        .date(day)
                        .type((TransactionTypeEnums) row[0])
                        .count(((Number) row[1]).longValue())
                        .totalAmount(row[2] == null ? BigDecimal.ZERO.setScale(2) : (BigDecimal) row[2])
                        .build()));
    }

    private DailyReportResponseDTO buildDailyResponse(Range range, List<DailyReportRowDTO> rows) {
        long totalCount = rows.stream().mapToLong(DailyReportRowDTO::getCount).sum();
        BigDecimal totalAmount = rows.stream()
                .map(DailyReportRowDTO::getTotalAmount)
                .reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);

        return DailyReportResponseDTO.builder()
                .from(range.from())
                .to(range.to())
                .rows(rows)
                .totalCount(totalCount)
                .totalAmount(totalAmount)
                .build();
    }
}