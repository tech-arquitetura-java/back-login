package com.inpro.users.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordHashUtilTest {

    private PasswordHashUtil passwordHashUtil;

    @BeforeEach
    void setUp() {
        passwordHashUtil = new PasswordHashUtil(new BCryptPasswordEncoder());
    }

    @Test
    void shouldHashPasswordWithoutKeepingPlainText() {
        String passwordHash = passwordHashUtil.hash("Password@123");

        assertNotEquals("Password@123", passwordHash);
        assertTrue(passwordHash.startsWith("$2"));
    }

    @Test
    void shouldMatchRawPasswordWithStoredHash() {
        String passwordHash = passwordHashUtil.hash("Password@123");

        assertTrue(passwordHashUtil.matches("Password@123", passwordHash));
    }

    @Test
    void shouldRejectDifferentRawPassword() {
        String passwordHash = passwordHashUtil.hash("Password@123");

        assertFalse(passwordHashUtil.matches("Wrong@123", passwordHash));
    }
}
