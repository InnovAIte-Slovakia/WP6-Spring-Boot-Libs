// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import java.time.LocalDateTime;

/**
 * Combines {@link EventSource} and {@link EventHandler} for repository events.
 *
 * <p>Implementations pull events, evaluate them and remove them from the entity afterwards.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EvalEventSource extends EventSource, EventHandler {

    /**
     * Evaluates an event and removes it from the entity identified by {@link EventRef#beanName}.
     *
     * @param event     reference to the event to evaluate
     * @param created   creation time of the event
     * @param realTime  whether the evaluation is triggered in real-time (HTTP) context
     */
    @Override
    void eval(EventRef event, LocalDateTime created, boolean realTime);
}
