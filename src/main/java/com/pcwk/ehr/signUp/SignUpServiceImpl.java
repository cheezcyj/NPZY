package com.pcwk.ehr.signUp;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.pcwk.ehr.login.PasswordHash;

@Service
public class SignUpServiceImpl implements SignUpService {
    private final SignUpDao dao;

    public SignUpServiceImpl(SignUpDao dao) {
        this.dao = dao;
    }

    @Override
    public int add(SignUpVO user) throws SQLException {
        String raw = user.getPassword();
        user.setPassword(null);
        if (!validId(user.getId()) || raw == null || raw.length() < 4 || raw.length() > 20
                || user.getNickname() == null || user.getNickname().trim().isEmpty() || user.getNickname().length() > 15
                || !("M".equals(user.getGender()) || "F".equals(user.getGender()))
                || user.getAni() < 1 || user.getAni() > 12 || user.getMbti() < 1 || user.getMbti() > 16) {
            return 0;
        }
        // 요청 객체에 저장된 원문을 SQL 파라미터로 전달하지 않는다.
        SignUpVO account = new SignUpVO(user.getId(), PasswordHash.hash(raw), user.getNickname(),
                user.getAni(), user.getMbti(), user.getGender());
        return dao.add(account);
    }

    @Override
    public int idCheck(String userId) throws SQLException {
        return validId(userId) ? dao.idCheck(userId) : -1;
    }

    private static boolean validId(String id) {
        return id != null && !id.trim().isEmpty() && id.length() <= 15
                && id.getBytes(StandardCharsets.UTF_8).length <= 20
                && !id.matches(".*[ㄱ-ㅎㅏ-ㅣ가-힣A-Z!@#$%^&*()].*");
    }
}
