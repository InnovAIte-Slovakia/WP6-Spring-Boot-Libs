// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

/**
 * Contract for resources that can be stopped, such as cron tasks or async handlers.
 *
 * <p>Implementors perform cleanup or interruption to halt ongoing work. Extended by
 * {@link CronTask} and {@link ExecuteAsync}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface Stoppable {

    /**
     * Stops the resource, releasing held locks and interrupting worker threads.
     */
    void stop();
}
