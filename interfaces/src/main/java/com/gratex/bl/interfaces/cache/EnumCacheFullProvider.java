// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

import com.gratex.bl.utils.Traversable;

/**
 * Enum-cache provider that loads all of its entities into memory in a single batch.
 *
 * <p>Suitable when the total entity count is reasonably small (at most a few hundred),
 * so that holding every entity in memory is feasible.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 *
 * @param <T> entity type
 */
public interface EnumCacheFullProvider<T> extends EnumCacheProvider<T> {

    /**
     * @param t entity
     * @return unique id used as the cache key for the entity
     */
    String uniqueId(T t);

    /**
     * @return traversable over all entities held in memory by this provider
     */
    Traversable<T> load();
}
