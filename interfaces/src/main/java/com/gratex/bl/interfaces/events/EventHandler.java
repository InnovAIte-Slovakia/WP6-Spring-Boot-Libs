// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import java.time.LocalDateTime;

/**
 * Component that evaluates a single pull-based event.
 *
 * <p>Implementations are looked up by bean name, which the {@link Event} {@code beanName} field
 * points at. The framework calls {@link #eval} with the event reference and the creation time.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EventHandler extends EventComponent {

    /**
     * Evaluates and processes the referenced event.
     *
     * @param event     reference identifying the event and its entities
     * @param created   creation time of the event
     * @param realtime  whether the evaluation is triggered in real-time (HTTP) context
     */
    void eval(EventRef event, LocalDateTime created, boolean realtime);
}
