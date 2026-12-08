package com.example.canteenapp;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class PasswordUtilsTest {

    @Test
    public void hashAndVerifyRoundTrip() {
        String hash = PasswordUtils.hash("secret123");
        assertTrue(hash.startsWith("pbkdf2$"));
        assertTrue(PasswordUtils.verify("secret123", hash));
        assertFalse(PasswordUtils.verify("wrong-password", hash));
    }

    @Test
    public void eachHashUsesAUniqueSalt() {
        String first = PasswordUtils.hash("same-password");
        String second = PasswordUtils.hash("same-password");
        assertNotEquals(first, second);
        assertTrue(PasswordUtils.verify("same-password", first));
        assertTrue(PasswordUtils.verify("same-password", second));
    }

    @Test
    public void rejectsMalformedEncodedValues() {
        assertFalse(PasswordUtils.verify("secret123", null));
        assertFalse(PasswordUtils.verify("secret123", "not-a-hash"));
        assertFalse(PasswordUtils.verify("secret123", "pbkdf2$sha256$0$00$00"));
        assertFalse(PasswordUtils.verify("secret123", "pbkdf2$unknown$1000$00$00"));
    }
}
