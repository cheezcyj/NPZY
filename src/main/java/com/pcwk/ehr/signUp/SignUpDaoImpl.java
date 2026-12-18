package com.pcwk.ehr.signUp;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

import com.pcwk.ehr.login.PasswordHash;

@Repository
public class SignUpDaoImpl implements SignUpDao {
    private static final String NAMESPACE = "com.pcwk.ehr.signup.";
    private final SqlSessionTemplate sql;

    public SignUpDaoImpl(SqlSessionTemplate sql) {
        this.sql = sql;
    }

    @Override
    public int add(SignUpVO user) {
        if (!PasswordHash.isEncoded(user.getPassword())) {
            throw new IllegalArgumentException("Expected encoded password");
        }
        return sql.insert(NAMESPACE + "add", user);
    }

    @Override
    public int idCheck(String userId) {
        return sql.selectOne(NAMESPACE + "idCheck", userId);
    }
}
