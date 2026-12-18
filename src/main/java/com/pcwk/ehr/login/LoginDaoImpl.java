package com.pcwk.ehr.login;

import java.util.HashMap;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LoginDaoImpl implements LoginDao {
    private static final String NAMESPACE = "com.pcwk.ehr.";
    private final SqlSessionTemplate sql;

    public LoginDaoImpl(SqlSessionTemplate sql) {
        this.sql = sql;
    }

    @Override
    public LoginVO findForLogin(String userId) {
        return sql.selectOne(NAMESPACE + "findForLogin", userId);
    }

    @Override
    public int upgradePassword(String userId, String previous, String replacement) {
        Map<String, String> values = new HashMap<>();
        values.put("userId", userId);
        values.put("previous", previous);
        values.put("replacement", replacement);
        return sql.update(NAMESPACE + "upgradePassword", values);
    }

    @Override
    public int deleteUserData(String userId) {
        sql.delete(NAMESPACE + "deleteUserUrl", userId);
        sql.delete(NAMESPACE + "deleteUserResult", userId);
        return sql.delete(NAMESPACE + "deleteUserAccount", userId);
    }
}
