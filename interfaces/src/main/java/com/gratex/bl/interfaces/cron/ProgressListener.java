// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.util.List;
import java.util.function.Consumer;

/**
 * Consumer that receives processed items and tracks the queue they belong to.
 *
 * <p>Implementations are notified one item at a time as the batch progresses. The queue is
 * provided via {@link #init(List)} before consumption begins. Extended by
 * {@link MinMaxProgressListener}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public abstract class ProgressListener<T extends Comparable<T>> implements Consumer<T> {

    protected List<? extends T> queue;

    /**
     * Sets the queue of items being processed.
     *
     * @param l the queue, not {@code null}
     */
    public void init(List<? extends T> l) {
        queue = l;
    }
}
