package com.gratex.bl.database;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.function.Function;


public class SqlUtils {

    public static <T> T prepareStatement(Connection conn, String sql, Function<PreparedStatement, T> action) throws Exception {
        try(PreparedStatement ps = conn.prepareStatement(sql)){
            T result = action.apply(ps);
            return result;
        }
    }

}
