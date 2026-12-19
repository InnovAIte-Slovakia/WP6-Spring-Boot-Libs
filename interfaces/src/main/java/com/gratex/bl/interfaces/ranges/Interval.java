// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.ranges;

import java.io.Serializable;

/**
 * An iterable, serializable interval of items that can be split into sub-intervals.
 *
 * <p>Used by batch processing to divide work into pages of {@link #pageSize()} items. The
 * {@link #dataSize()} default computes the total item count as {@code size() * pageSize()}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface Interval<T> extends Iterable<T>, Serializable {

    /**
     * @return number of items processed per interval
     */
    int pageSize();

    /**
     * @return maximum weight of a single interval
     */
    int maxWeight();

    /**
     * @return number of intervals in this {@code Interval}
     */
    int size();

    /**
     * @return total number of items across all intervals, computed as {@code size() * pageSize()}
     */
    default long dataSize() {
        long i = size();
        long j = pageSize();
        return i * j;
    }

    /**
     * Splits this interval into the given number of sub-intervals.
     *
     * @param count number of sub-intervals to create
     * @return iterable of sub-intervals
     */
    Iterable<Interval<T>> split(int count);
}
