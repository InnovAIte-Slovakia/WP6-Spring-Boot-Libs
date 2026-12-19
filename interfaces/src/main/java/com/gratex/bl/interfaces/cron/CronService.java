// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;

/**
 * Central service for registering, running and monitoring cron jobs across cluster nodes.
 *
 * <p>Extends {@link WorkerPull} for worker-pool management. Supports synchronous and asynchronous
 * execution, local and cluster-wide triggering, and manual scheduler ticks. Implemented by the
 * event subsystem's {@code AkkaQuartzService}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface CronService extends WorkerPull {

    /**
     * Registers a job under the given id with the specified cron expression.
     *
     * @param id    unique job identifier
     * @param cron  cron expression
     * @param task  task to execute
     * @return registered task, or {@code null} if it could not be added
     */
    CronTask add(String id, String cron, Runnable task);

    /**
     * Registers a job under the given id with the specified cron expression and time zone.
     *
     * @param id    unique job identifier
     * @param cron  cron expression
     * @param tz    time zone for evaluating the cron expression
     * @param task  task to execute
     * @return registered task, or {@code null} if it could not be added
     */
    CronTask add(String id, String cron, TimeZone tz, Runnable task);

    /**
     * Removes the job with the given id.
     *
     * @param id job identifier
     */
    void remove(String id);

    /**
     * @return all registered tasks
     */
    List<CronTask> list();

    /**
     * @return tasks currently running across the cluster
     */
    Set<RunInfo> running();

    /**
     * Stops the job with the given id.
     *
     * @param id job identifier
     */
    void stop(String id);

    /**
     * Triggers the job with the given id synchronously in the current thread.
     *
     * @param id job identifier
     */
    void run(String id);

    /**
     * Triggers the job with the given id asynchronously in a worker thread.
     *
     * @param id job identifier
     * @return future that completes when the job finishes
     */
    CompletableFuture<Void> runAsync(String id);

    /**
     * Triggers the job with the given id on all cluster nodes.
     *
     * @param id job identifier
     * @return future that completes when all nodes finish
     */
    CompletableFuture<Void> async(String id);

    /**
     * Notifies the system and invokes a manual tick of the cron scheduler.
     */
    void tick();
}
