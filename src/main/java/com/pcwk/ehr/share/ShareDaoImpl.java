package com.pcwk.ehr.share;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ShareDaoImpl implements ShareDao {
    private static final String NS = "com.pcwk.ehr.share.";
    private final SqlSessionTemplate sql;

    public ShareDaoImpl(SqlSessionTemplate sql) { this.sql = sql; }

    public ShareVO findOwned(ShareVO key) { return sql.selectOne(NS + "findOwned", key); }
    public boolean lockOwned(ShareVO key) { return sql.selectOne(NS + "lockOwned", key) != null; }
    public void remove(ShareVO key) { sql.delete(NS + "remove", key); }
    public void create(ShareVO key) {
        if (sql.insert(NS + "create", key) != 1) throw new IllegalStateException("Share could not be created");
    }
    public ShareVO shared(String tokenHash) { return sql.selectOne(NS + "shared", tokenHash); }
}
