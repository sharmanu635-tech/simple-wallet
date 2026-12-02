# Simple Wallet

A secure, production-style **digital wallet backend API** built with **Java 21** and **Spring Boot 3.3.4**, backed by **PostgreSQL**.

It is a REST API only (no front-end): users can register, log in, load money, send money with a PIN, withdraw to a bank with admin approval, use coupons, earn reward points, view statements, and configure low-balance alerts. Admins manage users, withdrawals, fees, limits, coupons, reward rules, permissions and reports.

## Tech stack

| | |
|---|---|
| Language / framework | Java 21, Spring Boot 3.3.4 |
| Persistence | Spring Data JPA / Hibernate, PostgreSQL |
| Security | Spring Security, stateless JWT (15-min access + 7-day rotating refresh token) |
| Other | MapStruct, Lombok, Thymeleaf (HTML email), springdoc OpenAPI (Swagger UI), Gradle |
| Build | `./gradlew bootRun` (or `gradlew.bat bootRun` on Windows) — port `8080` |

## Quick start

1. Install **Java 21** and **PostgreSQL**, then create a database:
   ```sql
   CREATE DATABASE simple_wallet_db;
   ```
2. Copy `.env.example` to `.env` and fill in the values. **Never commit `.env`.**
   - Required (no defaults): `DB_PASSWORD`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `JWT_SECRET`, `INITIAL_ADMIN_PASSWORD`
3. Start the app:
   ```bash
   ./gradlew bootRun        # Windows: gradlew.bat bootRun
   ```
   Hibernate creates/updates tables and six startup runners seed the password policy, 31 permissions, the first SUPER_ADMIN, default fees, limits and reward rules.
4. Enable Swagger UI with `API_DOCS_ENABLED=true` and open `http://localhost:8080/swagger-ui.html`.
   For local OTP testing, set `OTP_LOG_IN_CONSOLE=true`.

## Testing

There is currently a single smoke test (`contextLoads`).

## Highlights

- All money movement is atomic (`@Transactional(rollbackFor = Exception.class)`) and funnelled through two processors.
- Double-entry-style ledger: every balance change appends a ledger row with `balanceAfter`.
- Deadlock-safe locking: pessimistic write locks, ascending wallet-ID order, plus `@Version` optimistic locking.
- Deliberate transaction boundaries: PIN/OTP verification uses `REQUIRES_NEW`, coupon/points use `MANDATORY`, low-balance email uses `afterCommit`, email delivery is `@Async`.
- Per-endpoint `@PreAuthorize` authorization with 31 `PER_*` permissions; `SUPER_ADMIN` implicitly holds all.
- Bilingual (English/Nepali) success and error messages selected via `Accept-Language: ne`.