package com.pcwk.ehr.login;

import java.sql.SQLException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginServiceImpl implements LoginService {
    private final LoginDao loginDao;

    public LoginServiceImpl(LoginDao loginDao) {
        this.loginDao = loginDao;
    }

    @Override
    public int doLogin(LoginVO user) throws SQLException {
        String raw = user.getPasswd();
        user.setPasswd(null);
        LoginVO profile = loginDao.findForLogin(user.getUserId());
        if (profile == null) {
            return 10;
        }

        String stored = profile.getPasswd();
        profile.setPasswd(null);
        if (!PasswordHash.matches(raw, stored)) {
            return 20;
        }

        // 동시에 변경된 비밀번호를 덮어쓰거나 이전 값으로 인증하지 않는다.
        if (PasswordHash.isLegacy(stored)
                && loginDao.upgradePassword(profile.getUserId(), stored, PasswordHash.hash(raw)) != 1) {
            return 20;
        }

        user.setUserId(profile.getUserId());
        user.setNickName(profile.getNickName());
        user.setMbti(profile.getMbti());
        user.setAni(profile.getAni());
        user.setSessionVersion(profile.getSessionVersion());
        return 30;
    }

    @Override
    @Transactional(rollbackFor = SQLException.class)
    public int deleteUserData(String userId) throws SQLException {
        return loginDao.deleteUserData(userId);
    }
}
