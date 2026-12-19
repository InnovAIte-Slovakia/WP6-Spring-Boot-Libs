// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.http;

import com.gratex.bl.interfaces.TransactionContext;

/**
 * Transaction cache used by {@code JsonEntityService} to deduplicate requests within a single client call, backed by MongoDB with a TTL index.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface TransactionCache {

    /**
     * Returns the previous transaction entry for the cache key derived from the client call id and entity id.
     *
     * @param ctx        transaction context providing the client call id and transaction time
     * @param entityId   entity id appended to the cache key, or {@code null} for the call-level entry
     * @return previous entry, or {@code null} when the entry was just inserted
     */
    TransactionCacheEntry get(TransactionContext ctx, Object entityId);

    /**
     * Stores or replaces the transaction entry for the cache key, persisting whether an error occurred.
     *
     * @param ctx        transaction context providing the client call id and transaction time
     * @param entityId   entity id appended to the cache key, or {@code null} for the call-level entry
     * @param error      {@code true} when the call ended with an error
     */
    void put(TransactionContext ctx, Object entityId, boolean error);
}
