// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.events;

import java.util.List;

/**
 * Predicate deciding whether a real-time event may run when similar events are already running.
 *
 * <p>Implementations receive the candidate event and the list of currently running events and
 * return {@code false} to skip it (for example to deduplicate overlapping work).</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface RealTimeEventFilter {

    /**
     * @param event   candidate event to evaluate
     * @param running events currently in progress
     * @return {@code true} when the event may run, {@code false} to skip it
     */
    boolean test(EventRef event, List<EventRef> running);
}
