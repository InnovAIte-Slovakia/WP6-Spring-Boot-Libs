// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.utils.either;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * {@link Either} variant that holds a left value.
 *
 * @param <A> type of the left value
 * @param <B> type of the (absent) right value
 */
@AllArgsConstructor
@NoArgsConstructor
public class Left<A, B> extends Either<A, B> {

    /** Wrapped left value; may be {@code null} for the no-argument constructor. */
    private A value;

    /**
     * {@inheritDoc}
     *
     * @return always {@code true}
     */
    @Override
    public boolean isLeft() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @return the wrapped left value
     */
    @Override
    public A getLeft() {
        return value;
    }

    /**
     * Compares this left value with another object for value equality.
     *
     * @param o object to compare with
     * @return {@code true} if {@code o} is a {@link Left} with an equal value
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Left<?, ?> left = (Left<?, ?>) o;

        return Objects.equals(value, left.value);
    }

    /**
     * Computes a hash code from the wrapped left value.
     *
     * @return hash code of the value, or {@code 0} when the value is {@code null}
     */
    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }
}
