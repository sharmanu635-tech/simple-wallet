package com.as.simplewallet.util;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Properties;

public class MessageUtil {

    private static final Properties ERROR_EN = new Properties();
    private static final Properties ERROR_NE = new Properties();
    private static final Properties SUCCESS_EN = new Properties();
    private static final Properties SUCCESS_NE = new Properties();

    static {
        loadProperties(ERROR_EN, "error_en.properties");
        loadProperties(ERROR_NE, "error_ne.properties");
        loadProperties(SUCCESS_EN, "success_en.properties");
        loadProperties(SUCCESS_NE, "success_ne.properties");
    }

    private MessageUtil() {
    }

    private static void loadProperties(Properties properties, String fileName) {
        try (InputStream inputStream = MessageUtil.class.getClassLoader().getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new RuntimeException("Could not find " + fileName + " on classpath");
            }
            try (InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load " + fileName, e);
        }
    }

    private static boolean isNepali() {
        return "ne".equalsIgnoreCase(LocaleContextHolder.getLocale().getLanguage());
    }

    private static Properties currentErrorMessages() {
        return isNepali() ? ERROR_NE : ERROR_EN;
    }

    private static Properties currentSuccessMessages() {
        return isNepali() ? SUCCESS_NE : SUCCESS_EN;
    }

    public static String getSuccessMessage(String code) {
        return currentSuccessMessages().getProperty(code, code);
    }

    public static String getErrorMessage(String code, Object... args) {
        String rawLine = currentErrorMessages().getProperty(code);
        if (rawLine == null) {
            return code;
        }
        String messageTemplate = rawLine.substring(rawLine.indexOf(':') + 1).trim();
        return MessageFormat.format(messageTemplate, args);
    }

    public static HttpStatus getErrorStatus(String code) {
        String rawLine = currentErrorMessages().getProperty(code);
        if (rawLine == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        String statusPart = rawLine.substring(0, rawLine.indexOf(':'));
        return HttpStatus.valueOf(Integer.parseInt(statusPart.trim()));
    }
}