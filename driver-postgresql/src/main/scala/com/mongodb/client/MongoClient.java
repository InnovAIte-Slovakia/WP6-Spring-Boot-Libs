package com.mongodb.client;

import com.gratex.bl.boot.utils.db.ConnectionAutoClose;
import org.bson.codecs.configuration.CodecRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.Closeable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Function;

//import org.apache.commons.dbcp2.BasicDataSource;
//import org.apache.commons.dbcp2.ConnectionFactory;

public class MongoClient implements Closeable {
    public final static Logger LOGGER = LoggerFactory.getLogger(MongoClient.class);

    public static CodecRegistry getDefaultCodecRegistry() {
        return new CodecRegistry();
    }

    final javax.sql.DataSource ds;

//    public MongoClient(){
//        this(null, null);
//    }

    public MongoClient(final String mongoClientUri, final boolean isLogInfoAfterCreated){
        ds = null;

//        PGSimpleDataSource ds = new PGSimpleDataSource();
//        ds.setURL(mongoClientUri); // https://docs.microsoft.com/en-us/sql/connect/jdbc/building-the-connection-url?view=sql-server-ver15

//        BasicDataSource basicDataSource = new BasicDataSource(){
//            @Override
//            protected ConnectionFactory createConnectionFactory() throws SQLException {
//                final ConnectionFactory f = super.createConnectionFactory();
//                return new ConnectionFactory(){
//                    @Override
//                    public Connection createConnection() throws SQLException {
//                        Connection c = f.createConnection();
//                        if(isLogInfoAfterCreated) {
//                            try {
//                                StringBuilder sb = new StringBuilder();
//                                try (PreparedStatement ps = c.prepareStatement("select * from sys.dm_exec_connections c JOIN sys.dm_exec_sessions AS s ON c.session_id = s.session_id where c.session_id = @@SPID ", ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
//                                     ResultSet rs = ps.executeQuery()) {
//                                    ResultSetMetaData md = rs.getMetaData();
//                                    while (rs.next()) {
//
//                                        for (int i = 0; i < md.getColumnCount(); i++) {
//                                            Object v = rs.getObject(i + 1);
//                                            if (v != null) {
//                                                if (sb.length() > 0) sb.append(", ");
//                                                if (v.getClass().isArray()) {
//                                                    String s = ArrayUtils.toString(v);
//                                                    sb.append(md.getColumnName(i + 1)).append(":").append(s);
//                                                } else {
//                                                    sb.append(md.getColumnName(i + 1)).append(":").append(v.toString());
//                                                }
//                                            }
//                                        }
//                                    }
//                                }
//                                LOGGER.info(sb.toString());
//                            } catch (Exception exc) {
//                                LOGGER.info(exc.getMessage());
//                            }
//                        }
//                        return c;
//                    }
//                };
//            }
//        };
//        basicDataSource.setUrl(mongoClientUri);
//
//        basicDataSource.setTestOnBorrow(true);
//        basicDataSource.setTestOnCreate(true);
//        basicDataSource.setTestOnReturn(true);
//        basicDataSource.setAccessToUnderlyingConnectionAllowed(true);
//        basicDataSource.setRemoveAbandonedOnMaintenance(true);
//        basicDataSource.setLogAbandoned(true);
//        basicDataSource.setAbandonedUsageTracking(true);
//        basicDataSource.setRemoveAbandonedTimeout(60 * 60 * 6);
//        basicDataSource.setMaxTotal(-1);
//
//        basicDataSource.setLogExpiredConnections(true);


//        HikariConfig config = new HikariConfig();
//        config.setMaximumPoolSize(100);
//        config.setValidationTimeout(TimeUnit.SECONDS.toMillis(15));
//        config.setMaxLifetime(TimeUnit.HOURS.toMillis(12));
//        config.setLeakDetectionThreshold(TimeUnit.HOURS.toMillis(3));
//        config.setDataSource(ds);
//
//        this.ds = new HikariDataSource(config);
//        this.ds = basicDataSource;
    }

    public MongoClient(DataSource ds) {
        this.ds = ds;
    }

    public MongoClient(boolean dropCreate, String dropExclude, DataSource ds) {
        this.ds = ds;
        Database.dropCreate_$eq(dropCreate);
        Database.dropExclude_$eq(dropExclude);
    }

    public Connection newConnection() throws SQLException {
        Connection c = ds.getConnection();

        ConnectionAutoClose ac = connectionAutoClose;
        if(ac != null) ac.register(c);

        return c;
    }

    private ConnectionAutoClose connectionAutoClose;

    public MongoClient connectionAutoClose(ConnectionAutoClose autoClose){
        connectionAutoClose = autoClose;
        return this;
    }

//    final ThreadLocal<Connection> ses = ThreadLocal.withInitial(() -> {
//        try {
//            return connection();
//        } catch (SQLException e) {
//            throw new RuntimeException(e.getMessage(), e);
//        }
//    });
//
//    @Override
//    public Connection session() throws SQLException {
//        return ses.get();
//    }

    public MongoDatabase getDatabase(String p) {
        return new MongoDatabase(this, p);
    }

    volatile private Function<Object, Object> convert = null;

    public Function<Object, Object> convertRecord(){
        return convert;
    }

    public MongoClient convert(Function<Object, Object> f){
        this.convert = f;
        return this;
    }

    @Override
    public void close(){
    }

    public static void clear(){
        Database.clear();
    }

}
