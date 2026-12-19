// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.ranges;

import lombok.RequiredArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Encapsulates a range of values defined by an inclusive lower bound ({@code from}) and an
 * inclusive upper bound ({@code to}).
 *
 * <p>Instances are comparable and serializable. Equality considers both endpoints, while
 * comparison returns the common result when both endpoints agree, otherwise zero.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@RequiredArgsConstructor
public class Range<T> implements Comparable<Range<T>>, Serializable {

    @Serial private static final long serialVersionUID = 1L;

    protected final T from;
    protected final T to;

    /**
     * @return lower bound of the range
     */
    public T from() {
        return from;
    }

    /**
     * @return upper bound of the range
     */
    public T to() {
        return to;
    }

    /**
     * Compares this range to another by both endpoints.
     *
     * @param o range to compare to
     * @return the common comparison result when both endpoints agree, otherwise {@code 0}
     */
    @Override
    public int compareTo(Range<T> o) {
        int a = ((Comparable) from).compareTo(o.from);
        int b = ((Comparable) to).compareTo(o.to);

        if (a == b) return a;
        return 0;
    }

    /**
     * Compares this range with another object for value equality of both endpoints.
     *
     * @param o object to compare
     * @return {@code true} if both endpoints are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Range<?> range = (Range<?>) o;
        return Objects.equals(from, range.from) &&
                Objects.equals(to, range.to);
    }

    /**
     * Computes a hash code from both endpoints.
     *
     * @return hash code consistent with {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        return Objects.hash(from, to);
    }

    /**
     * @return textual representation in the form {@code Range(<from, to>)}
     */
    @Override
    public String toString() {
        return "Range(<" + from + ", " + to + ">)";
    }
}
