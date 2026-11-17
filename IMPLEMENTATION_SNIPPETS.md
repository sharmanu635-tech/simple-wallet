# Implementation Snippets — Verified Java Source Excerpts

> Every snippet in this file was copied from the actual source code of the `simple-wallet`
> project and checked against the file paths shown. Line numbers refer to the source files as
> inspected on 2026-11-17. No code has been invented, idealized, or modified. Ellipses are never
> used inside a code block: only contiguous ranges of real lines are shown.

---

## 1. Money Transfer Implementation

**Feature:** Atomic peer-to-peer transfer with ordered wallet locking, limit/fee/balance validation, transaction persistence and ledger posting.

**Actual implementation:**

`src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` — class `MoneyProcessor`, method `send(String, String, BigDecimal, String)`, lines 110–135:

```java
@Transactional(rollbackFor = Exception.class)
public TransactionResponseDTO send(String senderMobile, String receiverMobile, BigDecimal amount,
                                   String remarks) throws WalletException {
    if (senderMobile.equals(receiverMobile)) {
        throw GenericExceptions.cannotSendToSelf();
    }

    UserEntity sender = findUser(senderMobile);
    UserEntity receiver = findReceiver(receiverMobile);

    Integer senderWalletId = getOrCreateWalletId(sender);
    Integer receiverWalletId = getOrCreateWalletId(receiver);

    // Both wallets are locked, always the lower id first, so two payments in opposite
    // directions cannot block each other forever.
    WalletEntity senderWallet;
    WalletEntity receiverWallet;
    if (senderWalletId < receiverWalletId) {
        senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
        receiverWallet = lockWallet(receiverWalletId, receiverMobile);
    } else {
        receiverWallet = lockWallet(receiverWalletId, receiverMobile);
        senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
    }

    BigDecimal fee = checkSend(senderWallet, receiverWallet, receiver, amount);
```

Same file, lines 137–154 (transaction record + ledger postings):

```java
    WalletTransactionEntity transaction = transactionRepository.save(
            WalletTransactionEntity.builder()
                    .referenceNo(ReferenceUtil.generate())
                    .type(TransactionTypeEnums.TRANSFER)
                    .status(TransactionStatusEnums.SUCCESS)
                    .amount(amount)
                    .feeAmount(fee)
                    .senderWallet(senderWallet)
                    .receiverWallet(receiverWallet)
                    .remarks(remarks)
                    .build());

    ledgerPoster.debit(senderWallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);
    if (fee.signum() > 0) {
        // the fee has its own ledger entry
        ledgerPoster.debit(senderWallet, transaction, fee, EntryPurposeEnums.FEE);
    }
    ledgerPoster.credit(receiverWallet, transaction, amount, EntryPurposeEnums.PRINCIPAL);
```

Same file, method `checkSend(...)`, lines 244–264 (validation shared with the preview endpoint):

```java
// The rules of a payment. The preview and the real payment both use it, so they always
// give the same answer. Returns the fee.
private BigDecimal checkSend(WalletEntity senderWallet, WalletEntity receiverWallet,
                             UserEntity receiver, BigDecimal amount) throws WalletException {
    if (!senderWallet.isActive()) {
        throw GenericExceptions.walletNotActive();
    }
    if (!receiverWallet.isActive() || receiver.getStatus() != UserStatusEnums.ACTIVE) {
        throw GenericExceptions.walletNotActive();
    }

    TransactionLimitEntity limit = limitService.getLimit(TransactionTypeEnums.TRANSFER);
    limitService.checkAmountRange(limit, amount);
    limitService.checkOutgoing(senderWallet, limit, amount);

    BigDecimal fee = feeService.calculate(TransactionTypeEnums.TRANSFER, amount);
    if (senderWallet.getBalance().compareTo(amount.add(fee)) < 0) {
        throw GenericExceptions.insufficientBalance();
    }
    return fee;
}
```

**Important lines:**

- `@Transactional(rollbackFor = Exception.class)` — the whole method is one transaction; any exception rolls back balances, transaction row and ledger rows together.
- Self-transfer is rejected before any database work.
- Only wallet **IDs** are read first (`getOrCreateWalletId`); each wallet is then loaded through `lockWallet(...)`, so the balance is read after the lock is acquired.
- The `if (senderWalletId < receiverWalletId)` branch guarantees a single global lock order, preventing two opposite transfers from deadlocking.
- `checkSend(...)` enforces active wallets, an ACTIVE receiver, per-transaction min/max, daily/monthly outgoing limits, computes the configured fee, and rejects the transfer when `balance < amount + fee`.
- Ledger postings are principal debit, a separate fee debit (only when fee > 0), and principal credit — three audit lines for one transfer.

**Engineering significance:** all validation, locking and posting live in one transactional component, so no caller can bypass the rules. Because `preview(...)` calls the same `checkSend(...)`, the fee shown to the user is exactly the fee charged.

**Source:** `src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` (lines 110–135, 137–154, 244–264).

---

## 2. Ledger Implementation

**Feature:** The single component that changes wallet balances and writes a permanent ledger line with the resulting balance.

**Actual implementation:**

`src/main/java/com/as/simplewallet/service/impl/LedgerPoster.java` — class `LedgerPoster`, methods `debit` and `credit`, lines 22–36:

```java
// takes money out of the wallet and writes the ledger entry
public void debit(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount,
                  EntryPurposeEnums purpose) {
    wallet.setBalance(wallet.getBalance().subtract(amount));
    walletRepository.save(wallet);
    saveEntry(wallet, transaction, EntryTypeEnums.DEBIT, amount, purpose);
}

// adds money to the wallet and writes the ledger entry
public void credit(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount,
                   EntryPurposeEnums purpose) {
    wallet.setBalance(wallet.getBalance().add(amount));
    walletRepository.save(wallet);
    saveEntry(wallet, transaction, EntryTypeEnums.CREDIT, amount, purpose);
}
```

Same file, method `saveEntry(...)`, lines 38–48:

```java
private void saveEntry(WalletEntity wallet, WalletTransactionEntity transaction, EntryTypeEnums entryType,
                       BigDecimal amount, EntryPurposeEnums purpose) {
    ledgerEntryRepository.save(LedgerEntryEntity.builder()
            .transaction(transaction)
            .wallet(wallet)
            .entryType(entryType)
            .purpose(purpose)
            .amount(amount)
            .balanceAfter(wallet.getBalance())
            .build());
}
```

**Important lines:**

- `debit` subtracts; `credit` adds. Both save the wallet and then call `saveEntry` — a balance change can never be written without its ledger line.
- `EntryTypeEnums.DEBIT / CREDIT` records direction; `EntryPurposeEnums` records why (PRINCIPAL, FEE, REFUND).
- `balanceAfter(wallet.getBalance())` snapshots the running balance, enabling statement reconstruction and reconciliation.
- No `@Transactional` on this component — it deliberately joins the caller's transaction (`MoneyProcessor` / `WithdrawalProcessor`), so its writes commit or roll back with the money operation.

**Engineering significance:** this is a double-entry-style ledger. Statements, monthly in/out summaries and the admin fee-income report are queries over `ledger_entries`, not fragile computations over the current balance.

**Source:** `src/main/java/com/as/simplewallet/service/impl/LedgerPoster.java` (lines 22–48).

---

## 3. Concurrency and Locking

**Feature:** Pessimistic row locks, deterministic lock ordering and optimistic versioning protect balances from lost updates and deadlocks.

**Actual implementation:**

`src/main/java/com/as/simplewallet/repository/WalletRepository.java` — lines 18–23:

```java
@Query("select w.walletId from WalletEntity w where w.user = :user")
Optional<Integer> findWalletIdByUser(@Param("user") UserEntity user);

// locks the wallet row until the transaction ends
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<WalletEntity> findWithLockByWalletId(Integer walletId);
```

`src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` — lines 123–133 (ordered locking in `send`):

```java
// Both wallets are locked, always the lower id first, so two payments in opposite
// directions cannot block each other forever.
WalletEntity senderWallet;
WalletEntity receiverWallet;
if (senderWalletId < receiverWalletId) {
    senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
    receiverWallet = lockWallet(receiverWalletId, receiverMobile);
} else {
    receiverWallet = lockWallet(receiverWalletId, receiverMobile);
    senderWallet = lockWallet(senderWalletId, MaskUtil.mobile(senderMobile));
}
```

Same file, method `lockWallet(...)`, lines 324–328:

```java
// locks the wallet row until the transaction ends
private WalletEntity lockWallet(Integer walletId, String mobileForError) throws WalletException {
    return walletRepository.findWithLockByWalletId(walletId)
            .orElseThrow(() -> GenericExceptions.walletNotFound(mobileForError));
}
```

`src/main/java/com/as/simplewallet/entity/WalletEntity.java` — lines 40–57:

```java
@Column(nullable = false, precision = 19, scale = 2)
@Builder.Default
private BigDecimal balance = BigDecimal.ZERO;

@Builder.Default
private Integer rewardPoints = 0;

@Builder.Default
private boolean active = true;

@Column(precision = 19, scale = 2)
private BigDecimal lowBalanceThreshold;

@Builder.Default
private boolean lowBalanceAlertSent = false;

@Version
private Long version;
```

**Important lines:**

- `@Lock(LockModeType.PESSIMISTIC_WRITE)` emits `SELECT ... FOR UPDATE`; the row stays locked until the surrounding transaction ends.
- `findWalletIdByUser` reads only the ID, so the entity is loaded *after* locking and the balance cannot be stale.
- The ascending-ID branch imposes one global lock order; two transfers in opposite directions always request locks in the same sequence, so a circular wait (deadlock) cannot form.
- `@Version` on `WalletEntity` adds a second, optimistic safety net for any update path that does not take the pessimistic lock.

**Engineering significance:** this combination makes double-spending and lost balance updates impossible under concurrent requests. Contention that does occur is short-lived and deterministic; optimistic failures surface as HTTP 409 (`GEN014`) and are safe to retry.

**Source:** `src/main/java/com/as/simplewallet/repository/WalletRepository.java` (18–23), `src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` (123–133, 324–328), `src/main/java/com/as/simplewallet/entity/WalletEntity.java` (40–57).

---

## 4. JWT Security Implementation

**Feature:** Stateless JWT authentication, blacklist/status checks, authority construction, and method-level authorization.

**Actual implementation:**

`src/main/java/com/as/simplewallet/security/JwtAuthenticationFilter.java` — class `JwtAuthenticationFilter`, method `doFilterInternal(...)`, lines 46–79:

```java
String authHeader = request.getHeader(AUTH_HEADER);

if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
    String token = authHeader.substring(BEARER_PREFIX.length());

    if (jwtUtil.isTokenValid(token)) {
        if (blacklistedTokenRepository.existsByTokenHash(HashUtil.sha256(token))) {
            request.setAttribute(LOGGED_OUT_ATTRIBUTE, true);
        } else {
            String mobileNumber = jwtUtil.extractSubject(token);

            // A blocked user, or a user who must still change the temporary password
            // (for example after an admin reset), is not let in even with a valid token.
            userRepository.findByMobileNumber(mobileNumber)
                    .filter(user -> user.getStatus() == UserStatusEnums.ACTIVE)
                    .filter(user -> !user.isPasswordChangeRequired())
                    .ifPresent(user -> {
                        // ROLE_USER or ROLE_ADMIN, plus the admin role such as ROLE_FINANCE
                        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
                        if (user.getAdminRole() != null) {
                            authorities.add(new SimpleGrantedAuthority(
                                    "ROLE_" + user.getAdminRole().name()));
                            // the permission codes of the admin role, like PER_APPROVE_WITHDRAWAL
                            for (String code : permissionService.getPermissionCodes(user.getAdminRole())) {
                                authorities.add(new SimpleGrantedAuthority(code));
                            }
                        }

                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(mobileNumber, null, authorities);

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    });
        }
    }
}
```

`src/main/java/com/as/simplewallet/util/JwtUtil.java` — lines 53–68:

```java
public boolean isTokenValid(String token) {
    try {
        Claims claims = parseClaims(token);
        return claims.getExpiration().after(new Date());
    } catch (JwtException | IllegalArgumentException e) {
        return false;
    }
}

private Claims parseClaims(String token) {
    return Jwts.parser()
            .verifyWith(signingKey)
            .build()
            .parseSignedClaims(token)
            .getPayload();
}
```

`src/main/java/com/as/simplewallet/security/JwtAuthenticationEntryPoint.java` — lines 27–37:

```java
boolean loggedOut = Boolean.TRUE.equals(
        request.getAttribute(JwtAuthenticationFilter.LOGGED_OUT_ATTRIBUTE));

// AUT005 for a logged-out token, AUT004 for a missing, invalid or expired token
String code = loggedOut ? "AUT005" : "AUT004";
WalletResponse<Object> body = WalletResponse.errorResponse(code);

response.setStatus(HttpStatus.UNAUTHORIZED.value());
response.setContentType(MediaType.APPLICATION_JSON_VALUE);
response.setCharacterEncoding(StandardCharsets.UTF_8.name());
objectMapper.writeValue(response.getWriter(), body);
```

`src/main/java/com/as/simplewallet/controller/AdminWithdrawalController.java` — lines 56–65 (permission annotation):

```java
@Operation(summary = "Approve a withdrawal request")
@PostMapping("/{withdrawalId}/approve")
@PreAuthorize("hasAuthority('PER_APPROVE_WITHDRAWAL')")
public ResponseEntity<WalletResponse<AdminWithdrawalResponseDTO>> approve(
        Authentication authentication,
        @PathVariable Integer withdrawalId) throws WalletException {
    AdminWithdrawalResponseDTO withdrawal =
            adminWithdrawalService.approve(authentication.getName(), withdrawalId);
    return ResponseEntity.ok(WalletResponse.successResponse("WDR105", withdrawal));
}
```

`src/main/java/com/as/simplewallet/controller/WalletController.java` — line 39 (class-level role check):

```java
@PreAuthorize("hasRole('USER')")
public class WalletController {
```

**Important lines:**

- `isTokenValid(...)` verifies the HMAC signature and expiry; malformed/expired tokens return `false`.
- Blacklist lookup uses `HashUtil.sha256(token)`, so raw tokens are never stored.
- Two filters reject otherwise-valid tokens: `status == ACTIVE` and `!passwordChangeRequired`.
- Authorities are assembled as `ROLE_<role>`, optional `ROLE_<adminRole>` (e.g. `ROLE_FINANCE`), plus each `PER_*` permission code of the admin role; the caller's mobile number becomes the principal in `SecurityContextHolder`.
- The entry point distinguishes logged-out (`AUT005`) from missing/invalid/expired (`AUT004`) tokens and returns a JSON `WalletResponse` with HTTP 401.
- `@PreAuthorize("hasAuthority('PER_APPROVE_WITHDRAWAL')")` and class-level `@PreAuthorize("hasRole('USER')")` enforce authorization at the endpoint layer.

**Engineering significance:** authentication is stateless and centralized in one filter; authorization data is derived fresh from the database on every request, so a blocked user, a role change or a revoked permission takes effect immediately without waiting for token expiry.

**Source:** `src/main/java/com/as/simplewallet/security/JwtAuthenticationFilter.java` (46–79), `src/main/java/com/as/simplewallet/util/JwtUtil.java` (53–68), `src/main/java/com/as/simplewallet/security/JwtAuthenticationEntryPoint.java` (27–37), `src/main/java/com/as/simplewallet/controller/AdminWithdrawalController.java` (56–65), `src/main/java/com/as/simplewallet/controller/WalletController.java` (39).

---

## 5. Transaction Boundaries

**Feature:** Different propagation rules for money, security counters and notifications, so each kind of work commits at the right moment.

**Actual implementation:**

`src/main/java/com/as/simplewallet/service/impl/PinServiceImpl.java` — lines 90–97 (`REQUIRES_NEW`):

```java
// Runs in its own transaction, so wrong attempts stay saved even when the money
// transaction that called it is rolled back.
@Override
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void verifyPin(String mobileNumber, String pin) throws WalletException {
    UserEntity user = findUser(mobileNumber);
    checkPin(user, pin);
}
```

`src/main/java/com/as/simplewallet/service/impl/OtpServiceImpl.java` — lines 87–104 (`REQUIRES_NEW` with attempt/expiry checks):

```java
@Override
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void verify(UserEntity user, OtpPurposeEnums purpose, String otp) throws WalletException {
    OtpTokenEntity token = otpTokenRepository
            .findFirstByUserAndPurposeOrderByCreatedAtDesc(user, purpose)
            .orElseThrow(GenericExceptions::otpRequestNotFound);

    if (token.isUsed()) {
        throw GenericExceptions.otpAlreadyUsed();
    }

    if (token.getAttempts() >= otpProperties.getMaxAttempts()) {
        throw GenericExceptions.tooManyOtpAttempts();
    }

    if (LocalDateTime.now().isAfter(token.getExpiresAt())) {
        throw GenericExceptions.otpExpired();
    }
```

`src/main/java/com/as/simplewallet/service/impl/CouponServiceImpl.java` — lines 34–42 (`MANDATORY`):

```java
@Override
@Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
public CouponGrant prepare(UserEntity user, String code, TransactionTypeEnums type, BigDecimal amount)
        throws WalletException {
    boolean claim = type == null;

    // locked until the transaction ends, so the usage counts below cannot change
    CouponEntity coupon = couponRepository.findWithLockByCode(code)
            .orElseThrow(() -> GenericExceptions.couponNotFound(code));
```

`src/main/java/com/as/simplewallet/service/impl/PointsServiceImpl.java` — lines 27–36 (`MANDATORY`):

```java
@Override
@Transactional(propagation = Propagation.MANDATORY)
public void earnForTransfer(WalletEntity wallet, WalletTransactionEntity transaction, BigDecimal amount) {
    List<RewardRuleEntity> rules = ruleRepository.findMatching(amount);
    if (rules.isEmpty()) {
        return;
    }
    addPoints(wallet, transaction, rules.get(0).getPoints(),
            "Points for sending Rs. " + amount.toPlainString());
}
```

`src/main/java/com/as/simplewallet/service/impl/LowBalanceServiceImpl.java` — lines 44–57 (`afterCommit`):

```java
// The email goes out only after the database transaction is saved. When the payment
// fails and is rolled back, no email is sent.
private void sendAfterCommit(String email, String name, BigDecimal balance, BigDecimal threshold) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                emailService.sendLowBalanceAlert(email, name, balance, threshold);
            }
        });
    } else {
        emailService.sendLowBalanceAlert(email, name, balance, threshold);
    }
}
```

`src/main/java/com/as/simplewallet/service/impl/EmailServiceImpl.java` — lines 40–43 and 63–67 (`@Async` + swallowed failures):

```java
@Async
@Override
public void sendOtpEmail(String toEmail, String recipientName, String otp,
                         OtpPurposeEnums purpose, int expiryMinutes) {
```

```java
    send(toEmail, subject, templateEngine.process(OTP_TEMPLATE, context));
    log.info("Email '{}' sent to {}", subject, toEmail);
} catch (Exception e) {
    log.error("Failed to send email '{}' to {}", subject, toEmail, e);
}
```

`src/main/java/com/as/simplewallet/service/impl/AuthServiceImpl.java` — lines 99–103 (plain `@Transactional` so lockout counters persist):

```java
// Note: no rollbackFor on purpose. When a checked WalletException is thrown, the wrong
// password attempt that was counted before it is still saved.
@Override
@Transactional
public LoginResponseDTO login(LoginRequestDTO requestDTO) throws WalletException {
```

**Important lines:**

- `Propagation.REQUIRES_NEW` on PIN/OTP verification starts an independent transaction: a wrong attempt is committed even if the money transaction that called it rolls back.
- `Propagation.MANDATORY` on coupon/points services refuses to run without an existing transaction, guaranteeing they execute inside the money processor's transaction and against a locked wallet.
- `afterCommit()` delays the low-balance email until the database commit succeeds; a rolled-back payment sends no alert.
- `@Async` moves email off the request thread, and every send catches/logs exceptions so SMTP failures never fail the business operation.
- Plain `@Transactional` on `login` (no `rollbackFor`) preserves the decremented login-attempt counter before the `WalletException` is thrown.

**Engineering significance:** security state (failed attempts) must survive failure, money state must not, and notifications must only reflect committed facts. Using distinct propagation rules expresses those three guarantees directly in code instead of relying on fragile catch/retry logic.

**Source:** `src/main/java/com/as/simplewallet/service/impl/PinServiceImpl.java` (90–97), `OtpServiceImpl.java` (87–104), `CouponServiceImpl.java` (34–42), `PointsServiceImpl.java` (27–36), `LowBalanceServiceImpl.java` (44–57), `EmailServiceImpl.java` (40–43, 63–67), `AuthServiceImpl.java` (99–103) — all under `src/main/java/com/as/simplewallet/service/impl/`.
