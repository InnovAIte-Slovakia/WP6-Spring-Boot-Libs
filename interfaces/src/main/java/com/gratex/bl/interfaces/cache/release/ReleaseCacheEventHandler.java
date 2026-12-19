// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cache.release;

/**
 * Handler invoked when a release-all event is triggered across the cluster.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ReleaseCacheEventHandler {

    /**
     * Clears every cached entity, triggered by a cluster-wide release-all event.
     *
     * @param lime wall-clock time at which the release was triggered
     */
    void releaseAll(long lime);
}
