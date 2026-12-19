// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache;

/**
 * Listener notified after cache entries are released.
 *
 * <p>All callbacks are no-op defaults; implementations override only the variants they need.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EnumCacheListener {

    /**
     * Invoked after all caches of every type were released.
     *
     * @param time wall-clock time at which the release was triggered
     */
    default void onReleaseAll(long time) {
    }

    /**
     * Invoked after all entities of a given type were released.
     *
     * @param tpe entity type name
     */
    default void onRelease(String tpe) {
    }

    /**
     * Invoked after a single entity of a given type was released.
     *
     * @param tpe  entity type name
     * @param code unique code of the released entity
     */
    default void onRelease(String tpe, Object code) {
    }
}
