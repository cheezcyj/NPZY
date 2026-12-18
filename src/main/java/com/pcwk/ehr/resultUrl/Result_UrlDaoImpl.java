package com.pcwk.ehr.resultUrl;

import java.util.List;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class Result_UrlDaoImpl implements Result_UrlDao {
    private final SqlSessionTemplate sql;

    public Result_UrlDaoImpl(SqlSessionTemplate sql) { this.sql = sql; }

    @Override
    public List<Result_UrlVO> resultSelect(Result_UrlVO search) {
        return sql.selectList("com.pcwk.ehr.resultSelect", search);
    }
}
