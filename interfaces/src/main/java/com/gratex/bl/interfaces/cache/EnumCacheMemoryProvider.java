// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

/**
 * Memory-based enum-cache provider that loads all entities into an in-memory data structure.
 *
 * <p>Extends {@link EnumCacheFullProvider} with two configuration flags controlling cache
 * re-initialization after release and transaction-context enrichment of returned values.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface EnumCacheMemoryProvider<T> extends EnumCacheFullProvider<T> {

    /**
     * @return {@code true} if the cache should be reloaded from the data source immediately
     *         after a release event clears it
     */
    boolean loadAfterRelease();

    /**
     * @return {@code true} if returned entities should be enriched from the transaction
     *         context's entity manager before being handed to the caller
     */
    boolean transactionContextLookup();
}
