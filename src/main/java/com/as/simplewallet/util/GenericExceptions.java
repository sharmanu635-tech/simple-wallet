package com.as.simplewallet.util;

import com.as.simplewallet.exception.WalletException;

public class GenericExceptions {

    private GenericExceptions() {
    }

    // ----- User -----
    public static WalletException mobileNumberAlreadyRegistered(Object mobileNumber) {
        return new WalletException("USR001", mobileNumber);
    }

    public static WalletException emailAlreadyRegistered(Object email) {
        return new WalletException("USR002", email);
    }

    public static WalletException userNotFound(Object identifier) {
        return new WalletException("USR003", identifier);
    }

    // ----- Authentication (AUT004 and AUT005 are returned by the security entry point) -----
    public static WalletException invalidCredentials() {
        return new WalletException("AUT001");
    }

    public static WalletException accountLocked(Object minutesRemaining) {
        return new WalletException("AUT002", minutesRemaining);
    }

    public static WalletException accountBlocked() {
        return new WalletException("AUT003");
    }

    public static WalletException invalidRefreshToken() {
        return new WalletException("AUT006");
    }

    public static WalletException currentPasswordIncorrect() {
        return new WalletException("AUT007");
    }

    public static WalletException newPasswordSameAsCurrent() {
        return new WalletException("AUT008");
    }

    // ----- UUID token -----
    public static WalletException invalidToken() {
        return new WalletException("TOK001");
    }

    public static WalletException tokenExpired() {
        return new WalletException("TOK002");
    }

    // ----- OTP -----
    public static WalletException invalidOtp() {
        return new WalletException("OTP001");
    }

    public static WalletException otpExpired() {
        return new WalletException("OTP002");
    }

    public static WalletException otpAlreadyUsed() {
        return new WalletException("OTP003");
    }

    public static WalletException tooManyOtpAttempts() {
        return new WalletException("OTP004");
    }

    public static WalletException tooManyOtpRequests(Object minutes) {
        return new WalletException("OTP005", minutes);
    }

    public static WalletException otpResendTooSoon(Object seconds) {
        return new WalletException("OTP006", seconds);
    }

    public static WalletException otpRequestNotFound() {
        return new WalletException("OTP007");
    }

    // ----- Password rules -----
    public static WalletException passwordTooShort(Object minLength) {
        return new WalletException("PWD001", minLength);
    }

    public static WalletException passwordTooLong(Object maxLength) {
        return new WalletException("PWD002", maxLength);
    }

    public static WalletException passwordMissingUppercase() {
        return new WalletException("PWD003");
    }

    public static WalletException passwordMissingLowercase() {
        return new WalletException("PWD004");
    }

    public static WalletException passwordMissingDigit() {
        return new WalletException("PWD005");
    }

    public static WalletException passwordMissingSpecialCharacter() {
        return new WalletException("PWD006");
    }

    public static WalletException passwordContainsWhitespace() {
        return new WalletException("PWD007");
    }

    public static WalletException passwordMismatch() {
        return new WalletException("PWD008");
    }

    // ----- Password policy setup -----
    public static WalletException passwordPolicyNotFound() {
        return new WalletException("POL001");
    }

    public static WalletException passwordPolicyMinExceedsMax(Object minLength, Object maxLength) {
        return new WalletException("POL002", minLength, maxLength);
    }

    public static WalletException passwordPolicyMinTooShort(Object minLength, Object requiredTypes) {
        return new WalletException("POL003", minLength, requiredTypes);
    }

    // ----- Coupons -----
    public static WalletException couponNotFound(Object code) {
        return new WalletException("CPN001", code);
    }

    public static WalletException couponExpired() {
        return new WalletException("CPN002");
    }

    public static WalletException couponNotStarted(Object startDate) {
        return new WalletException("CPN003", startDate);
    }

    public static WalletException couponUsageLimitReached() {
        return new WalletException("CPN004");
    }

    public static WalletException couponUserLimitReached() {
        return new WalletException("CPN005");
    }

    public static WalletException couponMinimumAmount(Object minimum) {
        return new WalletException("CPN006", minimum);
    }

    public static WalletException couponWrongType() {
        return new WalletException("CPN007");
    }

    public static WalletException couponCodeExists(Object code) {
        return new WalletException("CPN008", code);
    }

    public static WalletException invalidCouponSetup() {
        return new WalletException("CPN009");
    }

    public static WalletException couponNotActive() {
        return new WalletException("CPN010");
    }

    public static WalletException couponNeedsPayment() {
        return new WalletException("CPN011");
    }

    // ----- Reward points -----
    public static WalletException rewardRuleNotFound(Object id) {
        return new WalletException("RWD001", id);
    }

    public static WalletException rewardRangeMinAboveMax() {
        return new WalletException("RWD002");
    }

    public static WalletException rewardRangesOverlap() {
        return new WalletException("RWD003");
    }

    public static WalletException invalidPoints() {
        return new WalletException("RWD004");
    }

    // ----- Statement and search -----
    public static WalletException transactionNotFound(Object referenceNo) {
        return new WalletException("TXN007", referenceNo);
    }

    public static WalletException invalidDateRange() {
        return new WalletException("TXN008");
    }

    public static WalletException invalidMonth(Object month) {
        return new WalletException("TXN015", month);
    }

    public static WalletException searchTextEmpty() {
        return new WalletException("GEN009");
    }

    public static WalletException dateRangeTooLong(Object maxDays) {
        return new WalletException("GEN011", maxDays);
    }

    // ----- Withdrawals -----
    public static WalletException invalidBankAccount() {
        return new WalletException("WDR001");
    }

    public static WalletException withdrawalNotFound(Object id) {
        return new WalletException("WDR002", id);
    }

    public static WalletException withdrawalAlreadyDecided(Object status) {
        return new WalletException("WDR003", status);
    }

    public static WalletException withdrawalRejectReasonRequired() {
        return new WalletException("WDR004");
    }

    // ----- Pagination and sorting -----
    public static WalletException invalidPagination(Object page, Object size) {
        return new WalletException("GEN005", page, size);
    }

    public static WalletException invalidSortField(Object sortBy, Object allowedFields) {
        return new WalletException("GEN006", sortBy, allowedFields);
    }

    public static WalletException invalidSortDirection(Object sortDir) {
        return new WalletException("GEN007", sortDir);
    }

    // ----- Wallet and transactions -----
    public static WalletException walletNotFound(Object mobileNumber) {
        return new WalletException("WAL001", mobileNumber);
    }

    public static WalletException insufficientBalance() {
        return new WalletException("WAL002");
    }

    public static WalletException walletNotActive() {
        return new WalletException("WAL003");
    }

    public static WalletException amountMustBePositive() {
        return new WalletException("TXN001");
    }

    public static WalletException cannotSendToSelf() {
        return new WalletException("TXN005");
    }

    public static WalletException tooManyDecimalPlaces() {
        return new WalletException("TXN006");
    }

    // ----- Fees -----
    public static WalletException feeNotFound(Object type) {
        return new WalletException("FEE001", type);
    }

    public static WalletException invalidFeeSetup() {
        return new WalletException("FEE002");
    }

    // ----- Limits -----
    public static WalletException limitNotFound(Object type) {
        return new WalletException("LIM001", type);
    }

    public static WalletException minimumAboveMaximum() {
        return new WalletException("LIM002");
    }

    public static WalletException dailyLimitBelowMaximum() {
        return new WalletException("LIM003");
    }

    public static WalletException monthlyLimitBelowDaily() {
        return new WalletException("LIM004");
    }

    public static WalletException amountBelowMinimum(Object minimum) {
        return new WalletException("TXN002", minimum);
    }

    public static WalletException amountAboveMaximum(Object maximum) {
        return new WalletException("TXN003", maximum);
    }

    public static WalletException dailyLimitExceeded(Object dailyLimit, Object remaining) {
        return new WalletException("TXN004", dailyLimit, remaining);
    }

    public static WalletException monthlyLimitExceeded(Object monthlyLimit, Object remaining) {
        return new WalletException("TXN010", monthlyLimit, remaining);
    }

    // ----- PIN -----
    public static WalletException pinNotSet() {
        return new WalletException("PIN001");
    }

    public static WalletException pinAlreadySet() {
        return new WalletException("PIN002");
    }

    public static WalletException invalidPinFormat() {
        return new WalletException("PIN003");
    }

    public static WalletException incorrectPin(Object attemptsRemaining) {
        return new WalletException("PIN004", attemptsRemaining);
    }

    public static WalletException pinLocked(Object minutesRemaining) {
        return new WalletException("PIN005", minutesRemaining);
    }

    public static WalletException pinSameAsCurrent() {
        return new WalletException("PIN006");
    }

    public static WalletException pinMismatch() {
        return new WalletException("PIN007");
    }

    // ----- Roles and permissions -----
    public static WalletException superAdminRoleFixed() {
        return new WalletException("ROL001");
    }

    public static WalletException permissionNotFound(Object code) {
        return new WalletException("ROL002", code);
    }

    // ----- Admin accounts -----
    public static WalletException superAdminRoleNotAllowed() {
        return new WalletException("ADM001");
    }

    public static WalletException adminNotFound(Object identifier) {
        return new WalletException("ADM002", identifier);
    }

    public static WalletException cannotResetOwnPassword() {
        return new WalletException("ADM003");
    }

    // ----- General -----
    public static WalletException noPermission() {
        return new WalletException("GEN003");
    }
}