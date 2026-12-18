package com.pcwk.ehr.result;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ResultDaoImpl implements ResultDao {
    private static final String NS = "com.pcwk.ehr.result.";
    private final SqlSessionTemplate sql;

    public ResultDaoImpl(SqlSessionTemplate sql) { this.sql = sql; }

    public ResultVO lockProfile(String id) { return sql.selectOne(NS + "lockProfile", id); }
    public ResultVO guestProfile(ResultVO input) { return sql.selectOne(NS + "guestProfile", input); }
    public ResultVO findSaved(ResultVO key) { return sql.selectOne(NS + "findSaved", key); }
    public List<FortuneLine> dailyLines(ResultVO profile) { return sql.selectList(NS + "getLuck", profile); }
    public List<FortuneLine> savedLines(long historyId) { return sql.selectList(NS + "savedLines", historyId); }

    public void save(ResultVO reading) {
        if (sql.insert(NS + "saveHistory", reading) != 1) {
            throw new IllegalStateException("Could not create a daily reading");
        }
        for (FortuneLine line : reading.getLines()) {
            Map<String, Object> row = new HashMap<>();
            row.put("historyId", reading.getHistoryId());
            row.put("line", line);
            if (sql.insert(NS + "saveLine", row) != 1) {
                throw new IllegalStateException("Could not save a reading category");
            }
        }
    }
}
