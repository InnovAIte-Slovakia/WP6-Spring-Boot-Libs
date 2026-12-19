// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.util.TimeZone;

/**
 * Describes a cron job, binding a task to a cron expression and optional time zone.
 *
 * <p>Implemented by {@link AbstractCronJob} and the event subsystem's {@code PersistentRun}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface CronJob extends Runnable {

    /**
     * @return unique identifier of the cron job
     */
    String cronId();

    /**
     * @return cron expression that schedules this job
     */
    String cron();

    /**
     * @return time zone used to evaluate the cron expression, or {@code null} for the default zone
     */
    TimeZone cronZone();
}
