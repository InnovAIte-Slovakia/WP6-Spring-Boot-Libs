// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * Abstraction over the worker thread pool used by cron schedulers and batch processors.
 *
 * <p>Provides direct task submission with optional execution-scope wrapping and a convenience
 * default for asynchronous execution. Extended by {@link CronService}, {@link CronCoordinator} and
 * {@link BatchIntervalProcessor}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface WorkerPull {

    /**
     * @return the executor service backing worker threads
     */
    ExecutorService executorService();

    /**
     * Submits a task for execution, wrapping it in an execution scope when {@code beanScope} is set.
     *
     * @param r         task to execute
     * @param beanScope whether to wrap the task in a bean-scoped execution context
     */
    void submit(Runnable r, boolean beanScope);

    /**
     * Submits a task for asynchronous execution on the worker pool.
     *
     * @param r task to execute
     * @return future representing the pending completion
     */
    default CompletableFuture<Void> submit(Runnable r) {
        return CompletableFuture.runAsync(r, executorService());
    }
}
