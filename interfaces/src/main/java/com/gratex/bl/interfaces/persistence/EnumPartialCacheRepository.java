// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.cache.EnumCachePartialProvider;
import com.gratex.bl.object.MapExt;

/**
 * Enum cache repository that loads enum entities on demand from the database.
 *
 * <p>Extends {@link EnumCacheRepository} with {@link EnumCachePartialProvider} semantics,
 * fetching individual entries when they are not yet cached.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EnumPartialCacheRepository extends EnumCacheRepository, EnumCachePartialProvider<MapExt> {
}
