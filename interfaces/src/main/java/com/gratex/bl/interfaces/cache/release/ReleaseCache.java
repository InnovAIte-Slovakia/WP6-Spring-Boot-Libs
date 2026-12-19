// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache.release;

/**
 * Contract for releasing cached data, either for a single entity, an entire type,
 * or all types at once.
 *
 * <p>In a clustered environment, an implementation such as
 * {@code HazelcastReleaseCacheService} broadcasts release messages so that every
 * application node invalidates its local cache in lock-step.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ReleaseCache {

    /**
     * Releases all cached entities of the given type.
     *
     * @param type entity type name
     */
    void release(String type);

    /**
     * Releases a single cached entity identified by type and code.
     *
     * @param type entity type name
     * @param code unique code of the entity to release
     */
    void release(String type, Object code);

    /**
     * Releases every cached entity of every type.
     *
     * @param time wall-clock time at which the release was triggered
     */
    void releaseAll(long time);

}
