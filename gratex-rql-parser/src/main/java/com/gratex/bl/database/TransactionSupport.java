package com.gratex.bl.database;

import java.io.Closeable;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public interface TransactionSupport {

    interface Transaction extends Closeable {
        void commit();
        void rollback();

        Connection session();

        <T> T suspend(Callable<T> c);
    }

    /** -1 je default java.sql.Connection#TRANSACTION_READ_COMMITTED */
    Closeable withScope(int transactionIsolation);

    /** -1 je default java.sql.Connection#TRANSACTION_READ_COMMITTED */
    Transaction beginTransaction(int transactionIsolation);
    boolean isTransactionSupported();

    Connection newConnection() throws SQLException;

    Connection session() throws SQLException;

    void register(Consumer<Connection> c);

    void registerDropTempTable(String nm);

    void releaseContext();

    String getVendor();

}
