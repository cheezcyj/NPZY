package com.pcwk.ehr.admin;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Service;

@Service
public class AdminStatsService {
    private static final Logger LOG = LogManager.getLogger(AdminStatsService.class);
    private static final String NS = "com.pcwk.ehr.admin.stats.";
    private final SqlSessionTemplate sql;

    public AdminStatsService(SqlSessionTemplate sql) {
        this.sql = sql;
    }

    public Map<String, Object> summary() {
        return sql.selectOne(NS + "summary");
    }

    public List<Map<String, Object>> daily(int days) {
        if (days <= 0) return Collections.emptyList();
        return sql.selectList(NS + "daily", Collections.singletonMap("days", days));
    }

    public List<Map<String, Object>> mbti() {
        return sql.selectList(NS + "mbti");
    }

    public List<Map<String, Object>> animals() {
        return sql.selectList(NS + "animals");
    }

    public List<Map<String, Object>> categories() {
        return sql.selectList(NS + "categories");
    }

    /** Called after the reading succeeds, outside the transaction that saves it. */
    public void recordView(String date, boolean guest) {
        Map<String, Object> counts = new HashMap<>();
        counts.put("date", date);
        counts.put("guest", guest ? 1 : 0);
        try {
            sql.update(NS + "recordView", counts);
        } catch (RuntimeException failure) {
            // Statistics are best-effort. Never include request details or SQL in logs.
            LOG.warn("운세 조회수 집계 실패 ({})", failure.getClass().getSimpleName());
        }
    }
}
