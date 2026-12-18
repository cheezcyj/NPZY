package com.pcwk.ehr.admin;

import com.pcwk.ehr.login.PasswordHash;
import java.util.HashMap;
import java.util.Map;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAuthService {
    private static final String NS = "com.pcwk.ehr.admin.auth.";
    private final SqlSessionTemplate sql;
    private final String dummy = PasswordHash.hash(java.util.UUID.randomUUID().toString());

    public AdminAuthService(SqlSessionTemplate sql) { this.sql = sql; }

    public boolean validAdmin(String id, Long version) {
        return id != null && version != null && version.equals(sql.selectOne(NS + "version", id));
    }

    public boolean validMember(String id, Long version) {
        return id != null && version != null && version.equals(sql.selectOne(NS + "memberVersion", id));
    }

    @Transactional
    public Long login(String id, String password) {
        if (id == null || id.length() > 32 || password == null || password.length() > 128) return null;
        Map<String,Object> row = sql.selectOne(NS + "lockLogin", id);
        if (row == null) {
            PasswordHash.matches(password, dummy);
            return null;
        }
        String digest = (String) row.get("digest");
        if (!PasswordHash.isEncoded(digest) || !PasswordHash.matches(password, digest)) {
            sql.update(NS + "failure", id);
            return null;
        }
        sql.update(NS + "success", id);
        return ((Number)row.get("version")).longValue();
    }

    @Transactional
    public boolean change(String id, Long version, String current, String replacement) {
        Long verified = login(id, current);
        if (verified == null || !verified.equals(version)) return false;
        Map<String,Object> values = new HashMap<>();
        values.put("id", id);
        values.put("version", version);
        values.put("digest", PasswordHash.hash(replacement));
        return sql.update(NS + "change", values) == 1;
    }
}
