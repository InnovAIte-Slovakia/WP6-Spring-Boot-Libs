// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.cache.EnumCacheProvider;
import com.gratex.bl.interfaces.cache.TypedEnumCache;
import com.gratex.bl.object.MapExt;

/**
 * Repository for enum entities backed by an in-memory cache.
 *
 * <p>Extends {@link EntityRepository} with {@link EnumCacheProvider} semantics, providing
 * a {@code cache()} accessor and a {@code displayName()} helper for default labels.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EnumCacheRepository extends EntityRepository, EnumCacheProvider<MapExt> {

    /**
     * Returns the default display name of the given enum entity.
     *
     * @param entity enum entity
     * @return default display name
     */
    String displayName(MapExt entity);

    /**
     * @return typed cache for this repository's enum entities
     */
    TypedEnumCache<MapExt> cache();
}
