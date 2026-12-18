package com.pcwk.ehr.login;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Versioned ACCOUNT_TB.PASSWORD codec shared by sign-up, login and migration. */
public final class PasswordHash {
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BYTES = 32;
    private static final String PREFIX = "$npzy$";
    private static final String V1 = PREFIX + "1$pbkdf2-sha256$" + ITERATIONS + "$";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();

    private PasswordHash() {}

    public static String hash(String raw) {
        if (raw == null || raw.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        byte[] key = derive(raw, salt);
        try {
            return V1 + ENCODER.encodeToString(salt) + "$" + ENCODER.encodeToString(key);
        } finally {
            Arrays.fill(key, (byte) 0);
        }
    }

    public static boolean isEncoded(String stored) {
        return parse(stored) != null;
    }

    public static boolean isLegacy(String stored) {
        // Never accept a corrupt or unknown version as a plaintext credential.
        return stored != null && !stored.isEmpty() && !stored.startsWith(PREFIX);
    }

    public static boolean matches(String raw, String stored) {
        if (raw == null || raw.isEmpty()) {
            return false;
        }
        if (isLegacy(stored)) {
            byte[] expected = stored.getBytes(StandardCharsets.UTF_8);
            byte[] actual = raw.getBytes(StandardCharsets.UTF_8);
            try {
                return MessageDigest.isEqual(expected, actual);
            } finally {
                Arrays.fill(expected, (byte) 0);
                Arrays.fill(actual, (byte) 0);
            }
        }
        byte[][] fields = parse(stored);
        if (fields == null) {
            return false;
        }
        byte[] actual = derive(raw, fields[0]);
        try {
            return MessageDigest.isEqual(fields[1], actual);
        } finally {
            Arrays.fill(actual, (byte) 0);
        }
    }

    private static byte[][] parse(String stored) {
        // Only known parameters can reach the expensive KDF.
        if (stored == null || !stored.startsWith(V1) || stored.length() != V1.length() + 22 + 1 + 43) {
            return null;
        }
        int separator = V1.length() + 22;
        if (stored.charAt(separator) != '$') {
            return null;
        }
        String salt = stored.substring(V1.length(), separator);
        String digest = stored.substring(separator + 1);
        try {
            byte[] saltBytes = Base64.getUrlDecoder().decode(salt);
            byte[] key = Base64.getUrlDecoder().decode(digest);
            if (!ENCODER.encodeToString(saltBytes).equals(salt) || !ENCODER.encodeToString(key).equals(digest)) {
                return null;
            }
            return new byte[][] { saltBytes, key };
        } catch (IllegalArgumentException invalidBase64) {
            return null;
        }
    }

    private static byte[] derive(String raw, byte[] salt) {
        char[] chars = raw.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(chars, salt, ITERATIONS, KEY_BYTES * 8);
        Arrays.fill(chars, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2WithHmacSHA256 unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }
}
