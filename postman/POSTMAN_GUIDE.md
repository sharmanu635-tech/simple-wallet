# Simple Wallet - Postman Guide (every request, one by one)

Generated from the actual Java source. Import `Simple-Wallet.postman_collection.json` and `Simple-Wallet.postman_environment.json`, select the environment, then follow the run order in section 1.

## 1. Run order (important - requests depend on each other)

1. Start the app and set the environment variables below (especially `adminMobile` / `adminPassword` from your `.env`).
2. **01 Authentication**: Register -> check email -> First login change password -> Login (user) -> Admin login.
3. **07 Rewards and PIN**: Set PIN (required before send/withdraw).
4. **12 Admin Coupons**: Create coupon (only if you want to test coupons).
5. **02 Wallet and Money**: Load money -> Send money (to `receiverMobile`, which must be a second registered user).
6. **05 Withdrawals**: Request withdrawal -> **10 Admin Withdrawals**: Approve or Reject.
7. Statements, reports and config requests can be run any time afterwards.

OTP and first-login tokens arrive by email. For local testing set `OTP_LOG_IN_CONSOLE=true` in `.env` to print OTPs to the console.

## 2. Environment variables

| Variable | Meaning |
|---|---|
| `baseUrl` | initial value: `http://localhost:8080` |
| `userMobile` | initial value: `9800000001` |
| `userPassword` | initial value: `ChangeMe@123` |
| `userPin` | initial value: `1234` |
| `newUserPin` | initial value: `4321` |
| `receiverMobile` | initial value: `9800000002` |
| `newUserMobile` | initial value: `9800000010` |
| `newUserEmail` | initial value: `newuser@example.com` |
| `newUserPassword` | initial value: `NewPass@123` |
| `adminMobile` | initial value: `9800000000` |
| `adminPassword` | initial value: `AdminPass@123` |
| `newAdminMobile` | initial value: `9800000011` |
| `newAdminEmail` | initial value: `newadmin@example.com` |
| `accessToken` | filled automatically by a test script |
| `refreshToken` | filled automatically by a test script |
| `adminAccessToken` | filled automatically by a test script |
| `adminRefreshToken` | filled automatically by a test script |
| `firstLoginToken` | initial value: `PASTE_FROM_WELCOME_EMAIL` |
| `resetToken` | filled automatically by a test script |
| `changePasswordToken` | filled automatically by a test script |
| `otp` | initial value: `000000` |
| `userId` | initial value: `1` |
| `withdrawalId` | initial value: `1` |
| `couponId` | initial value: `1` |
| `couponCode` | initial value: `POSTMAN50` |
| `ruleId` | initial value: `1` |
| `referenceNo` | filled automatically by a test script |
| `role` | initial value: `FINANCE` |
| `feeType` | initial value: `TRANSFER` |
| `limitType` | initial value: `TRANSFER` |
| `month` | initial value: `2026-11` |

## 3. Conventions used by every request

- **URL:** `{{baseUrl}}` + path. Query strings are listed explicitly per request.
- **Headers:** `Content-Type: application/json`, `Accept: application/json`. Optionally add `Accept-Language: ne` for Nepali messages.
- **Authentication:** `none` = public; `user` = `Authorization: Bearer {{accessToken}}`; `admin` = `Authorization: Bearer {{adminAccessToken}}`. Postman adds this automatically from the request Auth tab.
- **Every request has a test script** that asserts a 2xx status and `success=true`, plus extra scripts that save tokens/IDs into the environment.

## 4. Requests (folder by folder)

### 00 - Setup

#### 1. API docs (health check)

- **Method / URL:** `GET {{baseUrl}}/v3/api-docs`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Only works when API_DOCS_ENABLED=true. Confirms the server is up.

### 01 - Authentication

#### 2. 1. Register (new user)

- **Method / URL:** `POST {{baseUrl}}/auth/register`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "email":  "{{newUserEmail}}",
      "lastName":  "User",
      "firstName":  "Test",
      "mobileNumber":  "{{newUserMobile}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Sends a temporary password and a first-login token by email. Set OTP_LOG_IN_CONSOLE=true locally to see OTPs in the console.

#### 3. 2. Login (user)

- **Method / URL:** `POST {{baseUrl}}/auth/login`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "deviceId":  "postman-user",
      "deviceName":  "Postman",
      "password":  "{{userPassword}}",
      "identifier":  "{{userMobile}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. If passwordChangeRequired=true, no tokens are returned - complete request 4 first.

#### 4. 3. Admin login

- **Method / URL:** `POST {{baseUrl}}/auth/login`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "deviceId":  "postman-admin",
      "deviceName":  "Postman",
      "password":  "{{adminPassword}}",
      "identifier":  "{{adminMobile}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Uses INITIAL_ADMIN_MOBILE / INITIAL_ADMIN_PASSWORD from your .env. All /admin/** requests need {{adminAccessToken}}.

#### 5. 4. First login change password

- **Method / URL:** `POST {{baseUrl}}/auth/first-login/change-password`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "newPassword":  "{{newUserPassword}}",
      "confirmPassword":  "{{newUserPassword}}",
      "token":  "{{firstLoginToken}}",
      "identifier":  "{{userMobile}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. token = the UUID in the welcome email. After success, re-run request 2 to get user tokens.

#### 6. 5. Refresh token (rotate)

- **Method / URL:** `POST {{baseUrl}}/auth/refresh`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "refreshToken":  "{{refreshToken}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Each refresh token is single use - always save the new pair.

#### 7. 6. Logout

- **Method / URL:** `POST {{baseUrl}}/auth/logout`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "refreshToken":  "{{refreshToken}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Bearer {{accessToken}} is added automatically. Blacklists the access token and revokes the refresh token.

#### 8. 7. Forgot password - request OTP

- **Method / URL:** `POST {{baseUrl}}/auth/forgot-password`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "identifier":  "{{userMobile}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Always returns OTP103 whether the account exists or not (anti-enumeration).

#### 9. 8. Forgot password - verify OTP

- **Method / URL:** `POST {{baseUrl}}/auth/forgot-password/verify-otp`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "identifier":  "{{userMobile}}",
      "otp":  "{{otp}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Put the 6-digit OTP from email/console in {{otp}}.

#### 10. 9. Forgot password - reset

- **Method / URL:** `POST {{baseUrl}}/auth/forgot-password/reset`
- **Auth:** none (public)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "newPassword":  "{{newUserPassword}}",
      "confirmPassword":  "{{newUserPassword}}",
      "token":  "{{resetToken}}",
      "identifier":  "{{userMobile}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Public. Consumes {{resetToken}}; set {{userPassword}} to the new password afterwards.

#### 11. 10. Change password - request OTP

- **Method / URL:** `POST {{baseUrl}}/auth/change-password/request-otp`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Bearer {{accessToken}} required (logged-in user).

#### 12. 11. Change password - verify OTP

- **Method / URL:** `POST {{baseUrl}}/auth/change-password/verify-otp`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "otp":  "{{otp}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Bearer {{accessToken}} required. Body is ChangePasswordOtpRequestDTO with only the otp field.

#### 13. 12. Change password - confirm

- **Method / URL:** `POST {{baseUrl}}/auth/change-password`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "newPassword":  "{{newUserPassword}}",
      "token":  "{{changePasswordToken}}",
      "currentPassword":  "{{userPassword}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Bearer {{accessToken}} required. Note: no confirmPassword field in this DTO.

### 02 - Wallet and Money

#### 14. 1. My wallet

- **Method / URL:** `GET {{baseUrl}}/wallet`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Returns balance, reward points, low-balance alert state.

#### 15. 2. Load money

- **Method / URL:** `POST {{baseUrl}}/wallet/load`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "amount":  1000,
      "remarks":  "Postman load",
      "couponCode":  "{{couponCode}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** No PIN, no fee. couponCode is optional - clear it or use a coupon created in folder 12.

#### 16. 3. Send money (requires PIN)

- **Method / URL:** `POST {{baseUrl}}/wallet/send`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "amount":  100,
      "pin":  "{{userPin}}",
      "remarks":  "Postman send",
      "receiverMobileNumber":  "{{receiverMobile}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Set {{userPin}} first (folder 07). Receiver must be another registered USER.

#### 17. 4. Preview send

- **Method / URL:** `POST {{baseUrl}}/wallet/send/preview`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "receiverMobileNumber":  "{{receiverMobile}}",
      "amount":  100
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Shows receiver name, fee, total and balanceAfter. Uses the same validation as send.

#### 18. 5. Lookup receiver

- **Method / URL:** `GET {{baseUrl}}/wallet/receiver/{{receiverMobile}}`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Only normal users can be receivers; admins look like missing wallets.

#### 19. 6. My limits

- **Method / URL:** `GET {{baseUrl}}/wallet/limits`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Daily/monthly limits for TRANSFER and WITHDRAWAL with used/remaining.

#### 20. 7. Set low balance alert

- **Method / URL:** `PUT {{baseUrl}}/wallet/low-balance-alert`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "amount":  500
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Alert fires only after balance falls below the threshold a second time.

#### 21. 8. Clear low balance alert

- **Method / URL:** `DELETE {{baseUrl}}/wallet/low-balance-alert`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Removes the threshold.

### 03 - Statements

#### 22. 1. Statement (filtered + paged)

- **Method / URL:** `GET {{baseUrl}}/wallet/statement?page=0&size=10&sortBy=createdAt&sortDir=desc&type=&status=&search=&from=&to=`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Leave filters empty to see all. search matches remarks and the other party.

#### 23. 2. Transaction by reference

- **Method / URL:** `GET {{baseUrl}}/wallet/transactions/{{referenceNo}}`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Uses {{referenceNo}} captured by load/send scripts.

#### 24. 3. Monthly summary

- **Method / URL:** `GET {{baseUrl}}/wallet/summary?month={{month}}`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** month format YYYY-MM; omit the query param entirely for the current month.

### 04 - Dashboard and Profile

#### 25. 1. My dashboard

- **Method / URL:** `GET {{baseUrl}}/dashboard`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Balance, points, top-5 transactions, available coupons.

#### 26. 2. My profile

- **Method / URL:** `GET {{baseUrl}}/profile`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Any authenticated user; no hasRole(USER) restriction.

### 05 - Withdrawals (user)

#### 27. 1. Request withdrawal

- **Method / URL:** `POST {{baseUrl}}/withdrawals`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "accountNumber":  "1234567890",
      "pin":  "{{userPin}}",
      "accountHolderName":  "Test User",
      "amount":  500,
      "bankName":  "Test Bank"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Account number must be 8-20 digits. Money is debited immediately with status PENDING.

#### 28. 2. Preview withdrawal

- **Method / URL:** `POST {{baseUrl}}/withdrawals/preview`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "amount":  500
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Shows fee and total before the PIN is asked.

#### 29. 3. My withdrawals

- **Method / URL:** `GET {{baseUrl}}/withdrawals?page=0&size=10&sortBy=createdAt&sortDir=desc&status=`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Optional status: PENDING, APPROVED, REJECTED.

#### 30. 4. One withdrawal

- **Method / URL:** `GET {{baseUrl}}/withdrawals/{{withdrawalId}}`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Uses {{withdrawalId}} saved by request 1.

### 06 - Coupons (user)

#### 31. 1. Claim standalone coupon

- **Method / URL:** `POST {{baseUrl}}/coupons/claim`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "code":  "{{couponCode}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Coupon must have standalone=true. Create one in folder 12.

#### 32. 2. Available coupons

- **Method / URL:** `GET {{baseUrl}}/coupons/available`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Active, unused, currently valid coupons.

#### 33. 3. Coupon history

- **Method / URL:** `GET {{baseUrl}}/coupons/history?page=0&size=10&sortBy=createdAt&sortDir=desc`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Paginated redemption history.

### 07 - Rewards and PIN

#### 34. 1. My reward points

- **Method / URL:** `GET {{baseUrl}}/rewards`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Current points total.

#### 35. 2. Reward history

- **Method / URL:** `GET {{baseUrl}}/rewards/history?page=0&size=10&sortBy=createdAt&sortDir=desc`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Points audit trail with running balance.

#### 36. 3. Set PIN

- **Method / URL:** `POST {{baseUrl}}/pin`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "pin":  "{{userPin}}",
      "confirmPin":  "{{userPin}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Run this ONCE before send/withdraw. Only works when no PIN is set yet.

#### 37. 4. Change PIN

- **Method / URL:** `PUT {{baseUrl}}/pin`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "currentPin":  "{{userPin}}",
      "newPin":  "{{newUserPin}}"
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** DTO has currentPin and newPin only (no confirmPin).

#### 38. 5. Reset PIN with password

- **Method / URL:** `POST {{baseUrl}}/pin/reset`
- **Auth:** user (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "password":  "{{userPassword}}",
      "newPin":  "{{userPin}}",
      "confirmPin":  "{{userPin}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Requires account password; also clears a PIN lock.

### 08 - Admin Accounts and Permissions

#### 39. 1. Create admin

- **Method / URL:** `POST {{baseUrl}}/admin/admins`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "email":  "{{newAdminEmail}}",
      "adminRole":  "FINANCE",
      "lastName":  "Admin",
      "firstName":  "New",
      "mobileNumber":  "{{newAdminMobile}}"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Cannot create SUPER_ADMIN. Temporary password + first-login token are emailed.

#### 40. 2. List admins

- **Method / URL:** `GET {{baseUrl}}/admin/admins`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 41. 3. Change admin role

- **Method / URL:** `PUT {{baseUrl}}/admin/admins/{{userId}}/role`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "adminRole":  "CUSTOMER_SUPPORT"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** SUPER_ADMIN cannot be changed.

#### 42. 4. Reset user password

- **Method / URL:** `POST {{baseUrl}}/admin/users/{{userId}}/reset-password`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Only SUPER_ADMIN can reset another admin; cannot reset your own.

#### 43. 5. All permissions

- **Method / URL:** `GET {{baseUrl}}/admin/permissions`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 44. 6. My permissions

- **Method / URL:** `GET {{baseUrl}}/admin/permissions/me`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Reads roles/permissions from the current token.

#### 45. 7. All roles

- **Method / URL:** `GET {{baseUrl}}/admin/roles`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 46. 8. Replace role permissions

- **Method / URL:** `PUT {{baseUrl}}/admin/roles/{{role}}/permissions`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "permissions":  [
                          "PER_VIEW_REPORT",
                          "PER_VIEW_USER"
                      ]
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Use role = FINANCE, CUSTOMER_SUPPORT or HR. SUPER_ADMIN is rejected.

### 09 - Admin Users

#### 47. 1. Search users

- **Method / URL:** `GET {{baseUrl}}/admin/users?search=&status=&page=0&size=10&sortBy=createdAt&sortDir=desc`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** search by email, mobile or name; status ACTIVE/BLOCKED.

#### 48. 2. View user

- **Method / URL:** `GET {{baseUrl}}/admin/users/{{userId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** User detail + wallet + 5 recent transactions.

#### 49. 3. Block user

- **Method / URL:** `POST {{baseUrl}}/admin/users/{{userId}}/block`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Revokes all refresh tokens; access tokens are rejected on next use.

#### 50. 4. Unblock user

- **Method / URL:** `POST {{baseUrl}}/admin/users/{{userId}}/unblock`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Clears the login lock.

### 10 - Admin Withdrawals

#### 51. 1. Withdrawal queue

- **Method / URL:** `GET {{baseUrl}}/admin/withdrawals?status=PENDING&page=0&size=10&sortBy=createdAt&sortDir=desc`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 52. 2. View withdrawal

- **Method / URL:** `GET {{baseUrl}}/admin/withdrawals/{{withdrawalId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 53. 3. Approve withdrawal

- **Method / URL:** `POST {{baseUrl}}/admin/withdrawals/{{withdrawalId}}/approve`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Transaction becomes SUCCESS; reviewer and time recorded.

#### 54. 4. Reject withdrawal

- **Method / URL:** `POST {{baseUrl}}/admin/withdrawals/{{withdrawalId}}/reject`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "reason":  "Test rejection from Postman"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Requires a reason; money and fee are credited back as REFUND.

### 11 - Admin Fees and Limits

#### 55. 1. Get fees

- **Method / URL:** `GET {{baseUrl}}/admin/fees`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 56. 2. Update fee

- **Method / URL:** `PUT {{baseUrl}}/admin/fees/{{feeType}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "feeValue":  5,
      "active":  true,
      "feeType":  "FIXED"
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** feeType path: TRANSFER or WITHDRAWAL. Set env feeType accordingly.

#### 57. 3. Get limits

- **Method / URL:** `GET {{baseUrl}}/admin/limits`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 58. 4. Update limits

- **Method / URL:** `PUT {{baseUrl}}/admin/limits/{{limitType}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "monthlyLimit":  500000,
      "maxAmount":  25000,
      "dailyLimit":  50000,
      "minAmount":  10
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Enforces min <= max <= daily <= monthly. limitType: LOAD, TRANSFER or WITHDRAWAL.

### 12 - Admin Coupons

#### 59. 1. Create coupon

- **Method / URL:** `POST {{baseUrl}}/admin/coupons`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "perUserLimit":  5,
      "startDate":  "2026-01-01",
      "standalone":  false,
      "expiryDate":  "2026-12-31",
      "code":  "{{couponCode}}",
      "valueType":  "FIXED",
      "minAmount":  100,
      "description":  "Postman test coupon",
      "rewardValue":  50,
      "totalUsageLimit":  100,
      "rewardType":  "CASHBACK",
      "applicableType":  "LOAD",
      "active":  true
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** capAmount omitted for a FIXED coupon. Use valueType PERCENTAGE with capAmount for a capped % coupon.

#### 60. 2. List coupons

- **Method / URL:** `GET {{baseUrl}}/admin/coupons?page=0&size=10&sortBy=createdAt&sortDir=desc&active=`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 61. 3. View coupon

- **Method / URL:** `GET {{baseUrl}}/admin/coupons/{{couponId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 62. 4. Update coupon

- **Method / URL:** `PUT {{baseUrl}}/admin/coupons/{{couponId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "perUserLimit":  5,
      "startDate":  "2026-01-01",
      "standalone":  false,
      "expiryDate":  "2026-12-31",
      "code":  "{{couponCode}}",
      "valueType":  "FIXED",
      "minAmount":  100,
      "description":  "Postman test coupon",
      "rewardValue":  50,
      "totalUsageLimit":  100,
      "rewardType":  "CASHBACK",
      "applicableType":  "LOAD",
      "active":  true
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** The code itself never changes.

#### 63. 5. Deactivate coupon

- **Method / URL:** `DELETE {{baseUrl}}/admin/coupons/{{couponId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Soft delete: sets active=false.

### 13 - Admin Reward Rules

#### 64. 1. Create reward rule

- **Method / URL:** `POST {{baseUrl}}/admin/rewards/rules`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "active":  true,
      "maxAmount":  999.99,
      "minAmount":  100,
      "points":  1
  }
  ```
- **Test script:** 1 custom line(s) + the shared 2xx / success assertions
- **Note:** Active ranges must not overlap another active range.

#### 65. 2. List reward rules

- **Method / URL:** `GET {{baseUrl}}/admin/rewards/rules`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 66. 3. View reward rule

- **Method / URL:** `GET {{baseUrl}}/admin/rewards/rules/{{ruleId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 67. 4. Update reward rule

- **Method / URL:** `PUT {{baseUrl}}/admin/rewards/rules/{{ruleId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "active":  true,
      "maxAmount":  999.99,
      "minAmount":  100,
      "points":  1
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 68. 5. Switch off reward rule

- **Method / URL:** `DELETE {{baseUrl}}/admin/rewards/rules/{{ruleId}}`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Soft delete: sets active=false.

### 14 - Admin Dashboard, Reports and Policy

#### 69. 1. Admin dashboard

- **Method / URL:** `GET {{baseUrl}}/admin/dashboard`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Total users, money in system, today transactions, pending withdrawals.

#### 70. 2. Daily transactions report

- **Method / URL:** `GET {{baseUrl}}/admin/reports/daily-transactions?from=&to=`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** Leave dates empty for today. Range max 31 days.

#### 71. 3. Fee income report

- **Method / URL:** `GET {{baseUrl}}/admin/reports/fee-income?from=&to=`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 72. 4. Reward points report

- **Method / URL:** `GET {{baseUrl}}/admin/reports/reward-points?from=&to=`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 73. 5. Get password policy

- **Method / URL:** `GET {{baseUrl}}/admin/password-policy`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body:** none
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions

#### 74. 6. Update password policy

- **Method / URL:** `PUT {{baseUrl}}/admin/password-policy`
- **Auth:** admin (Bearer token from environment)
- **Headers:** `Content-Type: application/json`, `Accept: application/json`
- **Body (JSON):**

  ```json
  {
      "requireSpecialCharacter":  true,
      "requireLowercase":  true,
      "requireDigit":  true,
      "requireUppercase":  true,
      "allowWhitespace":  false,
      "minLength":  8,
      "maxLength":  64
  }
  ```
- **Test script:** 0 custom line(s) + the shared 2xx / success assertions
- **Note:** minLength must be >= number of required character classes.

---

Total requests: 74

Endpoint counts verified against source: 19 controllers, 72 endpoint mappings + 1 health/docs check = 73 requests (admin login is a second call to `/auth/login`, included as a separate request).
