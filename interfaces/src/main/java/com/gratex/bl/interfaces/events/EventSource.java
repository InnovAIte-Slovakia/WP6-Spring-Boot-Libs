// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Source of events for a specific repository, pulling batches for the scheduler.
 *
 * <p>Events are categorized by creation time relative to the threshold: before
 * {@code threshold - 1 min} the scheduler pulls them eagerly; the ({@code -1 min},
 * {@code now}) window is the real-time window and events within it are processed
 * in real-time.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EventSource extends EventComponent {

    /**
     * Pulls up to {@code n} events from the queue whose creation time precedes the threshold,
     * skipping those already running.
     *
     * @param threshold only events created before this time are considered
     * @param n         maximum number of event references to return
     * @param running   events currently in progress, used to skip duplicates
     * @return event references to process, or {@code null} when none are available
     *         (all processed or skipped)
     */
    List<EventRef> pull(LocalDateTime threshold, int n, List<EventRef> running);
}
