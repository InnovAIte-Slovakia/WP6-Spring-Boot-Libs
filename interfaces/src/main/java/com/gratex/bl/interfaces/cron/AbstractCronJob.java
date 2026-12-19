// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.util.TimeZone;

/**
 * Base implementation of {@link CronJob} that returns a {@code null} time zone by default.
 *
 * <p>Subclasses provide the cron expression, id and {@code run} logic, inheriting the default
 * time-zone behavior.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public abstract class AbstractCronJob implements CronJob {

    /**
     * @return {@code null}, indicating the default time zone should be used
     */
    @Override
    public TimeZone cronZone() {
        return null;
    }
}
