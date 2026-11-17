package com.as.simplewallet.service.impl;

import com.as.simplewallet.entity.LedgerEntryEntity;
import com.as.simplewallet.entity.UserEntity;
import com.as.simplewallet.entity.WalletEntity;
import com.as.simplewallet.entity.WalletTransactionEntity;
import com.as.simplewallet.enums.EntryPurposeEnums;
import com.as.simplewallet.enums.EntryTypeEnums;
import com.as.simplewallet.enums.TransactionStatusEnums;
import com.as.simplewallet.enums.TransactionTypeEnums;
import com.as.simplewallet.exception.WalletException;
import com.as.simplewallet.mapper.StatementMapper;
import com.as.simplewallet.mapper.WalletMapper;
import com.as.simplewallet.payload.response.MonthlySummaryResponseDTO;
import com.as.simplewallet.payload.response.PageResponseDTO;
import com.as.simplewallet.payload.response.StatementEntryResponseDTO;
import com.as.simplewallet.payload.response.TransactionResponseDTO;
import com.as.simplewallet.repository.LedgerEntryRepository;
import com.as.simplewallet.repository.UserRepository;
import com.as.simplewallet.repository.WalletRepository;
import com.as.simplewallet.repository.WalletTransactionRepository;
import com.as.simplewallet.service.StatementService;
import com.as.simplewallet.util.GenericExceptions;
import com.as.simplewallet.util.MaskUtil;
import com.as.simplewallet.util.PageUtil;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatementServiceImpl implements StatementService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "createdAt",
            "amount", "amount",
            "balanceAfter", "balanceAfter",
            "entryType", "entryType"
    );

    private static final int MAX_SEARCH_LENGTH = 100;
    private static final char LIKE_ESCAPE = '\\';

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final StatementMapper statementMapper;
    private final WalletMapper walletMapper;

    // These methods are not read-only, because an older user without a wallet gets one on
    // the first call.
    @Override
    @Transactional
    public PageResponseDTO<StatementEntryResponseDTO> getStatement(
            String mobileNumber, int page, int size, String sortBy, String sortDir,
            TransactionTypeEnums type, TransactionStatusEnums status, String search,
            LocalDate from, LocalDate to) throws WalletException {

        // the second sort field keeps the page order stable when two rows share a time
        Pageable pageable = PageUtil.pageable(page, size, sortBy, sortDir, SORTABLE_FIELDS, "ledgerId");

        if (from != null && to != null && from.isAfter(to)) {
            throw GenericExceptions.invalidDateRange();
        }

        String searchText = cleanSearch(search);

        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = getOrCreateWallet(user);

        // always only the entries of this wallet, then one condition for each filter
        Specification<LedgerEntryEntity> spec =
                (root, query, cb) -> cb.equal(root.get("wallet").get("walletId"), wallet.getWalletId());
        if (type != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("transaction").get("type"), type));
        }
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("transaction").get("status"), status));
        }
        if (from != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdAt"), from.atStartOfDay()));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThan(root.get("createdAt"), to.plusDays(1).atStartOfDay()));
        }
        if (searchText != null) {
            spec = spec.and(searchSpec(wallet.getWalletId(), searchText));
        }

        Page<LedgerEntryEntity> entryPage = ledgerEntryRepository.findAll(spec, pageable);

        return PageUtil.toResponse(entryPage, statementMapper.toStatementEntries(entryPage.getContent()),
                sortBy);
    }

    @Override
    @Transactional
    public TransactionResponseDTO getTransaction(String mobileNumber, String referenceNo)
            throws WalletException {
        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = getOrCreateWallet(user);

        WalletTransactionEntity transaction = transactionRepository.findByReferenceNo(referenceNo.trim())
                .orElseThrow(() -> GenericExceptions.transactionNotFound(referenceNo));

        // a transaction of another user looks the same as one that does not exist
        boolean isSender = transaction.getSenderWallet() != null
                && transaction.getSenderWallet().getWalletId().equals(wallet.getWalletId());
        boolean isReceiver = transaction.getReceiverWallet() != null
                && transaction.getReceiverWallet().getWalletId().equals(wallet.getWalletId());
        if (!isSender && !isReceiver) {
            throw GenericExceptions.transactionNotFound(referenceNo);
        }

        return walletMapper.toTransaction(transaction);
    }

    // Money in, money out and fees of one month, taken from the ledger. Only successful
    // transactions count: a pending withdrawal counts after it is approved, and a rejected
    // one never counts.
    @Override
    @Transactional
    public MonthlySummaryResponseDTO getMonthlySummary(String mobileNumber, String month)
            throws WalletException {
        YearMonth yearMonth = parseMonth(month);

        UserEntity user = findUser(mobileNumber);
        WalletEntity wallet = getOrCreateWallet(user);

        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);

        return MonthlySummaryResponseDTO.builder()
                .month(yearMonth.toString())
                .totalIn(ledgerTotal(wallet, EntryTypeEnums.CREDIT, EntryPurposeEnums.PRINCIPAL, start, end))
                .totalOut(ledgerTotal(wallet, EntryTypeEnums.DEBIT, EntryPurposeEnums.PRINCIPAL, start, end))
                .totalFees(ledgerTotal(wallet, EntryTypeEnums.DEBIT, EntryPurposeEnums.FEE, start, end))
                .build();
    }

    // ---------- helpers ----------

    private UserEntity findUser(String mobileNumber) throws WalletException {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> GenericExceptions.userNotFound(MaskUtil.mobile(mobileNumber)));
    }

    private WalletEntity getOrCreateWallet(UserEntity user) {
        return walletRepository.findByUser(user)
                .orElseGet(() -> walletRepository.save(WalletEntity.builder().user(user).build()));
    }

    private BigDecimal ledgerTotal(WalletEntity wallet, EntryTypeEnums entryType, EntryPurposeEnums purpose,
                                   LocalDateTime start, LocalDateTime end) {
        BigDecimal total = ledgerEntryRepository.sumBetween(
                wallet, entryType, purpose, TransactionStatusEnums.SUCCESS, start, end);
        return total == null ? BigDecimal.ZERO.setScale(2) : total.setScale(2);
    }

    private YearMonth parseMonth(String month) throws WalletException {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException e) {
            throw GenericExceptions.invalidMonth(month);
        }
    }

    // no search parameter means no search, but a search parameter that is blank is an error
    private String cleanSearch(String search) throws WalletException {
        if (search == null) {
            return null;
        }
        String text = search.trim();
        if (text.isEmpty()) {
            throw GenericExceptions.searchTextEmpty();
        }
        return text.length() > MAX_SEARCH_LENGTH ? text.substring(0, MAX_SEARCH_LENGTH) : text;
    }

    // Finds the entries whose remarks, or whose OTHER person (name or mobile number),
    // contain the text. The user's own name is not searched, otherwise every entry would match.
    private Specification<LedgerEntryEntity> searchSpec(Integer walletId, String text) {
        String pattern = "%" + escapeLike(text.toLowerCase()) + "%";

        return (root, query, cb) -> {
            Join<LedgerEntryEntity, WalletTransactionEntity> tx = root.join("transaction", JoinType.INNER);
            Join<WalletTransactionEntity, WalletEntity> senderWallet = tx.join("senderWallet", JoinType.LEFT);
            Join<WalletTransactionEntity, WalletEntity> receiverWallet = tx.join("receiverWallet", JoinType.LEFT);
            Join<WalletEntity, UserEntity> sender = senderWallet.join("user", JoinType.LEFT);
            Join<WalletEntity, UserEntity> receiver = receiverWallet.join("user", JoinType.LEFT);

            Predicate remarksMatch = cb.like(cb.lower(tx.<String>get("remarks")), pattern, LIKE_ESCAPE);

            Predicate senderMatch = cb.and(
                    cb.notEqual(senderWallet.<Integer>get("walletId"), walletId),
                    userMatches(cb, sender, pattern));

            Predicate receiverMatch = cb.and(
                    cb.notEqual(receiverWallet.<Integer>get("walletId"), walletId),
                    userMatches(cb, receiver, pattern));

            return cb.or(remarksMatch, senderMatch, receiverMatch);
        };
    }

    private Predicate userMatches(CriteriaBuilder cb, Join<WalletEntity, UserEntity> user, String pattern) {
        Expression<String> fullName = cb.lower(
                cb.concat(cb.concat(user.<String>get("firstName"), " "), user.<String>get("lastName")));

        return cb.or(
                cb.like(fullName, pattern, LIKE_ESCAPE),
                cb.like(user.<String>get("mobileNumber"), pattern, LIKE_ESCAPE));
    }

    // the user's text must not work as a LIKE pattern
    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}