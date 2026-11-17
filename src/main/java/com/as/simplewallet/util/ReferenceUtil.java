package com.as.simplewallet.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReferenceUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private ReferenceUtil() {
    }

    public static String generate() {
        StringBuilder reference = new StringBuilder("WLT")
                .append(LocalDateTime.now().format(FORMAT));
        for (int i = 0; i < 5; i++) {
            reference.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return reference.toString();
    }
}