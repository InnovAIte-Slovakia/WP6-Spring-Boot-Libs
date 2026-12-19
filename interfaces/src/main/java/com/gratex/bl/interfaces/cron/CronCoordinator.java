// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.util.Objects;
import java.util.Set;

/**
 * Coordinates cron task registration, execution and monitoring across cluster nodes.
 *
 * <p>Extends {@link WorkerPull} to provide the worker pool used by scheduled tasks. The default
 * {@link #running(String)} method checks whether a task with the given id is executing on a
 * thread other than the caller's.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface CronCoordinator extends WorkerPull {

    /**
     * Registers a task under the given id; subsequent tick events trigger its {@code run} method.
     *
     * @param id   unique task identifier
     * @param run  task to execute
     * @return the registered task
     */
    CronTask register(String id, Runnable run);

    /**
     * @return all tasks currently running on this node
     */
    Set<RunInfo> running();

    /**
     * Stops execution of the task with the given id.
     *
     * @param id task identifier
     */
    void stop(String id);

    /**
     * Tests whether a task with the given id is running on a thread other than the caller's.
     *
     * @param id task identifier
     * @return {@code true} if the task is running on a different thread
     */
    default boolean running(String id) {
        Objects.requireNonNull(id);

        Set<RunInfo> s = running();
        if (s == null) return false;

        Thread t = Thread.currentThread();
        for (RunInfo i : s) {
            if (id.equals(i.id) && !t.equals(i.thread)) {
                return true;
            }
        }
        return false;
    }
}
