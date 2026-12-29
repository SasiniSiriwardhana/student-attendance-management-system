package com.sams.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void blankChecksHandleNullAndWhitespace() {
        assertTrue(ValidationUtil.isBlank(null));
        assertTrue(ValidationUtil.isBlank(""));
        assertTrue(ValidationUtil.isBlank("   \t  "));
        assertFalse(ValidationUtil.isBlank("SAMS"));
    }

    @Test
    void emailValidationAllowsOptionalEmptyAndRejectsMalformed() {
        assertTrue(ValidationUtil.isValidEmail(""));
        assertTrue(ValidationUtil.isValidEmail(null));
        assertTrue(ValidationUtil.isValidEmail("student@university.ac.lk"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("user@domain"));
    }

    @Test
    void phoneValidationAllowsOptionalEmptyAndValidFormats() {
        assertTrue(ValidationUtil.isValidPhone(""));
        assertTrue(ValidationUtil.isValidPhone("+94 77 123 4567"));
        assertTrue(ValidationUtil.isValidPhone("0779876541"));
        assertFalse(ValidationUtil.isValidPhone("abc123"));
        assertFalse(ValidationUtil.isValidPhone("123"));
    }

    @Test
    void parseTimeSupportsSingleAndDoubleDigitHours() {
        assertEquals(LocalTime.of(9, 0), ValidationUtil.parseTime("09:00"));
        assertEquals(LocalTime.of(9, 30), ValidationUtil.parseTime("9:30"));
        assertThrows(DateTimeParseException.class, () -> ValidationUtil.parseTime("25:00"));
        assertThrows(DateTimeParseException.class, () -> ValidationUtil.parseTime(""));
    }

    @Test
    void dateRangeValidationChecksChronologicalOrder() {
        LocalDate start = LocalDate.of(2026, 10, 1);
        LocalDate end = LocalDate.of(2026, 12, 29);
        assertTrue(ValidationUtil.isValidDateRange(null, end));
        assertTrue(ValidationUtil.isValidDateRange(start, null));
        assertTrue(ValidationUtil.isValidDateRange(start, start));
        assertTrue(ValidationUtil.isValidDateRange(start, end));
        assertFalse(ValidationUtil.isValidDateRange(end, start));
    }
}
