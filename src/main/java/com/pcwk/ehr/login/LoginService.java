package com.pcwk.ehr.login;

import java.sql.SQLException;

public interface LoginService {
    /** 인증 성공 시 사용자 정보를 채운다. 10: 아이디 없음, 20: 비밀번호 오류, 30: 성공. */
    int doLogin(LoginVO user) throws SQLException;

    int deleteUserData(String userId) throws SQLException;
}
