// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.security;

import com.gratex.bl.interfaces.cache.EnumCacheMemoryProvider;
import com.gratex.bl.utils.Traversable;

/**
 * Memory-cache provider for {@link SecurityPrivilege} entities.
 *
 * <p>Implements {@link Traversable} so the cache itself serves as its data source:
 * {@link #load()} returns {@code this} and {@link #uniqueId(SecurityPrivilege)} extracts
 * the privilege token as the cache key.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface SecurityPrivilegeCacheProvider extends Traversable<SecurityPrivilege>, EnumCacheMemoryProvider<SecurityPrivilege> {

    /**
     * @param securityPrivilege privilege entity
     * @return the privilege's token, or {@code null} when the argument is {@code null}
     */
    @Override
    default String uniqueId(SecurityPrivilege securityPrivilege) {
        return securityPrivilege == null ? null : securityPrivilege.getToken();
    }

    /**
     * @return this provider, which acts as its own traversable data source
     */
    @Override
    default Traversable<SecurityPrivilege> load() {
        return this;
    }
}
