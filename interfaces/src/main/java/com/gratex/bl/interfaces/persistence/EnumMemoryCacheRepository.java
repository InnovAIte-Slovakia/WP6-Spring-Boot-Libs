// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.cache.EnumCacheMemoryProvider;
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache;
import com.gratex.bl.object.MapExt;

/**
 * Enum cache repository with full in-memory caching and no database fallback.
 *
 * <p>Extends {@link EnumCacheRepository} with {@link EnumCacheMemoryProvider}, loading
 * all enum entities into memory on startup.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EnumMemoryCacheRepository extends EnumCacheRepository, EnumCacheMemoryProvider<MapExt> {

    /**
     * @return in-memory cache holding all enum entities for this repository
     */
    TraversableTypedEnumCache<MapExt> findCache();
}
