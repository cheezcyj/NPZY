package com.pcwk.ehr.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminMembersDao {
    private static final String NS = "com.pcwk.ehr.admin.members.";
    private final SqlSessionTemplate sql;

    public AdminMembersDao(SqlSessionTemplate sql) {
        this.sql = sql;
    }

    private Map<String, Object> filters(String query, String status) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("query", query);
        parameters.put("status", status);
        return parameters;
    }

    public long count(String query, String status) {
        return sql.selectOne(NS + "count", filters(query, status));
    }

    public List<AdminMembersRow> list(String query, String status, long offset, int size) {
        Map<String, Object> parameters = filters(query, status);
        parameters.put("firstRow", offset + 1);
        parameters.put("lastRow", offset + size);
        return sql.selectList(NS + "list", parameters);
    }

    public AdminMembersRow find(String id) {
        return sql.selectOne(NS + "find", id);
    }

    public List<String> recentDates(String id) {
        return sql.selectList(NS + "recentDates", id);
    }

    public boolean changeStatus(String id, String target, long version) {
        Map<String, Object> change = new HashMap<>();
        change.put("id", id);
        change.put("target", target);
        change.put("version", version);
        return sql.update(NS + "changeStatus", change) == 1;
    }
}
