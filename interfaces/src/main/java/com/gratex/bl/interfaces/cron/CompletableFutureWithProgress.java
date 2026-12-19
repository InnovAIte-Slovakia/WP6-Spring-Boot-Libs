// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.cron;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;

/**
 * Async batch future with progress tracking and progress listeners.
 *
 * <p>Tracks the start time, queued items, processed items and optional total count to compute an
 * estimated completion percentage and remaining time. Progress listeners can be registered via
 * {@link #onDone}. Thread-safe for listener registration and volatile reads of progress counters.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@NoArgsConstructor
public abstract class CompletableFutureWithProgress<R extends Comparable<R>> extends CompletableFuture<Void> {

    /** Registered progress listeners, guarded by {@code this}. */
    protected final ArrayList<ProgressListener<R>> onDoneListener = new ArrayList<>(0);

    /** Wall-clock time when the future was created, in milliseconds since the epoch. */
    private final long startTime = System.currentTimeMillis();

    /** Total number of items to process, or {@code 0} when unknown. */
    @Getter @Setter 
    private volatile long totalCount = 0;

    /** Number of items processed before this future started tracking. */
    @Getter @Setter 
    private volatile long startFrom = 0;

    /**
     * Registers a progress listener that is notified as the batch progresses.
     *
     * @param c listener to add
     * @return this future, for chaining
     */
    public CompletableFutureWithProgress<R> onDone(ProgressListener<R> c) {
        synchronized (onDoneListener) {
            onDoneListener.add(c);
        }
        return this;
    }

    /**
     * @return name of the bean handler processing the batch
     */
    public abstract String handler();

    /**
     * @return unique identifier of the batch
     */
    public abstract String id();

    /** no of items in interval */
    public abstract int pageSize();

    /** interval count */
    public abstract int size();

    /**
     * @return maximum weight of a single interval
     */
    public abstract int maxWeight();

    /**
     * @return number of worker threads processing the batch
     */
    public abstract int noOfTreads();

    /** no of intervals in queue */
    public abstract int queued();

    /** no of processed intervals */
    public abstract int done();

    /**
     * Computes the current completion percentage.
     *
     * <p>Uses {@code totalCount} when available for weighted accuracy; otherwise falls back to a
     * simple ratio of processed to total intervals.</p>
     *
     * @return estimated completion fraction
     */
    public double percent() {
        double q = queued() * pageSize();
        double d = done() * pageSize();

        double t = size() * pageSize();
        if (t <= 0) return 0;

        long tc = totalCount;

        if (totalCount > 0) {
            double sf = startFrom;

            return ((((t - q) + sf) / tc) + ((d + sf) / tc)) / 2d;
        }

        return (((t - q) / t) + (d / t)) / 2d;
    }

    /**
     * @return start time in milliseconds since the epoch
     */
    public long startTime() {
        return startTime;
    }

    /**
     * Estimates remaining time based on elapsed time and current progress.
     *
     * @param p current completion fraction in the range {@code (0, 1]}
     * @return estimated remaining milliseconds, or {@code 0} when progress is zero or no time
     *         has elapsed
     */
    public long estimatedTime(double p) {
        double t = System.currentTimeMillis() - startTime;
        if (t <= 0 || p <= 0) return 0;
        return (long) (((1 - p) * t) / p);
    }
}
