package com.example.canteenapp;

import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing with PBKDF2. The encoded value contains the algorithm,
 * iteration count, salt, and derived key, so hashes remain verifiable when
 * parameters change in a future database version.
 */
public final class PasswordUtils {

    private static final String PREFIX = "pbkdf2";
    private static final int ITERATIONS = 120_000;
    private static final int KEY_LENGTH_BITS = 256;
    private static final int SALT_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtils() {
    }

    public static String hash(String password) {
        if (password == null) {
            throw new IllegalArgumentException("Password must not be null");
        }
        String algorithm = availableAlgorithm();
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password.toCharArray(), salt, ITERATIONS, algorithm);
        return PREFIX + "$" + tagFor(algorithm) + "$" + ITERATIONS + "$"
                + toHex(salt) + "$" + toHex(derived);
    }

    public static boolean verify(String password, String encoded) {
        if (password == null || encoded == null) {
            return false;
        }
        String[] parts = encoded.split("\\$");
        if (parts.length != 5 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            String algorithm = algorithmForTag(parts[1]);
            int iterations = Integer.parseInt(parts[2]);
            if (iterations < 1 || iterations > 1_000_000) {
                return false;
            }
            byte[] salt = fromHex(parts[3]);
            byte[] expected = fromHex(parts[4]);
            byte[] actual = derive(password.toCharArray(), salt, iterations, algorithm);
            return MessageDigest.isEqual(expected, actual);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations,
                                 String algorithm) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS);
        try {
            return SecretKeyFactory.getInstance(algorithm)
                    .generateSecret(spec)
                    .getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    private static String availableAlgorithm() {
        try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return "PBKDF2WithHmacSHA256";
        } catch (Exception ignored) {
            return "PBKDF2WithHmacSHA1";
        }
    }

    private static String tagFor(String algorithm) {
        return algorithm.endsWith("SHA256") ? "sha256" : "sha1";
    }

    private static String algorithmForTag(String tag) {
        if ("sha256".equals(tag)) {
            return "PBKDF2WithHmacSHA256";
        }
        if ("sha1".equals(tag)) {
            return "PBKDF2WithHmacSHA1";
        }
        throw new IllegalArgumentException("Unknown hash algorithm");
    }

    private static String toHex(byte[] bytes) {
        char[] alphabet = "0123456789abcdef".toCharArray();
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(alphabet[(b >> 4) & 0x0f]);
            sb.append(alphabet[b & 0x0f]);
        }
        return sb.toString();
    }

    private static byte[] fromHex(String hex) {
        if (hex == null || (hex.length() & 1) != 0) {
            throw new IllegalArgumentException("Invalid hex value");
        }
        byte[] result = new byte[hex.length() / 2];
        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            if (high < 0 || low < 0) {
                throw new IllegalArgumentException("Invalid hex value");
            }
            result[i] = (byte) ((high << 4) | low);
        }
        return result;
    }
}
