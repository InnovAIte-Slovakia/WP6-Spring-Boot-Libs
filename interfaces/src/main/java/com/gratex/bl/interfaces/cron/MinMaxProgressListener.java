// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.cron;

import java.util.Arrays;
import java.util.List;

/**
 * Progress listener that tracks the contiguous prefix of completed items in queue order.
 *
 * <p>As items are accepted, it tracks which have completed and reports the contiguous prefix of
 * completed items via {@link #minMax} — typically used for range-based progress tracking.
 * Synchronized on {@code this} for thread safety during acceptance.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public abstract class MinMaxProgressListener<T extends Comparable<T>> extends ProgressListener<T> {

    /** Completion status of each item in the queue. */
    private boolean[] done = null;

    /** Index of the last contiguous completed item, starting at {@code -1}. */
    private int ind = -1;

    /**
     * Initializes the completion tracker and delegates to the parent initialization.
     *
     * @param l the queue of items being processed
     */
    @Override
    public void init(List<? extends T> l) {
        done = new boolean[l.size()];
        Arrays.fill(done, false);

        super.init(l);
    }

    /**
     * Marks the given item as completed and, if possible, advances the contiguous completion
     * prefix, reporting the last newly-completed prefix item to {@link #minMax}.
     *
     * @param t the item that was processed
     */
    @Override
    public synchronized void accept(T t) {
        int i = -1;
        for (int j = ind + 1; j < queue.size(); j++) {
            if (queue.get(j) == t) {
                i = j;
                break;
            }
        }
        done[i] = true;

        int act = ind;
        while (act + 1 < done.length && done[act + 1]) {
            act++;
        }
        if (act != ind) {
            ind = act;
            minMax(queue.get(ind));
        }
    }

    /**
     * Called whenever the contiguous completion prefix advances, receiving the last completed
     * item in the prefix.
     *
     * @param t the last item in the contiguous completed prefix
     */
    protected abstract void minMax(T t);
}
