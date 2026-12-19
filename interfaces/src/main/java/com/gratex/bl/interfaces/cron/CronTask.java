// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

/**
 * A scheduled task that can be run, stopped and inspected for last-execution metadata.
 *
 * <p>Extends {@link Runnable} (for execution) and {@link Stoppable} (for cancellation).
 * Implemented by {@code SimpleTask}, {@code IntegrationTask}, {@code UnsupportedCronTask} and
 * {@code HazelcastJob}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface CronTask extends Runnable, Stoppable {

    /**
     * @return unique identifier of the task
     */
    String id();

    /**
     * @return wall-clock time of the last run start, in milliseconds since the epoch; {@code null}
     *         if the task has not yet run
     */
    Long lastRun();

    /**
     * @return duration of the last run in milliseconds; {@code null} if the task has not yet run
     */
    Long lastDuration();

    /**
     * Sets whether multiple instances of this task may run concurrently.
     *
     * @param multiple {@code true} to allow concurrent execution
     * @return this task, for chaining
     */
    CronTask multiple(boolean multiple);
}
