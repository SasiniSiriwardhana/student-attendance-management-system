package com.sams.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+]?[0-9\\s\\-()]{7,20}$");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    private ValidationUtil() {}

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return isBlank(email) || EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return isBlank(phone) || PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static LocalTime parseTime(String value) {
        if (isBlank(value)) {
            throw new DateTimeParseException("Time value is blank", "", 0);
        }
        return LocalTime.parse(value.trim(), TIME_FORMATTER);
    }

    public static boolean isValidDateRange(LocalDate fromDate, LocalDate toDate) {
        return fromDate == null || toDate == null || !fromDate.isAfter(toDate);
    }
}
