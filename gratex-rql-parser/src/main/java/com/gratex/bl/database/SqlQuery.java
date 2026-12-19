package com.gratex.bl.database;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Getter
@Setter
public class SqlQuery {

    public static final Logger logger = LoggerFactory.getLogger(SqlQuery.class);

    final String sql;
    final Map<String, Mapping> map = new HashMap<>(0);
    final Map<String, Object> params = new HashMap<>();

    private String alias;
    private String with;
    private Object filter;
    private Function readMapper;

    public SqlQuery(String sql) {
        this(sql, "");
    }

    public SqlQuery(String sql, String alias) {
        this.sql = sql;
        this.alias = alias == null ? "" : alias;
    }

    public static SqlQuery sqlQuery(String s) {
        return new SqlQuery(s);
    }

    public SqlQuery map(String nm, PathInfo.Type tpe) {
        map.put(nm, new Mapping(tpe));
        return this;
    }

    public SqlQuery params(Map<String, ?> params) {
        for (Map.Entry<String, Object> e : ((Map<String, Object>) params).entrySet()) {
            param(e.getKey(), e.getValue());
        }
        return this;
    }

    public SqlQuery param(String nm, Object v) {
        if (v instanceof Collection<?>) {
            Collection c = (Collection) v;
            int i = 0;
            for (Object x : c) {
                this.params.put(nm + "_" + i, x);
                i++;
            }
        } else {
            this.params.put(nm, v);
        }
        return this;
    }

    @Getter
    @RequiredArgsConstructor
    public static class Mapping {

        private final PathInfo.Type tpe;
    }
}
