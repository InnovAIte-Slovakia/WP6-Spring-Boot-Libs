// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.workflow;

import com.gratex.bl.dsl.DslAction;

import java.util.Map;

/**
 * Pluggable component participating in workflow transition resolution.
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface WorkflowComponent {

    /**
     * Applies this component to the current transition, optionally returning a new transition to continue processing.
     *
     * @param instance the workflow instance being processed
     * @param meta     the current transition definition
     * @return another transition (as a map entry) or {@code null} if everything is processed
     */
    Map.Entry<String, DslAction> apply(WorkflowInstance instance, DslAction meta);
}
