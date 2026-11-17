# Simple Wallet — Project Documentation (Enhanced)

> A secure, production-style **digital wallet backend API** built with Java and Spring Boot.
> This document is a complete guide to what the project does, how it is built, how to run it,
> and why key design decisions were made. It is written to be readable by any programmer,
> even if you have never worked with Java before.
>
> **Enhanced edition:** includes verified, real Java code excerpts from the repository,
> an Implementation Verification section, and corrected counts/role definitions.

| | |
|---|---|
| **Project** | simple-wallet |
| **Version** | 0.0.1-SNAPSHOT |
| **Base package** | `com.as.simplewallet` |
| **API base URL** | `http://localhost:8080` |
| **Documentation** | Swagger UI at `/swagger-ui.html` (opt-in via env flag) |
| **Audience** | Developers, reviewers, mentors |
| **Status** | Under active development — does not currently compile; see §16 |

---

## Table of Contents

1. [What this project is](#1-what-this-project-is)
2. [Technology stack](#2-technology-stack)
3. [Architecture and request flow](#3-architecture-and-request-flow)
4. [Getting started](#4-getting-started)
5. [Configuration reference](#5-configuration-reference)
6. [Data model](#6-data-model)
7. [API reference](#7-api-reference)
8. [Core features and business logic](#8-core-features-and-business-logic)
9. [Security model](#9-security-model)
10. [Startup data seeding](#10-startup-data-seeding)
11. [Error handling and internationalization](#11-error-handling-and-internationalization)
12. [Engineering highlights](#12-engineering-highlights)
13. [Implementation Details: Selected Java Code Examples](#13-implementation-details-selected-java-code-examples)
14. [Implementation Verification](#14-implementation-verification)
15. [Project structure](#15-project-structure)
16. [Known issues and current state](#16-known-issues-and-current-state)
17. [Suggested improvements](#17-suggested-improvements)

---

## 1. What this project is

**Simple Wallet is the server-side engine for a mobile-money / payment wallet application** — conceptually similar to PayPal, Cash App, or Nepal's eSewa/Khalti. It is a **REST API only**: there is no website or mobile app in this repository. A front-end client would talk to this server over HTTP to do everything a wallet app needs.

### The problem it solves

People need to hold a digital balance, send money to each other, withdraw to a bank account, and use promotional offers — all without anyone being able to tamper with balances or double-spend. This project implements that backend with strong emphasis on:

- **Correct money handling** (exact decimal arithmetic, atomic transactions, double-entry-style ledger)
- **Security** (stateless JWT auth, hashed secrets, role/permission checks, lockouts, device alerts)
- **Auditability** (transaction records, ledger entries, point histories, reviewer tracking)
- **Configurability** (fees, limits, reward rules, coupons, password policy all managed through admin APIs)

### Feature map at a glance

| Area | Capabilities |
|---|---|
| **Users** | Register, login, temporary-password first login, refresh/logout, forgot-password and change-password via OTP, profile, transaction PIN |
| **Money** | Load money (with optional coupon), send money with PIN and fee, preview before confirming, withdraw to bank with admin approval, statements, monthly summaries, low-balance alerts |
| **Rewards** | Coupons (cashback or points), standalone coupon claims, points earned on transfers, configurable reward ranges |
| **Admins** | Four admin roles (`SUPER_ADMIN`, `FINANCE`, `CUSTOMER_SUPPORT`, `HR`) and 31 permissions defined in `permission.json`; user/block management, withdrawal approval, fee & limit configuration, coupon & reward management, reports, dashboards, admin-account management. `SUPER_ADMIN` implicitly holds all permissions. |

### Scale of the codebase (verified against source)

| Artifact | Count |
|---|---|
| Controllers | 19 |
| Service interfaces / records | 30 |
| Service implementations + processors | 32 |
| JPA entities | 19 |
| Enums | 13 |
| Repositories | 19 |
| MapStruct mappers | 9 |
| Startup seed runners | 6 |
| Exposed API endpoints | 72 |
| Error / success message codes | 94 error, 72 success (each in English and Nepali) |
| Permissions in `permission.json` | 31 |

---

## 2. Technology stack

| Technology | Version | Why it is used |
|---|---|---|
| **Java** | 21 | The programming language. Modern LTS release. |
| **Spring Boot** | 3.3.4 | Application framework — removes boilerplate, provides dependency injection, auto-configuration, embedded server. |
| **Spring Web (MVC)** | — | Builds the REST controllers and JSON handling. |
| **Spring Data JPA / Hibernate** | — | Object-relational mapping — Java objects map to database tables; repositories generate queries. |
| **PostgreSQL** | — | The relational database that stores all data. |
| **Spring Security** | — | Authentication and authorization filter chain. |
| **JJWT** | 0.12.6 | Creating and verifying JSON Web Tokens (HS256). |
| **Bean Validation** | — | `@Valid` + annotations on request DTOs for input validation. |
| **MapStruct** | 1.5.5.Final | Generates code that converts entities ↔ DTOs at build time. |
| **Lombok** | — | Generates getters/setters/constructors from annotations, reducing boilerplate. |
| **Thymeleaf** | — | Server-side HTML templates for emails. |
| **Spring Mail** | — | Sends email via SMTP (Gmail in the default config). |
| **springdoc OpenAPI** | 2.6.0 | Auto-generated interactive API docs (Swagger UI). |
| **Gradle** | — | Build tool and dependency manager (wrapper included: `gradlew` / `gradlew.bat`). |

**Concept translations for non-Java programmers:**

| Java/Spring term | Equivalent idea in other stacks |
|---|---|
| `@RestController` + `@GetMapping` etc. | Express routes / Django views / Flask endpoints |
| `@Service` | A class holding business logic, injected by the framework |
| `@Repository` / `JpaRepository` | The data-access / model layer; Spring writes basic CRUD for you |
| `@Entity` | A class representing one database table (one object = one row) |
| **DTO** | A plain data object that defines the shape of request/response JSON |
| **Mapper** | A converter between internal entities and external DTOs |
| **Bean** | An object created and managed by Spring's container; you ask for it where needed |
| `@Transactional` | "Run this whole method as one database transaction — all or nothing" |
| **Annotation** | Metadata written as `@Name`, declaring behavior instead of configuring it elsewhere |

---

## 3. Architecture and request flow

### 3.1 Layered architecture

*Rendered diagram: client → security filter → controller → service → transactional processor → domain helpers → repositories → PostgreSQL; emails are dispatched asynchronously.*

```diagram-arch
```

| Layer | Responsibility | Rule |
|---|---|---|
| **Controller** | Map HTTP URLs to methods, validate request bodies, wrap responses | Contains **no business logic** |
| **Service** | Normalize inputs (money, remarks), verify PIN, orchestrate | Thin in this project — real logic lives in processors |
| **Processor** | Own the database transaction for money movement | All public methods are `@Transactional(rollbackFor = Exception.class)` |
| **Domain helpers** | Reusable rules (fees, limits, coupons, points, ledger, alerts) | Called **inside** an existing transaction |
| **Repository** | Read/write the database, apply row locks | All custom queries are JPQL (no raw/native SQL) |

### 3.2 A typical request lifecycle (sending money)

*Rendered diagram: the numbered flow of a POST /wallet/send request through JWT validation, PIN verification, wallet locking, validation, ledger posting and response.*

```diagram-seq
```

### 3.3 Global conventions

- Every response is wrapped in an envelope: `{ "success": bool, "message": "...", "data": ... }`.
- Every endpoint has a unique success code (e.g. `TXN102`) used to look up a localized message.
- Authentication is **stateless** — no HTTP session is stored on the server.
- All dates/times use the **Asia/Kathmandu** timezone, set as the JVM default at startup.
- Money values use `BigDecimal` with exactly 2 decimal places everywhere.

---

## 4. Getting started

### 4.1 Prerequisites

- **Java JDK 21**
- **PostgreSQL** (running locally by default, database `simple_wallet_db`)
- An SMTP account for email delivery (Gmail works with the default host/port)
- No need to install Gradle — the included **wrapper** (`./gradlew` on Unix, `gradlew.bat` on Windows) downloads it.

### 4.2 Environment variables

Configuration is read from environment variables, and a local `.env` file is imported automatically (`optional:file:.env[.properties]`). Create a `.env` file in the project root with these **names** (never commit real values):

| Variable | Required? | Purpose |
|---|---|---|
| `DB_URL` | optional (has default) | JDBC URL; default `jdbc:postgresql://localhost:5432/simple_wallet_db` |
| `DB_USERNAME` | optional (has default) | DB user; default `postgres` |
| `DB_PASSWORD` | required | DB password |
| `MAIL_USERNAME` | required | SMTP account / "from" address |
| `MAIL_PASSWORD` | required | SMTP password / app password |
| `JWT_SECRET` | required | Secret used to sign access tokens (long random string) |
| `INITIAL_ADMIN_PASSWORD` | required | Password of the auto-created super admin (must satisfy policy) |
| `INITIAL_ADMIN_MOBILE` | optional | 10-digit mobile; default `9800000000` |
| `INITIAL_ADMIN_EMAIL` | optional | default `admin@simplewallet.local` |
| `API_DOCS_ENABLED` | optional | `true` to enable Swagger UI; default `false` |
| `OTP_LOG_IN_CONSOLE` | optional | `true` to print OTPs to console for local development |

> **Security note:** `.env` is listed in `.gitignore`. The variables marked "required" have no defaults and must be present or startup will fail.

### 4.3 Run the application

```bash
# 1. Create the database in PostgreSQL (once):
#    CREATE DATABASE simple_wallet_db;

# 2. Start the app (Windows):
gradlew.bat bootRun

#    ...or on macOS/Linux:
./gradlew bootRun
```

On startup, Hibernate creates/updates tables (`ddl-auto: update`) and the six setup runners seed default data (see §10). The API listens on **port 8080**.

### 4.4 Verify it works

```bash
# Register (public endpoint) — a temporary password + first-login token is emailed:
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"mobileNumber":"98XXXXXXXX","email":"you@example.com","firstName":"Asha","lastName":"Shah"}'

# Log in:
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"you@example.com","password":"<temporary password>"}'

# Use the returned access token on protected routes:
curl http://localhost:8080/wallet -H "Authorization: Bearer <access token>"
```

For interactive exploration, set `API_DOCS_ENABLED=true` and open `http://localhost:8080/swagger-ui.html`. In Swagger, click **Authorize** and paste the token. To see Nepali messages, send `Accept-Language: ne`.

### 4.5 Build and test

```bash
gradlew.bat build      # compile + run tests + package
gradlew.bat test       # tests only
```

> Note: compilation currently fails — see §16 before attempting a build.

---

## 5. Configuration reference

### 5.1 `application.yml` sections

| Section | Key settings |
|---|---|
| `spring.datasource` | DB URL/credentials from env; PostgreSQL driver |
| `spring.jpa` | `ddl-auto: update`, `open-in-view: false`, SQL logging off, Hibernate timezone `Asia/Kathmandu` |
| `spring.jackson` | JSON timezone `Asia/Kathmandu` |
| `spring.mail` | Gmail SMTP on port 587 with STARTTLS and 5 s timeouts |
| `server.port` | `8080` |
| `springdoc` | Swagger API docs disabled unless `API_DOCS_ENABLED=true` |
| `jwt` | Access token TTL 900 000 ms (15 min); refresh token TTL 7 days |
| `app.mail` | Sender address/name |
| `app.otp` | 6 digits, 5 min expiry, 3 attempts, 60 s resend cooldown, max 3 resends/hour |
| `app.lockout` | 5 login attempts → 15 min lock; 5 PIN attempts → 15 min lock |
| `app.token` | Verification tokens expire in 15 min (24 h for first-login tokens) |
| `app.initial-admin` | Credentials for the first super admin |
| `app.security.public-endpoints` | URLs allowed without a token + GET-only paths for Swagger |
| `app.security.cors` | Allowed origin `http://localhost:3000`, common HTTP methods |

### 5.2 Typed properties classes

Enabled by `@ConfigurationPropertiesScan` on the main application class:

| Class | Prefix | Notable defaults |
|---|---|---|
| `LockoutProperties` | `app.lockout` | login/PIN attempts and lock minutes |
| `OtpProperties` | `app.otp` | OTP length, expiry, attempts, resend rules, console logging |
| `TokenProperties` | `app.token` | token expiry minutes / first-login hours |
| `SecurityProperties` | `app.security` | public endpoint list + CORS rules |

### 5.3 Other configuration classes

- **`SecurityConfig`** — builds the security filter chain; the public-endpoint list is **data-driven from `application.yml`** (not hard-coded). CSRF is disabled (stateless API), CORS is configured, and every other route requires authentication. Method-security annotations (`@PreAuthorize`) are enabled.
- **`OpenApiConfig`** — defines the "Simple Wallet API" Swagger document with a global bearer-JWT security scheme.
- **`ApplicationConfig`** — provides the BCrypt password encoder bean and enables asynchronous processing (`@EnableAsync`) used by email sending.

---

## 6. Data model

### 6.1 Entity overview

There are **19 entities**. All IDs are auto-increment integers, most tables carry a `created_at`, and all relationships are **unidirectional and lazy-loaded** (no bidirectional collections, no cascades). Sensitive values (passwords, PINs, tokens, OTPs) are **always stored hashed**.

| Entity (table) | Purpose |
|---|---|
| **UserEntity** (`users`) | Account: mobile (unique, 10 digits), email (unique), BCrypt password, role (`USER`/`ADMIN`), admin role, status, login/PIN lockout counters |
| **WalletEntity** (`wallets`) | One wallet per user: balance, reward points, active flag, low-balance threshold/state, `@Version` for optimistic locking |
| **WalletTransactionEntity** (`wallet_transactions`) | Immutable money movement: unique reference, type, status, amount, fee, remarks, optional sender/receiver wallet |
| **LedgerEntryEntity** (`ledger_entries`) | Double-entry-style line: DEBIT/CREDIT, purpose (PRINCIPAL/FEE/REFUND), amount, running `balanceAfter` |
| **WithdrawalRequestEntity** (`withdrawal_requests`) | Bank withdrawal request: bank/account details, status, reviewer, rejection reason, linked 1:1 to its transaction |
| **CouponEntity** (`coupons`) | Promotion definition: reward type/value, validity dates, usage limits, applicability, active flag (soft delete) |
| **CouponUsageEntity** (`coupon_usages`) | Record of a user redeeming a coupon (user, coupon, cashback, points, transaction) |
| **RewardRuleEntity** (`reward_rules`) | Amount range → points rule, with active flag (soft delete) |
| **RewardPointHistoryEntity** (`reward_point_history`) | Audit trail of point changes with running points balance and reason |
| **TransactionLimitEntity** (`transaction_limits`) | Per-type min/max, daily and monthly limits |
| **FeeSettingEntity** (`fee_settings`) | Per-type fixed amount or percentage fee, active flag |
| **PasswordPolicyEntity** (`password_policy`) | Singleton row (manual ID = 1): length bounds and required character classes |
| **PermissionEntity** (`permissions`) | A named authorization permission with a unique `PER_*` code |
| **RolePermissionEntity** (`role_permissions`) | Join table granting permissions to admin roles |
| **RefreshTokenEntity** (`refresh_tokens`) | Hashed refresh token with expiry and revoked flag |
| **BlacklistedTokenEntity** (`blacklisted_tokens`) | Hashed access tokens invalidated by logout, kept until expiry |
| **VerificationTokenEntity** (`verification_tokens`) | Hashed, purpose-scoped, single-use reset/first-login token |
| **OtpTokenEntity** (`otp_tokens`) | Hashed OTP with expiry, attempts, used flag |
| **KnownDeviceEntity** (`known_devices`) | Trusted device registry used for new-device alert emails |

### 6.2 Key relationships

```
UserEntity 1 ──── 1 WalletEntity
UserEntity 1 ──── * WalletTransactionEntity (as sender or receiver)
WalletTransactionEntity 1 ──── * LedgerEntryEntity
WalletEntity 1 ──── * LedgerEntryEntity
WalletTransactionEntity 1 ──── 1 WithdrawalRequestEntity
UserEntity 1 ──── * WithdrawalRequestEntity (requester + reviewer)
WalletEntity 1 ──── * RewardPointHistoryEntity
CouponEntity 1 ──── * CouponUsageEntity
```

### 6.3 Enums (fixed value sets)

| Enum | Values |
|---|---|
| `UserRoleEnums` | `USER`, `ADMIN` |
| `AdminRoleEnums` | `SUPER_ADMIN`, `FINANCE`, `CUSTOMER_SUPPORT`, `HR` |
| `UserStatusEnums` | `ACTIVE`, `BLOCKED` |
| `TransactionTypeEnums` | `LOAD`, `TRANSFER`, `WITHDRAWAL`, `CASHBACK` |
| `TransactionStatusEnums` | `SUCCESS`, `FAILED`, `PENDING` |
| `WithdrawalStatusEnums` | `PENDING`, `APPROVED`, `REJECTED` |
| `EntryTypeEnums` | `DEBIT`, `CREDIT` |
| `EntryPurposeEnums` | `PRINCIPAL`, `FEE`, `REFUND` |
| `FeeTypeEnums` | `FIXED`, `PERCENTAGE` |
| `CouponValueTypeEnums` | `FIXED`, `PERCENTAGE` |
| `CouponRewardTypeEnums` | `CASHBACK`, `POINTS` |
| `OtpPurposeEnums` | `FORGOT_PASSWORD`, `CHANGE_PASSWORD` |
| `TokenPurposeEnums` | `FORGOT_PASSWORD`, `CHANGE_PASSWORD`, `FIRST_LOGIN` |

### 6.4 Repository notes

- 19 repositories extend Spring Data `JpaRepository`; two also support dynamic `Specification` queries (user search, statement filtering).
- **All custom queries are JPQL** — there is no native SQL in the project.
- **Pessimistic write locks** (`SELECT … FOR UPDATE`) protect: wallet rows (`findWithLockByWalletId`), withdrawal requests (`findWithLockByWithdrawalId`), and coupons (`findWithLockByCode`, `findWithLockByCouponId`).
- **Bulk update/delete queries** (`@Modifying`) revoke all refresh tokens for a user, invalidate old verification tokens, delete expired blacklist entries, and replace role permissions.

---

## 7. API reference

All endpoints return `WalletResponse` with a unique success code. Protected user routes require a valid JWT and role `USER`; admin routes require a JWT plus a specific permission. `Authentication` in the tables means the caller's identity is read from the token (the mobile number is used internally).

### 7.1 Authentication & password flows (public or token-based)

| Method | Endpoint | Description | Access / code |
|---|---|---|---|
| POST | `/auth/register` | Register; temporary password + first-login token emailed | Public · `USR101` |
| POST | `/auth/login` | Login; first login returns no tokens (must change password) | Public · `AUT101`/`AUT105` |
| POST | `/auth/first-login/change-password` | Exchange emailed token + new password for access | Public · `AUT104` |
| POST | `/auth/refresh` | Rotate refresh token → new access + refresh pair | Public · `AUT102` |
| POST | `/auth/logout` | Revoke refresh token + blacklist access token | Token required · `AUT103` |
| POST | `/auth/forgot-password` | Step 1: send OTP (same response whether user exists or not) | Public · `OTP103` |
| POST | `/auth/forgot-password/verify-otp` | Step 2: OTP → single-use UUID token | Public · `OTP102` |
| POST | `/auth/forgot-password/reset` | Step 3: token + new password | Public · `PWD101` |
| POST | `/auth/change-password/request-otp` | Step 1 for logged-in users: email OTP | Token required · `OTP101` |
| POST | `/auth/change-password/verify-otp` | Step 2: OTP → token | Token required · `OTP102` |
| POST | `/auth/change-password` | Step 3: token + current + new password | Token required · `PWD102` |

### 7.2 User — wallet, money, statements

| Method | Endpoint | Description | Code |
|---|---|---|---|
| GET | `/wallet` | My wallet: balance, points, low-balance alert | `WAL101` |
| POST | `/wallet/load` | Load money (optional coupon code) | `TXN101` |
| POST | `/wallet/send` | Send money to another user (**PIN required**) | `TXN102` |
| POST | `/wallet/send/preview` | Preview receiver, fee, total, balance after | `TXN103` |
| GET | `/wallet/receiver/{mobileNumber}` | Look up receiver's name | `TXN104` |
| GET | `/wallet/limits` | Daily/monthly limits, used and remaining | `TXN105` |
| PUT | `/wallet/low-balance-alert` | Enable alert with threshold amount | `WAL102` |
| DELETE | `/wallet/low-balance-alert` | Disable alert | `WAL103` |
| GET | `/wallet/statement` | Filterable, searchable, paginated ledger statement | `TXN106` |
| GET | `/wallet/transactions/{referenceNo}` | One transaction by reference | `TXN107` |
| GET | `/wallet/summary` | Monthly in/out/fees summary (`?month=YYYY-MM`) | `WAL104` |

### 7.3 User — withdrawals, coupons, rewards, profile, dashboard, PIN

| Method | Endpoint | Description | Code |
|---|---|---|---|
| POST | `/withdrawals` | Request bank withdrawal (**PIN required**) | `WDR101` |
| POST | `/withdrawals/preview` | Preview fee and total | `WDR102` |
| GET | `/withdrawals` | My withdrawal requests (paginated, optional status) | `WDR103` |
| GET | `/withdrawals/{withdrawalId}` | One of my withdrawal requests | `WDR104` |
| POST | `/coupons/claim` | Claim a standalone coupon | `CPN101` |
| GET | `/coupons/available` | Coupons available today | `CPN108` |
| GET | `/coupons/history` | My coupon history | `CPN102` |
| GET | `/rewards` | My reward points | `RWD101` |
| GET | `/rewards/history` | My points history | `RWD102` |
| GET | `/profile` | My profile (with points) | `PRF101` |
| GET | `/dashboard` | Balance, points, 5 latest transactions and coupons | `DSH101` |
| POST | `/pin` | Set PIN (only if not set yet) | `PIN101` |
| PUT | `/pin` | Change PIN (current PIN required) | `PIN102` |
| POST | `/pin/reset` | Reset PIN using account password (also lifts lock) | `PIN103` |

> All endpoints in §7.2–7.3 require role `USER` (enforced by class-level `@PreAuthorize("hasRole('USER')")`), except `/profile`, which relies on general authentication only.

### 7.4 Admin endpoints

Every admin endpoint requires role `ADMIN` plus the listed permission (`hasAuthority('PER_...')`).

| Method | Endpoint | Description | Required permission | Code |
|---|---|---|---|---|
| POST | `/admin/admins` | Create an admin (temp password emailed) | `PER_CREATE_ADMIN` | `ADM101` |
| GET | `/admin/admins` | List admins | `PER_LIST_ADMINS` | `ADM102` |
| PUT | `/admin/admins/{userId}/role` | Change an admin's role | `PER_ASSIGN_ROLE` | `ADM103` |
| POST | `/admin/users/{userId}/reset-password` | Reset a user's/admin's password | `PER_RESET_PASSWORD` | `ADM104` |
| GET | `/admin/users` | Search users (paginated) | `PER_LIST_USERS` | `ADM106` |
| GET | `/admin/users/{userId}` | User detail + wallet + recent transactions | `PER_VIEW_USER` | `ADM107` |
| POST | `/admin/users/{userId}/block` | Block a user | `PER_BLOCK_USER` | `ADM108` |
| POST | `/admin/users/{userId}/unblock` | Unblock a user | `PER_UNBLOCK_USER` | `ADM109` |
| GET | `/admin/dashboard` | Platform KPIs | `PER_VIEW_DASHBOARD` | `ADM105` |
| GET | `/admin/withdrawals` | Withdrawal queue (paginated) | `PER_LIST_WITHDRAWALS` | `WDR107` |
| GET | `/admin/withdrawals/{id}` | View a withdrawal request | `PER_VIEW_WITHDRAWAL` | `WDR108` |
| POST | `/admin/withdrawals/{id}/approve` | Approve withdrawal | `PER_APPROVE_WITHDRAWAL` | `WDR105` |
| POST | `/admin/withdrawals/{id}/reject` | Reject with reason (money refunded) | `PER_REJECT_WITHDRAWAL` | `WDR106` |
| GET | `/admin/fees` | View fee settings | `PER_VIEW_FEE` | `FEE101` |
| PUT | `/admin/fees/{type}` | Update a fee | `PER_UPDATE_FEE` | `FEE102` |
| GET | `/admin/limits` | View transaction limits | `PER_VIEW_LIMIT` | `LIM101` |
| PUT | `/admin/limits/{type}` | Update limits | `PER_UPDATE_LIMIT` | `LIM102` |
| POST | `/admin/coupons` | Create coupon | `PER_CREATE_COUPON` | `CPN103` |
| GET | `/admin/coupons` | List coupons (paginated) | `PER_VIEW_COUPON` | `CPN104` |
| GET | `/admin/coupons/{id}` | View coupon | `PER_VIEW_COUPON` | `CPN105` |
| PUT | `/admin/coupons/{id}` | Update coupon (code never changes) | `PER_UPDATE_COUPON` | `CPN106` |
| DELETE | `/admin/coupons/{id}` | Deactivate coupon (soft delete) | `PER_DEACTIVATE_COUPON` | `CPN107` |
| POST | `/admin/rewards/rules` | Create reward range | `PER_CREATE_REWARD_RULE` | `RWD103` |
| GET | `/admin/rewards/rules` | List reward ranges | `PER_VIEW_REWARD_RULE` | `RWD104` |
| GET | `/admin/rewards/rules/{id}` | View reward range | `PER_VIEW_REWARD_RULE` | `RWD105` |
| PUT | `/admin/rewards/rules/{id}` | Update reward range | `PER_UPDATE_REWARD_RULE` | `RWD106` |
| DELETE | `/admin/rewards/rules/{id}` | Switch off range (soft delete) | `PER_DELETE_REWARD_RULE` | `RWD107` |
| GET | `/admin/password-policy` | View password policy | `PER_VIEW_PASSWORD_POLICY` | `POL101` |
| PUT | `/admin/password-policy` | Update password policy | `PER_UPDATE_PASSWORD_POLICY` | `POL102` |
| GET | `/admin/permissions` | All permissions | `PER_VIEW_PERMISSION` | `PER101` |
| GET | `/admin/permissions/me` | My own roles/permissions | `hasRole('ADMIN')` | `PER102` |
| GET | `/admin/roles` | All roles with permissions | `PER_VIEW_ROLE` | `PER103` |
| PUT | `/admin/roles/{role}/permissions` | Replace a role's permissions (not SUPER_ADMIN) | `PER_UPDATE_ROLE_PERMISSIONS` | `PER104` |
| GET | `/admin/reports/daily-transactions` | Daily transaction report | `PER_VIEW_REPORT` | `RPT101` |
| GET | `/admin/reports/fee-income` | Daily fee income | `PER_VIEW_REPORT` | `RPT102` |
| GET | `/admin/reports/reward-points` | Daily points given | `PER_VIEW_REPORT` | `RPT103` |

**Conventions used across endpoints:**

- **Pagination:** `?page=0&size=10&sortBy=createdAt&sortDir=desc` (max page size 100; `sortBy` is validated against an allow-list per endpoint).
- **Reports:** optional `?from=YYYY-MM-DD&to=YYYY-MM-DD`; no dates means today; ranges are capped at 31 days.
- **Statement filters:** `type`, `status`, `search`, `from`, `to`. Search matches remarks and the *other party's* name/mobile.
- **Response:** HTTP status comes from the error/success code tables; business errors still return a structured `WalletResponse`.

---

## 8. Core features and business logic

### 8.1 The money engine

All actual money movement is centralized in two components so rules cannot be bypassed:

- **`MoneyProcessor`** — loads, transfers, coupon claims, previews and receiver lookups.
- **`WithdrawalProcessor`** — withdrawal requests and admin approve/reject.

Everything in them runs as one atomic database transaction (`@Transactional(rollbackFor = Exception.class)`): if any step throws, nothing is saved. The thin service layer verifies the PIN first in its **own** transaction, then delegates to the processor.

**Load money:** validate wallet active → check amount range → optionally prepare coupon → save a `SUCCESS` LOAD transaction (fee 0) → credit the wallet via the ledger → apply cashback/points → check low-balance alert. Money "from outside" produces only a credit; there is no payment-gateway integration.

**Send money:** reject self-transfer → find users (receiver must be a normal `USER`) → lock both wallets → check both active, amount range, daily/monthly limits, fee and sufficient balance for `amount + fee` → save a `SUCCESS` TRANSFER transaction → debit sender principal, debit sender fee, credit receiver principal → award points to the sender → check both low-balance alerts.

**Withdraw money:** validate bank account (8–20 digits) → verify PIN → lock wallet → check limits/fee/balance → save a `PENDING` withdrawal transaction → debit principal + fee immediately → create a `PENDING` withdrawal request. The money is reserved at request time; the admin's later decision only changes status:

- **Approve** → transaction becomes `SUCCESS`, request `APPROVED`, reviewer and time recorded.
- **Reject** → requires a reason, wallet is credited back as `REFUND` entries, transaction becomes `FAILED` (so it no longer counts toward spending limits), request `REJECTED`.

### 8.2 Double-entry-style ledger

`LedgerPoster` is the only component that changes wallet balances. Every `debit`/`credit` updates `wallet.balance` and appends a `LedgerEntryEntity` with the entry type, purpose, amount, and the resulting `balanceAfter`. For example, a transfer of 100 with a fee of 5 produces:

| Wallet | Entry type | Purpose | Amount |
|---|---|---|---|
| Sender | DEBIT | PRINCIPAL | 100 |
| Sender | DEBIT | FEE | 5 |
| Receiver | CREDIT | PRINCIPAL | 100 |

This provides an audit trail and makes statements, monthly summaries, and fee-income reports straightforward queries over ledger rows.

### 8.3 Concurrency and locking

Two complementary mechanisms protect balances:

1. **Pessimistic row locks** (`SELECT … FOR UPDATE`) on wallet, coupon, and withdrawal-request rows, held until the transaction ends. In a transfer, **both wallets are locked in ascending wallet-ID order**, so two opposite-direction transfers cannot deadlock. General rule: **wallet first, coupon second**. Only wallet IDs are read first; the wallet is reloaded *after* locking so the balance is always fresh.
2. **Optimistic locking** on `WalletEntity` via a `@Version` column.

This makes double-spending and lost updates impossible even under simultaneous requests. Concurrent failures surface as HTTP 409 (`GEN014`) and are safe to retry.

### 8.4 Transaction-boundary strategy

| Situation | Strategy | Why |
|---|---|---|
| Money movement (`MoneyProcessor`, `WithdrawalProcessor`) | `@Transactional(rollbackFor = Exception.class)` | Any failure rolls everything back |
| PIN verify / OTP verify | `@Transactional(propagation = REQUIRES_NEW)` | Failed-attempt counters must **survive** a rolled-back money transaction |
| Login / change PIN | Plain `@Transactional` (no rollbackFor) | Wrong-attempt counters are saved before the exception is thrown |
| Coupon prepare / points earn | `@Transactional(propagation = MANDATORY)` | Must join an existing transaction with a locked wallet |
| Low-balance email | `afterCommit` callback | Email sent only if the money transaction actually committed |
| Email delivery | `@Async` | Never blocks or fails the triggering operation |

### 8.5 Coupons and reward points

- `CouponServiceImpl.prepare` checks all rules under a coupon row lock: active, standalone vs. payment, date window, global and per-user usage limits, minimum amount, and applicable transaction type. A failing coupon aborts the whole load/claim.
- Rewards are **cashback** (money, capped, 2 dp) or **points** (whole numbers, rounded down). A coupon can grant both.
- Cashback is paid as a **separate `CASHBACK` transaction** with its own ledger credit; usage is then recorded in `coupon_usages`.
- Transfer points are awarded to the **sender only**, based on the first matching active reward range (admin-configurable, non-overlapping ranges enforced).
- Coupon and reward-rule "deletes" are **soft deletes** — an `active` flag is flipped, preserving history.

### 8.6 Low-balance alerts

A wallet stores `lowBalanceThreshold` and `lowBalanceAlertSent`. Setting an alert when the balance is already below the threshold marks the alert as "sent" so no immediate email goes out. After every balance change, `LowBalanceService.check(wallet)` either fires the email (below threshold, not yet sent) or re-arms the flag once the balance recovers — a small state machine that prevents alert spam.

### 8.7 Authentication, OTP and passwords

- **Registration** creates a wallet immediately and emails a policy-compliant random temporary password plus a single-use first-login token. No tokens are issued at login until that password is changed.
- **Refresh-token rotation:** only the SHA-256 hash of a random refresh token is stored; each refresh revokes the old token and issues a new pair. Logout also blacklists the access-token hash until it expires.
- **Three-layer password reset:** OTP (hashed, rate-limited, 3 attempts) → single-use UUID verification token (hashed, purpose-scoped, expiring) → new password. Tokens are consumed *before* the new password is validated, so a policy failure rolls back and leaves the token usable.
- **Lockouts:** 5 wrong passwords or PIN attempts → 15-minute lock; unknown user and wrong password return identical errors to prevent account enumeration.
- **Device tracking:** a login from a new device sends an alert email (the account's first device does not).
- Password changes/resets revoke all refresh tokens, logging out every device.

---

## 9. Security model

| Control | Implementation |
|---|---|
| **Authentication** | Stateless signed JWT (HS256), 15-min access token, 7-day refresh token, rotation on refresh |
| **Authorization** | Role checks (`ROLE_USER` / `ROLE_ADMIN`) and 31 fine-grained permissions (`PER_*`) via `@PreAuthorize`; admin permissions are role-mapped in `permission.json` and cached in memory; `SUPER_ADMIN` implicitly holds all |
| **Filter chain** | `JwtAuthenticationFilter` validates token, checks blacklist, loads user and builds authorities; rejects blocked users and anyone still on a temporary password |
| **Secrets at rest** | Passwords, PINs and OTPs with BCrypt; refresh/reset/blacklist tokens with SHA-256; plain tokens shown to the client only once |
| **Rate limiting / lockout** | Login and PIN attempt counters with timed locks; OTP resend cooldown and hourly cap |
| **Data minimization** | Mobile numbers and bank accounts are masked in responses/logs (`MaskUtil`); PIN never exposed in profile responses |
| **Transport / CORS** | CSRF disabled (stateless), CORS restricted to configured origins |
| **Error responses** | 401 for missing/invalid/expired/logged-out tokens (`AUT004`/`AUT005`), 403 for insufficient permission (`GEN003`) |

---

## 10. Startup data seeding

Six `CommandLineRunner` beans execute in order at startup, each idempotent (they check before inserting):

| Order | Runner | Seeds |
|---|---|---|
| 1 | `PasswordPolicySetupRunner` | Password policy row (length 8–64, require upper/lower/digit/special, no whitespace) |
| 2 | `PermissionSetupRunner` | 31 permissions from `permission.json` and their role mappings; refreshes the permission cache |
| 3 | `InitialSetupRunner` | First `SUPER_ADMIN` from environment credentials (validates 10-digit mobile and password policy) |
| 4 | `FeeSetupRunner` | TRANSFER fee = 5.00 fixed, WITHDRAWAL fee = 10.00 fixed |
| 5 | `LimitSetupRunner` | LOAD 10/25k/50k/1M, TRANSFER 10/25k/50k/500k, WITHDRAWAL 100/50k/100k/1M (min/max/daily/monthly) |
| 6 | `RewardSetupRunner` | Three point tiers: 100–999.99 → 1 pt, 1000–4999.99 → 5 pts, 5000–25000 → 10 pts |

All of these are editable later through the admin APIs (except the implicit super-admin permissions).

---

## 11. Error handling and internationalization

### 11.1 Response envelope and error codes

All responses are `WalletResponse { success, message, data }`. Domain exceptions (`WalletException`) carry a **code**, an **HTTP status**, and optional message arguments. `GlobalExceptionHandler` (`@RestControllerAdvice`) converts exceptions into consistent responses:

| Exception type | Result |
|---|---|
| `WalletException` | Its own code/status/message |
| Validation failure (`@Valid`) | `GEN001`, 400, field→message map |
| Malformed / unreadable JSON | `GEN004`, 400 |
| Bad parameter / header / type | `GEN008`, 400 |
| Access denied | `GEN003`, 403 |
| Unknown URL / wrong method | `GEN012` (404) / `GEN013` (405) |
| Concurrency conflict | `GEN014`, 409 |
| Anything else | `GEN002`, 500 (details hidden from client, logged server-side) |

Codes are grouped by domain: `USR` users, `AUT` auth, `OTP` one-time passwords, `PWD` passwords, `POL` policy, `PIN` PINs, `TXN` transactions, `WAL` wallet, `WDR` withdrawals, `CPN` coupons, `RWD` rewards, `FEE` fees, `LIM` limits, `ADM` admin, `PER`/`ROL` permissions/roles, `GEN` general.

### 11.2 Bilingual messages

Messages live in four resource bundles: `error_en.properties`, `error_ne.properties`, `success_en.properties`, `success_ne.properties`. `MessageUtil` selects English or Nepali using the request's `Accept-Language` header (`ne` for Nepali). Error entries are formatted as `CODE=<http status>:<message>` — for example `AUT004=401:Token missing or invalid.`; the numeric prefix drives both the HTTP status and message lookup.

---

## 12. Engineering highlights

These are the details worth calling out to a reviewer or mentor:

1. **All-or-nothing money movement.** Every money-changing method is a single transaction; a failure at any step rolls back balances, transactions, and ledger entries together.
2. **Double-entry-style ledger.** Balances are never changed without a corresponding ledger row, giving a complete, queryable audit trail.
3. **Deadlock-safe locking.** Wallets are locked in a consistent order and reloaded after locking; coupons and withdrawal requests are row-locked too.
4. **Preview/execute parity.** The same `checkSend` / `checkWithdraw` rules power both preview and execution, so quoted fees and balances always match reality.
5. **Deliberate transaction boundaries.** PIN/OTP verification and lockout counters use `REQUIRES_NEW` or non-rolling-back transactions so security state persists correctly.
6. **Security by default.** Hashed secrets, token rotation and blacklisting, granular permissions, lockouts, device alerts, masked PII, anti-enumeration responses.
7. **Data-driven configuration.** Fees, limits, reward rules, coupons, permissions, public URLs and CORS come from the database or config files, not hard-coded logic.
8. **Soft deletes.** Coupons and reward rules are deactivated, preserving historical records.
9. **Asynchronous, fail-safe email.** Email is `@Async` and all send errors are caught and logged, so mail outages never break a business operation.
10. **Clean layering.** Controllers hold no business logic; MapStruct handles entity↔DTO conversion; utilities centralize money, masking, references and validation.

---

## 13. Implementation Details: Selected Java Code Examples

This appendix contains real excerpts copied from the repository. Each example names the actual file, class and method, explains the important lines, and states why the implementation matters. A fuller collection is available in `IMPLEMENTATION_SNIPPETS.md`.

### 13.1 Money Transfer Implementation

**Purpose:** Process a peer-to-peer transfer atomically: lock both wallets, validate limits/fees/balance, persist the transaction and post ledger entries.

**Actual implementation** — `src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java`, class `MoneyProcessor`, method `send(...)` (lines 110–135):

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

Same class, method `checkSend(...)` (lines 244–264):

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

Same method, transaction persistence and ledger postings (lines 137–154):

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

**Important lines:** `@Transactional(rollbackFor = Exception.class)` makes everything all-or-nothing; self-transfer is rejected up front; only wallet IDs are read before locking, so balances are fresh; the ascending-ID branch imposes one global lock order; `checkSend(...)` enforces active wallets, an ACTIVE receiver, min/max and daily/monthly limits, computes the fee and rejects `balance < amount + fee`; three ledger postings record principal, fee and receiver credit.

**Engineering significance:** rules, locking and posting cannot be bypassed by any caller, and the preview endpoint calls the same `checkSend(...)`, so quoted fees always match the charged fees.

**Source:** `src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` (lines 110–135, 137–154, 244–264).

### 13.2 Ledger Implementation

**Purpose:** Change wallet balances and record an immutable, auditable ledger line in one step.

**Actual implementation** — `src/main/java/com/as/simplewallet/service/impl/LedgerPoster.java`, class `LedgerPoster`, methods `debit` / `credit` / `saveEntry` (lines 22–48):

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

**Important lines:** `debit` subtracts, `credit` adds; both always call `saveEntry`, so a balance change cannot exist without its ledger row. `entryType` and `purpose` capture direction and reason; `balanceAfter` snapshots the resulting balance. There is deliberately no `@Transactional` here — the component joins its caller's transaction.

**Engineering significance:** statements, monthly summaries and fee-income reports are simple queries over `ledger_entries`, and every historical balance can be reconstructed.

**Source:** `src/main/java/com/as/simplewallet/service/impl/LedgerPoster.java` (lines 22–48).

### 13.3 Concurrency and Locking

**Purpose:** Prevent lost balance updates and deadlocks with pessimistic row locks, ordered acquisition and optimistic versioning.

**Actual implementation** — `src/main/java/com/as/simplewallet/repository/WalletRepository.java` (lines 18–23):

```java
@Query("select w.walletId from WalletEntity w where w.user = :user")
Optional<Integer> findWalletIdByUser(@Param("user") UserEntity user);

// locks the wallet row until the transaction ends
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<WalletEntity> findWithLockByWalletId(Integer walletId);
```

`src/main/java/com/as/simplewallet/service/impl/MoneyProcessor.java` (lines 123–133):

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

`src/main/java/com/as/simplewallet/entity/WalletEntity.java` (lines 40–57):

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

**Important lines:** `@Lock(LockModeType.PESSIMISTIC_WRITE)` issues `SELECT ... FOR UPDATE`; loading by ID after locking avoids stale balances; ascending-ID ordering prevents circular waits; `@Version` adds optimistic protection for paths that do not take the pessimistic lock.

**Engineering significance:** concurrent transfers cannot overwrite each other or deadlock; conflicts that do occur are short-lived and safely retryable (HTTP 409 / `GEN014`).

**Source:** `WalletRepository.java` (18–23), `MoneyProcessor.java` (123–133), `WalletEntity.java` (40–57).

### 13.4 JWT Security Implementation

**Purpose:** Validate tokens, reject logged-out/blocked/must-change-password users, build roles and permissions, and authorize endpoints.

**Actual implementation** — `src/main/java/com/as/simplewallet/security/JwtAuthenticationFilter.java`, method `doFilterInternal(...)` (lines 48–79):

```java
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

`src/main/java/com/as/simplewallet/controller/AdminWithdrawalController.java` (lines 56–65):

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

**Important lines:** signature and expiry are verified by `JwtUtil.isTokenValid(...)`; the blacklist is checked by token hash; two filters reject blocked users and users who still need to change a temporary password; authorities are rebuilt from the database on every request; `SecurityContextHolder` carries the authenticated mobile number; `@PreAuthorize` enforces the fine-grained permission at the endpoint.

**Engineering significance:** authorization changes take effect immediately — blocking a user or changing a role does not wait for token expiry — and no raw token is persisted.

**Source:** `JwtAuthenticationFilter.java` (48–79), `JwtUtil.java` (53–68), `JwtAuthenticationEntryPoint.java` (27–37), `AdminWithdrawalController.java` (56–65), `WalletController.java` (39).

### 13.5 Transaction Boundaries

**Purpose:** Commit security counters independently, keep money work atomic, and send notifications only after commit.

**Actual implementation** — `src/main/java/com/as/simplewallet/service/impl/PinServiceImpl.java` (lines 90–97):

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

`src/main/java/com/as/simplewallet/service/impl/CouponServiceImpl.java` (lines 34–42):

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

`src/main/java/com/as/simplewallet/service/impl/LowBalanceServiceImpl.java` (lines 44–57):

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

`src/main/java/com/as/simplewallet/service/impl/EmailServiceImpl.java` (lines 40–43):

```java
@Async
@Override
public void sendOtpEmail(String toEmail, String recipientName, String otp,
                         OtpPurposeEnums purpose, int expiryMinutes) {
```

**Important lines:** `REQUIRES_NEW` preserves failed PIN/OTP attempts even when the caller rolls back; `MANDATORY` refuses to run outside an existing transaction (so coupon checks always see a locked row); `afterCommit()` prevents false alerts for rolled-back payments; `@Async` plus swallowed exceptions keeps mail off the request path and non-fatal.

**Engineering significance:** three different correctness guarantees — security state must survive failure, money state must not, and notifications must reflect only committed facts — are expressed directly in transaction metadata.

**Source:** `PinServiceImpl.java` (90–97), `OtpServiceImpl.java` (87–104), `CouponServiceImpl.java` (34–42), `PointsServiceImpl.java` (27–36), `LowBalanceServiceImpl.java` (44–57), `EmailServiceImpl.java` (40–43, 63–67), `AuthServiceImpl.java` (99–103) — all under `src/main/java/com/as/simplewallet/service/impl/`.

---

## 14. Implementation Verification

Every claim in this document was checked against the actual source on **2026-11-17**. The table below records the verified values and the discrepancies found in the original documentation.

| Claim | Verified value | Result |
|---|---|---|
| Controllers | 19 | Confirmed |
| JPA entities | 19 | Confirmed |
| Repositories | 19 | Confirmed |
| Enums | 13 | Confirmed |
| Service interfaces / impls | 30 / 32 | Confirmed |
| MapStruct mappers | 9 | Confirmed |
| Startup seed runners | 6 | Confirmed |
| Exposed API endpoints | **72** | **Corrected** (was "~76") |
| Permissions in `permission.json` | **31** | **Corrected** (was "33") |
| Error / success message codes | **94 / 72 per language** | **Corrected** (was "~114 / ~89") |
| Admin roles | **4 enum values**: `SUPER_ADMIN`, `FINANCE`, `CUSTOMER_SUPPORT`, `HR` | **Corrected** (was "three admin roles") |
| Wallet locking strategy | `@Lock(PESSIMISTIC_WRITE)` on `findWithLockByWalletId`, ascending-ID ordering, `@Version` on `WalletEntity` | Confirmed |
| Transaction management | Atomic processors, `REQUIRES_NEW`, `MANDATORY`, `afterCommit`, `@Async` | Confirmed |
| JWT expiry / rotation | 900 000 ms (15 min) access, 7-day refresh, single-use rotation, SHA-256 blacklist | Confirmed |
| OTP implementation | 6 digits, 5-min expiry, 3 attempts, 60-s cooldown, max 3/hour, BCrypt hash | Confirmed |
| Test coverage | 1 test class, 1 `@Test` method (`contextLoads`) | Confirmed |

**Discrepancies corrected in this edition**

1. **Admin roles:** the enum defines **four** values. `permission.json` assigns permissions to three of them (`FINANCE`, `CUSTOMER_SUPPORT`, `HR`); `SUPER_ADMIN` is never listed because it implicitly holds every permission. The original "three admin roles" wording was inaccurate.
2. **Endpoint count:** 72 method-level mapping annotations across 19 controllers (the earlier "~76" counted the 19 class-level `@RequestMapping` annotations as endpoints).
3. **Permission and message counts:** `permission.json` contains 31 objects with 31 unique codes; the properties bundles contain 94 error and 72 success codes per language.

### 14.1 Compilation verification

Command executed: `gradlew.bat compileJava --no-daemon`

**Result: FAILED — 4 compilation errors from 2 independent root causes.**

**Cause 1 — unresolved `ChangePasswordOtpRequestDTO` symbol (3 errors).** The class now exists at `src/main/java/com/as/simplewallet/payload/request/ChangePasswordOtpRequestDTO.java`, but the three files that reference it do not import it, so Java cannot resolve the symbol:

| File | Line | Error |
|---|---|---|
| `controller/AuthController.java` | 144 | `cannot find symbol: class ChangePasswordOtpRequestDTO` |
| `service/PasswordService.java` | 33 | `cannot find symbol: class ChangePasswordOtpRequestDTO` |
| `service/impl/PasswordServiceImpl.java` | 168 | `cannot find symbol: class ChangePasswordOtpRequestDTO` |

The logged-in change-password flow (steps 1–3 in §7.1) is therefore still incomplete. At the time of the first verification the DTO did not exist anywhere in `src/`; a second verification, after the file appeared during this documentation task, confirmed that the remaining problem is the three missing `import` statements.

**Cause 2 — `bonusPoints` field removed but references remain (1 error).** `mapper/WalletMapper.java:28` declares `@Mapping(target = "bonusPoints", ignore = true)`, but `payload/response/TransactionResponseDTO.java:36` has the field commented out (`//private Integer bonusPoints;`). MapStruct reports: `Unknown property "bonusPoints" in result type TransactionResponseDTO.TransactionResponseDTOBuilder`. Additionally, `MoneyProcessor.load(...)` still calls `response.setBonusPoints(grant.points())` at line 103, which would also fail once the mapper issue is resolved.

**No Java source file was changed during this documentation task.** Both issues are preserved as known issues in §16.

---

## 15. Project structure

```
simple-wallet/
├── build.gradle                 # dependencies, Java 21, MapStruct/Lombok processors
├── settings.gradle              # project name
├── gradlew / gradlew.bat        # Gradle wrapper
├── .env                         # local secrets (git-ignored; not committed)
├── PROJECT_DOCUMENTATION_ENHANCED.md   # this document (editable source)
├── IMPLEMENTATION_SNIPPETS.md          # verified Java code excerpts
├── HELP.md                      # Spring Initializr boilerplate
└── src/
    ├── main/
    │   ├── java/com/as/simplewallet/
    │   │   ├── SimpleWalletApplication.java   # entry point (sets Nepal timezone)
    │   │   ├── config/        # security, OpenAPI, async, properties, 6 seed runners
    │   │   ├── controller/    # 19 REST controllers
    │   │   ├── entity/        # 19 JPA entities
    │   │   ├── enums/         # 13 enums
    │   │   ├── exception/     # WalletException + GlobalExceptionHandler
    │   │   ├── mapper/        # 9 MapStruct converters
    │   │   ├── payload/
    │   │   │   ├── request/   # request DTOs
    │   │   │   └── response/  # response DTOs + WalletResponse envelope
    │   │   ├── repository/    # 19 Spring Data repositories
    │   │   ├── security/      # JWT filter + authentication entry point
    │   │   ├── service/       # 30 service interfaces + CouponGrant record
    │   │   │   └── impl/      # 32 implementations/processors
    │   │   └── util/          # JWT, hashing, masking, money, OTP, pagination, etc.
    │   └── resources/
    │       ├── application.yml
    │       ├── permission.json                  # 31 permission definitions
    │       ├── error_en.properties / error_ne.properties    # 94 codes each
    │       ├── success_en.properties / success_ne.properties # 72 codes each
    │       └── templates/email/                 # otp, alert, temporary-password
    └── test/java/com/as/simplewallet/
        └── SimpleWalletApplicationTests.java   # single context-load smoke test
```

---

## 16. Known issues and current state

Be aware of the following when reviewing or running the project:

1. **Unresolved DTO import blocks compilation (3 errors).** `ChangePasswordOtpRequestDTO` exists in `payload/request`, but `AuthController`, `PasswordService` and `PasswordServiceImpl` do not import it, so those three references do not resolve. The logged-in change-password flow is incomplete.
2. **Second compilation problem (1 error).** `TransactionResponseDTO.bonusPoints` is commented out, while `WalletMapper` and `MoneyProcessor.load(...)` still reference it. The project does **not** compile until both issues are resolved.
3. **Minimal test coverage.** The only test is `contextLoads()` — a Spring context smoke test that requires a reachable database. There are no unit or integration tests for the money, security, or coupon logic.
4. **No version-control history yet.** The `master` branch currently has no commits, so there is no change history to review.
5. **Swagger disabled by default.** Set `API_DOCS_ENABLED=true` to use Swagger UI.
6. **Load money is a direct credit** — there is no external payment-gateway integration; the admin/other processes that put money "outside → wallet" are not part of this codebase.
7. **Emails require valid SMTP credentials**; otherwise sends fail silently (logged) and first-login passwords/OTPs would not reach users unless `OTP_LOG_IN_CONSOLE=true` is used for local development.

---

## 17. Suggested improvements

A short roadmap a mentor is likely to appreciate:

- **Fix the two compilation problems:** add the missing `ChangePasswordOtpRequestDTO` imports to the three referencing classes, and restore/remove the `bonusPoints` field consistently across `TransactionResponseDTO`, `WalletMapper` and `MoneyProcessor`.
- **Add automated tests:** unit tests for money rules (limits, fees, coupon math, ledger entries) and integration tests using Testcontainers for PostgreSQL, including concurrency tests for the wallet locks.
- **Add idempotency keys** on money-moving POST endpoints so client retries cannot create duplicate transactions.
- **Introduce an audit/activity log table** for sensitive admin actions beyond the existing reviewer fields.
- **Externalize the initial admin password** into a proper secrets manager rather than a plain `.env` value.
- **Add rate limiting at the gateway level** in addition to the in-app lockouts.
- **Paginate all list endpoints consistently** and add API versioning (`/v1/...`).
- **Enable Swagger in development** and publish the OpenAPI spec as part of CI.
- **Add a CI pipeline** (build + tests + static analysis) once tests exist, and commit an initial version to git.

---

*End of document.*
