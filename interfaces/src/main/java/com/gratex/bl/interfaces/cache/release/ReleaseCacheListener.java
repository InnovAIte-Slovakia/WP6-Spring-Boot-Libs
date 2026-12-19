// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache.release;

/**
 * No-op default implementation of {@link ReleaseCache} for classes that wish to listen
 * to release events without doing anything themselves.
 *
 * <p>Override only the {@code release} / {@code releaseAll} methods you care about; the
 * remaining callbacks inherit an empty body from this interface.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ReleaseCacheListener extends ReleaseCache {

    /**
     * Invoked after all entities of a given type were released.
     *
     * @param type entity type name
     */
    @Override
    default void release(String type) {
    }

    /**
     * Invoked after a single entity was released.
     *
     * @param type entity type name
     * @param code unique code of the released entity
     */
    @Override
    default void release(String type, Object code) {
    }

    /**
     * Invoked after all caches were released.
     *
     * @param time wall-clock time at which the release was triggered
     */
    @Override
    default void releaseAll(long time) {
    }
}
