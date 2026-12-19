// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

/**
 * Immutable snapshot of a single running cron task.
 *
 * <p>Carries the task id, start time and owning thread. Equality considers only the id, so two
 * {@code RunInfo} instances with the same id are equal regardless of their other fields. Used by
 * {@link CronCoordinator#running()} and {@link LockCoordinator#locked()} to report active runs.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@EqualsAndHashCode(of = {"id"})
@RequiredArgsConstructor
public class RunInfo {

    /** Unique identifier of the running task. */
    public final String id;

    /** Wall-clock time when the task started, in milliseconds since the epoch. */
    public final long started;

    /** Thread executing the task, or {@code null} when unknown. */
    public final Thread thread;
}
