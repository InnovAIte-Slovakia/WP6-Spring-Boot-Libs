// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import com.gratex.bl.utils.Pair;

import java.time.temporal.Temporal;

/**
 * Enum-cache provider for time-versioned entities, supplying the validity interval
 * for each entity.
 *
 * <p>The interval ({@code [start, end)}) defines when an entity version is active relative
 * to the transaction time of the current call.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface EnumCacheVersionedProvider<T> extends EnumCacheProvider<T> {

    /**
     * @param entity entity
     * @return half-open validity interval {@code [start, end)} as a pair of temporals
     */
    Pair<Temporal, Temporal> versionInterval(T entity);
}
