// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import com.gratex.bl.interfaces.cron.WorkerPull;

import java.time.LocalDateTime;

/**
 * Central event dispatch and execution service.
 *
 * <p>Extends {@link WorkerPull} with event-specific operations. Source components submit events
 * via {@link #submit}; the service pulls and evaluates them, reports running/active state, and
 * drives periodic ticks.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EventService extends WorkerPull {

    /**
     * Queues an event for asynchronous evaluation.
     *
     * @param s the event source that owns the event
     * @param e reference identifying the event and its entities
     */
    void submit(EvalEventSource s, EventRef e);

    /**
     * Notifies the system and triggers a scheduler tick.
     */
    void tick();

    /**
     * Blocks until all sources have no events pending after the given threshold time.
     *
     * @param time  threshold; events older than this are pulled and processed
     * @param sleep millis to sleep between pulls
     */
    void waitForAll(LocalDateTime time, int sleep);

    /**
     * @param component event source bean name
     * @param e         event reference
     * @return {@code true} when the event is currently being processed
     */
    boolean isRunning(String component, EventRef e);

    /**
     * Marks the event as fully processed.
     *
     * @param component event source bean name
     * @param e         event reference to complete
     */
    void complete(String component, EventRef e);
}
