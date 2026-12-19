package com.mongodb.client;

import com.gratex.bl.database.*;
import com.mongodb.client.model.CreateCollectionOptions;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringWriter;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public class MongoDatabase implements SqlConnection, ModelCollection<MongoCollection<Document> >, TransactionSupport {
    private static final Logger logger = LoggerFactory.getLogger(MongoDatabase.class);

    final String database;
    final MongoClient mc;

    public MongoDatabase(MongoClient mc, String nm){
        TransactionSupportContext.registerTransactionSupport(this);

        this.mc = mc;
        database = nm;
    }

    @Override
    public String getVendor() {
        return "MSSQL";
    }

    public CodecRegistry getCodecRegistry(){
        return MongoClient.getDefaultCodecRegistry();
    }

    @Override
    public Connection newConnection() throws SQLException {
        return mc.newConnection();
    }

    @Override
    public String getSchema() {
        return database;
    }

    @Override
    public Connection session() {
        SqlTransaction t = holder.get();
        try {
            if (t != null && t.connection.isClosed()) {
                logger.warn("connection is closed", new Exception());
                t = null;
            }
            return t == null ? null : t.connection;
        } catch (SQLException ex) {
            throw new RuntimeException(ex.getMessage(), ex);
        }
    }

    private static final ThreadLocal<SqlTransaction> holder = new ThreadLocal<>();

    public void register(Consumer<Connection> c){
        SqlTransaction t = holder.get();
        if(t == null){
            throw new RuntimeException("Active transaction not found");
        }
        t.register(c);
    }

    @Override
    public void registerDropTempTable(String nm) {
        register(new Consumer<Connection>() {
            @Override
            public void accept(Connection connection) {
                try(PreparedStatement ps = connection.prepareStatement("DROP TABLE IF EXISTS "+nm)){
                    ps.executeUpdate();
                }catch (Exception exc){
                    throw new RuntimeException(exc.getMessage(), exc);
                }
            }
        });
    }

    @Override
    public void releaseContext(){
        SqlTransaction t = holder.get();
        try {
            if (t != null) {
                logger.warn("transaction was not closed", new Exception());
                SqlTransaction tt = t;
                while (tt != null){
                    try {
                        tt.destroy();
                        if (!tt.connection.isClosed()) tt.connection.close();
                    }catch (Exception exc){
                        logger.warn("connection was not closed", exc);
                    }
                    tt = tt.parent;
                }
            }
        }finally {
            holder.remove();
        }
    }

    static AtomicLong lastLog = new AtomicLong();

    static final class SqlTransaction implements Transaction{
        final SqlTransaction parent;
        Connection connection;
        final boolean commit;

        final MongoClient mc;
        final int level;

        final List<Consumer<Connection>> toClose = new ArrayList<>(0);

        public void register(Consumer<Connection> c){
            toClose.add(c);
        }

        public SqlTransaction(MongoClient mc, int level, SqlTransaction parent, Connection connection, boolean commit) {
            this.mc = mc;
            this.level = level;

            this.commit = commit;
            this.parent = parent;
            this.connection = connection;
        }

        @Override
        public Connection session() {
            return connection;
        }

        @Override
        public void commit() {
            if(!commit) return;
            try {
                connection.commit();
            } catch (SQLException e) {
                throw new RuntimeException(e.getMessage(), e);
            }
        }

        @Override
        public void rollback() {
            if(!commit) return;
            try {
                connection.rollback();
            } catch (SQLException e) {
                logger.error("Rollback failed", e);
            }
        }

        Exception exc = null;

        @Override
        public <T> T suspend(Callable<T> c) {
            commit();
            try {
                //destroy();
                connection.close();
                connection = null;

                if(parent == null){
                    return c.call();
                }else{
                    return parent.suspend(c);
                }

            }catch (Exception exc){
                throw new RuntimeException(exc.getMessage(), exc);
            }finally {
                try {
                    Connection conn = mc.newConnection();
                    conn.setAutoCommit(!commit);
                    conn.setTransactionIsolation(level == -1 ? Connection.TRANSACTION_READ_COMMITTED : level);
                    connection = conn;
                }catch (Exception exc){
                    this.exc = exc;

                    if(System.currentTimeMillis() - lastLog.get() > 5000){
                        lastLog.set(System.currentTimeMillis());

                        Map<Thread, StackTraceElement[]> el = Thread.getAllStackTraces();
                        for(Map.Entry<Thread, StackTraceElement[]> e : el.entrySet()){
                            StringWriter sw = new StringWriter();
                            sw.append(e.getKey().getName()+" "+e.getKey().getId()+"\n");
                            for(StackTraceElement se : e.getValue()) sw.append("  "+se.getClassName()+"."+se.getMethodName()+" "+se.getFileName()+":"+se.getLineNumber()+"\n");
                            sw.append("\n");

                            logger.error(sw.toString());
                        }
                    }

                }
            }
        }

        public void destroy(){
            for(Consumer<Connection> c : toClose){
                try {
                    c.accept(connection);
                } catch (Exception ex){
                    logger.error(ex.getMessage(), ex);
                }
            }
            toClose.clear();
        }

        @Override
        public void close() throws IOException {
            destroy();

            try {
                connection.close();
            } catch (SQLException ex){
                throw new RuntimeException(ex.getMessage(),ex);
            }finally {
                if(parent != null){
                    holder.set(parent);
                }else{
                    holder.remove();
                }
            }
        }
    }

    @Override
    public Transaction withScope(int level) {
        SqlTransaction act = holder.get();
        try {
            Connection c = mc.newConnection();
            c.setAutoCommit(true);
            c.setTransactionIsolation(level == -1 ? Connection.TRANSACTION_READ_COMMITTED : level);
            SqlTransaction n = new SqlTransaction(mc, level, act, c, false);
            holder.set(n);
            return n;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Transaction beginTransaction(int level) {
        SqlTransaction act = holder.get();
        try {
            Connection c = mc.newConnection();
            c.setAutoCommit(false);
            c.setTransactionIsolation(level == -1 ? Connection.TRANSACTION_READ_COMMITTED : level);
            SqlTransaction n = new SqlTransaction(mc, level, act, c, true);
            holder.set(n);
            return n;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    public Document runCommand(Bson command){
        Map<String, String> commands = (Map) command;
        String cmd = commands.get("eval");
        if(cmd == null){
            throw new NullPointerException("eval not found");
        }

        try {
            session(connection -> {
                try(CallableStatement cs = connection.prepareCall(cmd)){
                    cs.execute();
                }catch (SQLException exc){
                    throw new RuntimeException(exc.getMessage(), exc);
                }
                return null;
            });
        } catch (SQLException e) {
            throw new RuntimeException(cmd+" "+e.getMessage(), e);
        }

        return new Document();
    }

    @Override
    public boolean isTransactionSupported() {
        return true;
    }

    public MongoIterable<String> listCollectionNames(){
        List<String> tames = Database.tableNames(this);
        return new CollectionIterable<>(tames);
    }

    public MongoCollection<Document> getCollection(String collectionName) {
        //throw new UnsupportedOperationException("Must call getCollection(String collectionName, Map model)");
        return getCollection(collectionName, new IMapInfo(){

            @Override
            public String getSchema() {
                return MongoDatabase.this.getSchema();
            }

            @Override
            public PathInfo pathInfo() {
                return PathInfo.DEFAULT;
            }
        });
    }

    public static MapInfo map(final IMapInfo i){
        if(i instanceof MapInfo){
            return (MapInfo) i;
        }else {
            return new MapInfo(){

                @Override
                public String getSchema() {
                    return i.getSchema();
                }

                @Override
                public PathInfo pathInfo() {
                    return i.pathInfo();
                }
            };
        }
    }

    public MongoCollection<Document> getCollection(String collectionName, IMapInfo pi ) {
        if(collectionName == null)
            throw new NullPointerException("collectionName is null");
        return new Collection(collectionName, this, map(pi));
    }

    public void createCollection(String p) {
        if(p == null) throw new NullPointerException("collectionName is null");
        createCollection(p, (CreateCollectionOptions)null);
    }

    public void createCollection(String p, CreateCollectionOptions options) {
        if(p == null) throw new NullPointerException("collectionName is null");
        createCollection(p, (IMapInfo)null);
        //throw new UnsupportedOperationException("Must call createCollection(String collectionName, CreateCollectionOptions options, MapInfo mi)");
    }

    public void createCollection(String p, IMapInfo mi) {
        if(p == null) throw new NullPointerException("collectionName is null");
        Database.create(this, p,  map(mi) );
    }

    @Override
    public void clear() {
        MongoClient.clear();
    }
}
