// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.cache.EnumCacheMemoryProvider;
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Traversable;

/**
 * Enum cache repository that loads all entities into memory on startup.
 *
 * <p>Extends {@link EnumCacheRepository} with {@link EnumCacheMemoryProvider}, providing
 * in-memory traversal and a database finder for initial loading.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EnumFullCacheRepository extends EnumCacheRepository, Traversable<MapExt>, EnumCacheMemoryProvider<MapExt> {

    /**
     * @return in-memory cache holding all enum entities for this repository
     */
    TraversableTypedEnumCache<MapExt> findCache();

    /**
     * @return whether changes to cached enum entities are allowed at runtime
     */
    boolean getAllowChanges();

    /**
     * @return whether the enum schema is enabled
     */
    boolean getEnableSchemaEnum();

    /**
     * Enables or disables runtime changes to cached enum entities.
     *
     * @param value {@code true} to allow changes
     */
    void setAllowChanges(boolean value);

    /**
     * @return finder for loading enum entities from the database when not cached
     */
    EntityFinder findDb();
}
