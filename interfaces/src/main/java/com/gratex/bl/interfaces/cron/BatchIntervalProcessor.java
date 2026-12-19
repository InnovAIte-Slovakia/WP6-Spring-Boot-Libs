// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import java.io.Serializable;
import java.time.Duration;
import java.util.List;

/**
 * Processes a batch of comparable items in intervals using multiple worker threads.
 *
 * <p>Each invocation returns a {@link CompletableFutureWithProgress} that tracks completion,
 * estimated time and queued items. The {@code handler} parameter names the Spring bean that
 * consumes each item. Implemented primarily by the event subsystem's {@code WorkRequest}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface BatchIntervalProcessor extends WorkerPull {

    /**
     * Processes the batch with the given thread count, timeout and handler.
     *
     * <p>When {@code params} is not {@code null} the handler must be a
     * {@code Consumer<Pair<? super T, Serializable>>}; otherwise it is a
     * {@code Consumer<? super T>}.</p>
     *
     * @param data       items to process
     * @param noOfTreads number of worker threads
     * @param timeout    batch timeout, or {@code null} for none
     * @param handler    name of the bean consuming each item
     * @param params     parameters passed alongside each item, or {@code null}
     * @param <T>        item type
     * @return future with progress tracking
     */
    <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, int noOfTreads, Duration timeout, String handler, Serializable params);

    /**
     * Processes the batch with the given timeout and handler, letting the implementation choose the
     * thread count.
     *
     * @param data    items to process
     * @param timeout batch timeout, or {@code null} for none
     * @param handler name of the bean consuming each item
     * @param params  parameters passed alongside each item, or {@code null}
     * @param <T>     item type
     * @return future with progress tracking
     */
    <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, Duration timeout, String handler, Serializable params);

    /**
     * Processes the batch with the given thread count and handler.
     *
     * @param data       items to process
     * @param noOfTreads number of worker threads
     * @param handler    name of the bean consuming each item
     * @param params     parameters passed alongside each item, or {@code null}
     * @param <T>        item type
     * @return future with progress tracking
     */
    <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, int noOfTreads, String handler, Serializable params);

    /**
     * Processes the batch with the given handler, letting the implementation choose the thread
     * count.
     *
     * @param data    items to process
     * @param handler name of the bean consuming each item
     * @param params  parameters passed alongside each item, or {@code null}
     * @param <T>     item type
     * @return future with progress tracking
     */
    <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, String handler, Serializable params);

    /**
     * Processes the batch with the given handler and no params.
     *
     * @param data    items to process
     * @param handler name of the bean consuming each item
     * @param <T>     item type
     * @return future with progress tracking
     */
    <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, String handler);

    /**
     * Cancels all batch processors associated with the given handler.
     *
     * @param handler name of the handler to stop
     */
    void stopAll(String handler);

    /**
     * @return all currently active batch processors, in registration order
     */
    List<CompletableFutureWithProgress<?>> list();
}
