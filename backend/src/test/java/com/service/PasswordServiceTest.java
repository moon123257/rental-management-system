package com.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordServiceTest {
    private final PasswordService passwordService = new PasswordService();

    @Test
    void supportsLegacyPlainPasswordAndBcryptUpgrade() {
        assertTrue(passwordService.matches("123456", "123456"));
        assertTrue(passwordService.needsUpgrade("123456"));

        String encoded = passwordService.encode("123456");
        assertTrue(passwordService.matches("123456", encoded));
        assertFalse(passwordService.matches("wrong", encoded));
        assertFalse(passwordService.needsUpgrade(encoded));
    }
}
