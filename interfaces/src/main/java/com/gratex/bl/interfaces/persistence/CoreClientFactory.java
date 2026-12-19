// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.database.IMapInfo;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.TransactionContext;
import com.mongodb.client.ClientSession;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistry;

import java.util.function.Function;

/**
 * Factory for MongoDB connections, collections, codec registries and transaction scopes.
 *
 * <p>Implemented by {@code DriverSpecificClientFactory}, which configures the MongoDB driver
 * for a specific database platform (SQL, native MongoDB, PostgreSQL).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface CoreClientFactory {

    /**
     * @return codec registry configured for the MongoDB driver
     */
    CodecRegistry getCodecRegistry();

    /**
     * Returns the MongoDB collection for the given name and model.
     *
     * @param name  collection name
     * @param model entity model
     * @return MongoDB collection
     */
    MongoCollection<Document> getCollection(String name, DslObject model);

    /**
     * Returns the MongoDB collection for the given connection, name and model.
     *
     * @param connectionName connection name
     * @param name           collection name
     * @param model          entity model
     * @return MongoDB collection
     */
    MongoCollection<Document> getCollection(String connectionName, String name, DslObject model);

    /**
     * @return default MongoDB client connection
     */
    MongoClient getConnection();

    /**
     * @param connectionName connection name
     * @return MongoDB client for the given connection
     */
    MongoClient getConnection(String connectionName);

    /**
     * @return default MongoDB database
     */
    MongoDatabase getDatabase();

    /**
     * @param connectionName connection name
     * @return MongoDB database for the given connection
     */
    MongoDatabase getDatabase(String connectionName);

    /**
     * convenient shortcut to transaction context if application context is not available in given code block
     *
     * @return transaction context bean
     */
    TransactionContext tctx();

    /**
     * @return entity mapper traverse used to convert raw records
     */
    MapperTraverse getEntityMapper();

    /**
     * @param connectionName connection name
     * @return {@code true} when transactions are supported for the given connection
     */
    boolean isTransactionSupported(String connectionName);

    /**
     * Runs the block in a transaction with the given isolation level.
     *
     * @param connectionName connection name
     * @param isolationLevel isolation level
     * @param block          code executed in the transaction
     * @param <T>            result type
     * @return block result
     */
    <T> T withTransaction(String connectionName, int isolationLevel, Function<ClientSession, T> block);

    /**
     * Runs the block in a client scope with the given isolation level.
     *
     * @param connectionName connection name
     * @param isolationLevel isolation level
     * @param block          code executed in the scope
     * @param <T>            result type
     * @return block result
     */
    <T> T withScope(String connectionName, int isolationLevel, Function<ClientSession, T> block);

    /**
     * Clears the cached connections and collections.
     */
    void clearCache();

    /**
     * @param ex exception to test
     * @return {@code true} when the exception is a retryable database error
     */
    boolean isDbRetryException(Throwable ex);

    /**
     * @return {@code true} when a client session scope is active
     */
    boolean isSessionScope();

    /**
     * @return client session associated with the current scope, or {@code null}
     */
    ClientSession session();

    /**
     * @param model entity model
     * @return mapping info describing the database structure for the model
     */
    IMapInfo mapInfo(DslObject model);
}
