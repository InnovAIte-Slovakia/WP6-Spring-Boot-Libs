// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.TransactionContext;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Connection;
import java.util.function.Consumer;

/**
 * Options controlling a bulk operation scope.
 *
 * <p>Configures batch size, insert mode, isolation level, save-point behaviour and
 * callback handlers invoked on commit, compensation, success and error.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@NoArgsConstructor
public class BulkOptions {

    /** number of records that if exceeded causes automatic flush on the background */
    private int bulkSize = 2000;

    /** whether to insert entities in bulk mode */
    private boolean bulkInsertMode;

    /** whether to use save-points for the bulk operation */
    private boolean savePointMode;

    /** Closure executed in case of exception when transaction was rolled back */
    private Consumer<TransactionContext> compensationHandler;

    /** Closure executed in case of successful write of data bulk */
    private Consumer<TransactionContext> commitHandler;

    /**
     * Closure executed for each record where error occurred
     * closure parameter is ctx map containing property editor
     */
    private Consumer<EntityRepository.BulkContext> errorHandler;

    /**
     * Closure executed for each record successfully written to DB
     * closure parameter is ctx map containing property editor
     */
    private Consumer<EntityRepository.BulkContext> successHandler;

    /** internal flag when evaluating events */
    private boolean evalEvents;

    /** isolation level for the bulk operation, defaults to READ_COMMITTED */
    private int isolationLevel = Connection.TRANSACTION_READ_COMMITTED;

    /**
     * Enables or disables bulk insert mode.
     *
     * @param enable {@code true} to enable bulk insert
     * @return this options object, for chaining
     */
    public BulkOptions bulkInsertMode(boolean enable) {
        bulkInsertMode = enable;
        return this;
    }

    /**
     * Sets the compensation handler invoked on rollback.
     *
     * @param handler compensation handler closure
     * @return this options object, for chaining
     */
    public BulkOptions compensationHandler(Consumer<TransactionContext> handler) {
        compensationHandler = handler;
        return this;
    }

    /**
     * Enables or disables event evaluation during bulk insert.
     *
     * @param enable {@code true} to evaluate events
     * @return this options object, for chaining
     */
    public BulkOptions evalEvents(boolean enable) {
        evalEvents = enable;
        return this;
    }

    /**
     * Sets the batch size threshold for automatic flush.
     *
     * @param size number of records that triggers a flush
     * @return this options object, for chaining
     */
    public BulkOptions bulkSize(int size) {
        bulkSize = size;
        return this;
    }
}
