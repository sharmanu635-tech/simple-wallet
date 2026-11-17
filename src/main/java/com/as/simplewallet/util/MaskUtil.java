package com.as.simplewallet.util;

public class MaskUtil {

    private MaskUtil() {
    }

    // 9812345610 becomes 98******10
    public static String mobile(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.length() < 5) {
            return mobileNumber;
        }
        int length = mobileNumber.length();
        return mobileNumber.substring(0, 2)
                + "*".repeat(length - 4)
                + mobileNumber.substring(length - 2);
    }

    // 1234567890123 becomes *********0123 (only the last 4 digits are shown)
    public static String account(String accountNumber) {
        if (accountNumber == null || accountNumber.isEmpty()) {
            return accountNumber;
        }
        int length = accountNumber.length();
        if (length <= 4) {
            return "*".repeat(length);
        }
        return "*".repeat(length - 4) + accountNumber.substring(length - 4);
    }
}