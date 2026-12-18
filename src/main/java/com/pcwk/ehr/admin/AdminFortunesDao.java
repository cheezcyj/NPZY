package com.pcwk.ehr.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminFortunesDao {
    private static final String NS = "com.pcwk.ehr.admin.fortunes.";
    private final SqlSessionTemplate sql;

    public AdminFortunesDao(SqlSessionTemplate sql) {
        this.sql = sql;
    }

    private Map<String, Object> filter(String query, Integer type) {
        Map<String, Object> params = new HashMap<>();
        params.put("query", query);
        params.put("type", type);
        return params;
    }

    public long count(String query, Integer type) {
        return sql.selectOne(NS + "count", filter(query, type));
    }

    public List<AdminFortunesRow> list(String query, Integer type, long offset, int size) {
        Map<String, Object> params = filter(query, type);
        params.put("firstRow", offset + 1);
        params.put("lastRow", offset + size);
        return sql.selectList(NS + "list", params);
    }

    public AdminFortunesRow find(long seq) {
        return sql.selectOne(NS + "find", seq);
    }

    public void lockWrites() {
        sql.update(NS + "lockWrites");
    }

    public List<String> otherReadings(AdminFortunesRow row) {
        return sql.selectList(NS + "otherReadings", row);
    }

    public int insert(AdminFortunesRow row) {
        return sql.insert(NS + "insert", row);
    }

    public int update(AdminFortunesRow row) {
        return sql.update(NS + "update", row);
    }
}
