package com.company.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {

    @Test
    void correctPasswordVerifies() {
        assertTrue(PasswordHasher.verify("s3cret", PasswordHasher.hash("s3cret")));
    }

    @Test
    void wrongPasswordIsRejected() {
        assertFalse(PasswordHasher.verify("other", PasswordHasher.hash("s3cret")));
    }

    @Test
    void samePasswordGetsDifferentSalts() {
        assertNotEquals(PasswordHasher.hash("s3cret"), PasswordHasher.hash("s3cret"));
    }

    @Test
    void malformedStoredValuesAreRejected() {
        assertFalse(PasswordHasher.verify("x", null));
        assertFalse(PasswordHasher.verify("x", "plain text"));
        assertFalse(PasswordHasher.verify("x", "pbkdf2$abc$def$ghi"));
    }
}
