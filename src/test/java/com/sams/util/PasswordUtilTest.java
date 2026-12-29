package com.sams.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void hashAndVerifyPassword() {
        String hash = PasswordUtil.hashPassword("secret123");
        assertTrue(PasswordUtil.isHashed(hash));
        assertTrue(PasswordUtil.verifyPassword("secret123", hash));
        assertFalse(PasswordUtil.verifyPassword("wrongPassword", hash));
    }

    @Test
    void verifyLegacyPlainTextPassword() {
        assertFalse(PasswordUtil.isHashed("pass123"));
        assertTrue(PasswordUtil.verifyPassword("pass123", "pass123"));
        assertFalse(PasswordUtil.verifyPassword("other", "pass123"));
    }

    @Test
    void hashBlankPasswordThrows() {
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword("   "));
        assertThrows(IllegalArgumentException.class, () -> PasswordUtil.hashPassword(null));
    }
}
