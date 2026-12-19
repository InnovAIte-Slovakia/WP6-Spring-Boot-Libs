// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import com.gratex.bl.interfaces.cache.release.ReleaseCache;
import com.gratex.bl.interfaces.cache.release.ReleaseCacheEventHandler;

import java.util.Map;

/**
 * Central service for managing enum-type caches and propagating cache release events.
 *
 * <p>Extends {@link ReleaseCache} to receive release calls from the cluster-wide release
 * mechanism and {@link ReleaseCacheEventHandler} to publish release-all notifications. The
 * service owns the cache providers, resolves named typed caches on demand, and exposes
 * statistics and debug information.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EnumCacheService extends ReleaseCache, ReleaseCacheEventHandler {

    /**
     * @param type entity type name
     * @return typed cache for the given type name
     */
    <T> TypedEnumCache<T> type(String type);

    /**
     * @param type entity type class
     * @param <T>  entity type
     * @return typed cache keyed by {@code type.getSimpleName()}
     */
    <T> TypedEnumCache<T> type(Class<T> type);

    /**
     * Registers a new cache provider and returns the typed cache for it.
     *
     * @param provider provider to register
     * @param <T>      entity type
     * @return typed cache backed by the registered provider
     */
    <T> TypedEnumCache<T> register(EnumCacheProvider<T> provider);

    /**
     * @return snapshot of cache statistics, including sizes and load timings
     */
    Map<String, Object> cacheStats();

    /**
     * @return HTML-debug string listing recorded release activity
     */
    String debug();
}
