package com.as.simplewallet.util;

import com.as.simplewallet.exception.WalletException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MoneyUtil {

    private MoneyUtil() {
    }

    // checks the amount rules
    public static BigDecimal normalize(BigDecimal amount) throws WalletException {
        if (amount == null || amount.signum() <= 0) {
            throw GenericExceptions.amountMustBePositive();
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw GenericExceptions.tooManyDecimalPlaces();
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    // a blank note becomes null
    public static String cleanRemarks(String remarks) {
        if (remarks == null || remarks.isBlank()) {
            return null;
        }
        return remarks.trim();
    }
}