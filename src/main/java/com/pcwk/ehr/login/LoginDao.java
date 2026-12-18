package com.pcwk.ehr.login;

import java.sql.SQLException;

public interface LoginDao {
    LoginVO findForLogin(String userId) throws SQLException;

    int upgradePassword(String userId, String previous, String replacement) throws SQLException;

    int deleteUserData(String userId) throws SQLException;
}
