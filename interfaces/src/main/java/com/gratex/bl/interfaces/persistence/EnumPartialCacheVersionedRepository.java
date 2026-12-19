// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.cache.EnumCacheVersionedProvider;
import com.gratex.bl.object.MapExt;

/**
 * Versioned enum cache repository with partial database loading.
 *
 * <p>Combines {@link EntityVersionedRepository} semantics with partial cache
 * ({@link EnumPartialCacheRepository}) and version-aware cache provider
 * ({@link EnumCacheVersionedProvider}).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EnumPartialCacheVersionedRepository
        extends EntityVersionedRepository, EnumPartialCacheRepository, EnumCacheVersionedProvider<MapExt> {
}
