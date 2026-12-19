package com.mongodb.client;

import groovy.sql.Sql;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

public interface SqlConnection {
    Logger _LOGGER = LoggerFactory.getLogger(SqlConnection.class);

    Connection newConnection() throws SQLException;
    Connection session() throws SQLException;

    default <T> T withDatabase(String nm, Callable<T> c){
        String old = DatabaseStack.set(nm);
        try {
            return c.call();
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }finally {
            DatabaseStack.set(old);
        }
    }

    default <T> T groovySql( Function<Sql, T> closure)throws SQLException{
        return groovySql(true, null, closure);
    }

    default <T> T groovySql(boolean transaction, Consumer<Connection> cleanup,Function<Sql, T> closure)throws SQLException{
        return session(transaction, cleanup, new Function<Connection, T>() {
            @Override
            public T apply(Connection connection) {
                Sql s = new Sql(connection);
                try {
                    return closure.apply(s);
                }finally {
                    try {
                        Field f = s.getClass().getDeclaredField("useConnection");
                        f.setAccessible(true);
                        f.set(s, null);
                    }catch (Exception exc){
                        _LOGGER.error(exc.getMessage(), exc);
                    }finally {
                        s.close();
                    }
                }
            }
        });
    }

    default <T> T session( Function<Connection, T> closure)throws SQLException{
        return session(true, null, closure);
    }

    /** @param transaction ci sa roby setAutoCommit(false) + commit/rollback */
    default <T> T session(boolean transaction, Consumer<Connection> cleanup, Function<Connection, T> closure) throws SQLException{
        Connection ses = transaction ? session() : null;
        if(ses != null){
            return closure.apply(ses);
        }else{
            Connection con = newConnection();
            T ret;
            try{
                if(transaction) {
                    con.setAutoCommit(false);
                }
                ret = closure.apply(con);
                if(transaction) {
                    con.commit();
                }
            }catch (Exception e){
                if(transaction) {
                    try {
                        con.rollback();
                    }catch (Exception ex){
                        _LOGGER.error(ex.getMessage(), ex);
                    }
                }
                throw e;
            }finally {
                try {
                    if (cleanup != null) {
                        try {
                            cleanup.accept(con);
                        }catch (Exception ex){
                            _LOGGER.error(ex.getMessage(), ex);
                        }
                    }
                }finally {
                    try {
                        con.close();
                    }catch (Exception ex){
                        _LOGGER.error(ex.getMessage(), ex);
                    }
                }
            }
            return ret;
        }
    }

}
