// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import java.util.Collections;
import java.util.List;

/**
 * Generic SPI for an enum-cache provider.
 *
 * <p>A provider knows how to identify its entities by a unique id, tag them for cache-freshness
 * tracking, optionally define secondary indexes, and optionally filter out entities that should
 * not be visible.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface EnumCacheProvider<T> {

    /**
     * @return unique name of this cache provider, typically the collection name or entity type id
     */
    String getName();

    /**
     * @param entity entity
     * @return cache tag for the entity, recomputed whenever the entity changes
     */
    String getTag(T entity);

    /**
     * Tests whether an entity should be visible in the cache, allowing providers to apply
     * validity filtering.
     *
     * @param entity entity to test
     * @return {@code true} if the entity passes the visibility check (default always {@code true})
     */
    default boolean isValid(T entity) {
        return true;
    }

    /**
     * @return secondary indexes declared by this provider, empty list by default
     */
    default List<CacheIndex<T, Object>> indexes() {
        return Collections.emptyList();
    }
}
