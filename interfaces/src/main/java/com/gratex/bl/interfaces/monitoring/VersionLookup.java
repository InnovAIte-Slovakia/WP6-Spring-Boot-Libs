// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.monitoring;

import java.util.Map;
import java.util.Set;

/**
 * Tracks per-node application versions and signals when a rollout reaches the configured
 * cluster size.
 *
 * <p>When all nodes report the same version and the up-node count meets the configured
 * {@code nodes} threshold, the version-change listeners are notified.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface VersionLookup {

    /**
     * @return version of the current node
     */
    String getVersion();

    /**
     * Updates the known up-nodes and their versions.
     *
     * @param up       set of node identifiers that are currently up
     * @param versions map of node identifier to reported version
     */
    void notifyVersion(Set<String> up, Map<String, String> versions);
}
