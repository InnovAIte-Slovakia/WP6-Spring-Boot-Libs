// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

/**
 * Common base for event source and handler components.
 *
 * <p>Every component exposes a stable id used to identify it in the event service and in
 * diagnostic output.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EventComponent {

    /**
     * @return unique identifier of this component
     */
    String componentId();
}
