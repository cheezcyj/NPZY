package com.pcwk.ehr.share;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShareServiceImpl implements ShareService {
    private final ShareDao dao;
    private static final SecureRandom RANDOM = new SecureRandom();

    public ShareServiceImpl(ShareDao dao) { this.dao = dao; }

    public ShareVO findOwned(String member, Long historyId) {
        return dao.findOwned(new ShareVO(member, historyId));
    }

    @Transactional
    public String create(String member, long historyId) {
        ShareVO key = new ShareVO(member, historyId);
        if (!dao.lockOwned(key)) return null;
        ShareVO current = dao.findOwned(key);
        if (current == null || current.getTokenHash() != null) return null;
        dao.remove(key); // Only an expired link can remain here.
        String token = randomToken();
        key.setTokenHash(digest(token));
        dao.create(key);
        return token;
    }

    @Transactional
    public void revoke(String member, long historyId) {
        ShareVO key = new ShareVO(member, historyId);
        if (dao.lockOwned(key)) dao.remove(key);
    }

    public ShareVO shared(String token) {
        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) return null;
        return dao.shared(digest(token));
    }

    static String randomToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String digest(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            StringBuilder hex = new StringBuilder(64);
            for (byte b : hash) hex.append(String.format("%02x", b & 255));
            return hex.toString();
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }
}
