// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.utils.either;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * {@link Either} variant that holds a right value.
 *
 * @param <A> type of the (absent) left value
 * @param <B> type of the right value
 */
@AllArgsConstructor
@NoArgsConstructor
public class Right<A, B> extends Either<A, B> {

    /** Wrapped right value; may be {@code null} for the no-argument constructor. */
    private B value;

    /**
     * {@inheritDoc}
     *
     * @return always {@code true}
     */
    @Override
    public boolean isRight() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * @return the wrapped right value
     */
    @Override
    public B getRight() {
        return value;
    }

    /**
     * Compares this right value with another object for value equality.
     *
     * @param o object to compare with
     * @return {@code true} if {@code o} is a {@link Right} with an equal value
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Right<?, ?> right = (Right<?, ?>) o;

        return Objects.equals(value, right.value);
    }

    /**
     * Computes a hash code from the wrapped right value.
     *
     * @return hash code of the value, or {@code 0} when the value is {@code null}
     */
    @Override
    public int hashCode() {
        return value != null ? value.hashCode() : 0;
    }
}
