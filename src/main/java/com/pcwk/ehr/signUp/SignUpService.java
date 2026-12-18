package com.pcwk.ehr.signUp;

import java.sql.SQLException;

public interface SignUpService {
    int add(SignUpVO user) throws SQLException;

    int idCheck(String userId) throws SQLException;
}
