package com.gratex.bl.database;

import java.util.List;

public class SqlWhere {

    private final String sql;
    private final List<Object> params;

    public SqlWhere(String sql, List<Object> params) {
        this.sql = sql;
        this.params = params;
    }

    public String getSql() {
        return sql;
    }

    public List<Object> getParams() {
        return params;
    }
}
