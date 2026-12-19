// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.io.Serializable;

/**
 * Describes a task that executes on a specific cluster node.
 *
 * <p>The {@link #run(Serializable)} method receives serialized parameters and returns a
 * serializable result. Implemented by {@code SchedulerController} in the HTTP-JSON module.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface OnNode {

    /**
     * @return unique identifier of the node
     */
    String id();

    /**
     * Executes the node-local task with the given parameters.
     *
     * @param params serialized parameters, or {@code null}
     * @return serialized result
     */
    Serializable run(Serializable params);
}
