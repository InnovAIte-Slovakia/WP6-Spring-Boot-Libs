// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache.release;

/**
 * Service for managing a registry of {@link ReleaseCache} listeners and propagating
 * release events to them.
 *
 * <p>In a clustered environment, the implementation publishes release messages to a
 * shared topic so that every node invalidates its caches in lock-step.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ReleaseCacheService extends ReleaseCache {

    /**
     * Registers an additional release-cache listener to be notified of release events.
     *
     * @param c cache listener to register
     */
    void register(ReleaseCache c);
}
