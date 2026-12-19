// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

/**
 * Decides which cluster member acts as master for scheduled work.
 *
 * <p>Implementations coordinate across nodes (for example via a distributed lock) and return
 * {@code true} when the current member should assume the master role.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface ClusterElection {

    /**
     * Attempts to elect the current member as master.
     *
     * @param memberCount current number of cluster members
     * @return {@code true} when the current member is elected master
     */
    boolean asMaster(int memberCount);
}
