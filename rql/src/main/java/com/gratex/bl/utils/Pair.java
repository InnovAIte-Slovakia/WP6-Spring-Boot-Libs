// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.utils;

import lombok.AllArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Map;

/**
 * Mutable pair of two values with value-based {@link #equals(Object)} and {@link #hashCode()}.
 *
 * <p>Components are exposed through {@code left()} and {@code right()} instead of JavaBean
 * getters so that the pair reads naturally inside stream pipelines.</p>
 *
 * @param <L> type of the left component
 * @param <R> type of the right component
 */
@Setter
@AllArgsConstructor
public class Pair<L, R> implements Serializable {

    /** Left component. */
    private L left;

    /** Right component. */
    private R right;

    /**
     * Creates a pair from a map entry, copying its key into the left component and its value into
     * the right component.
     *
     * @param e map entry to copy; must not be {@code null}
     */
    public Pair(Map.Entry<L, R> e) {
        this.left = e.getKey();
        this.right = e.getValue();
    }

    /**
     * Returns the left component.
     *
     * @return left component, possibly {@code null}
     */
    public L left() {
        return left;
    }

    /**
     * Returns the right component.
     *
     * @return right component, possibly {@code null}
     */
    public R right() {
        return right;
    }

    /**
     * Returns a human-readable representation in the form {@code (left, right)}.
     *
     * @return textual representation of this pair
     */
    @Override
    public String toString() {
        return "(" + left + ", " + right + ")";
    }

    /**
     * Computes a hash code from both components.
     *
     * @return hash code consistent with {@link #equals(Object)}
     */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((left == null) ? 0 : left.hashCode());
        result = prime * result + ((right == null) ? 0 : right.hashCode());
        return result;
    }

    /**
     * Compares this pair with another object for value equality of both components.
     *
     * @param obj object to compare with
     * @return {@code true} if {@code obj} is a {@code Pair} with components equal to those of this pair
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        Pair other = (Pair) obj;
        if (left == null) {
            if (other.left != null) {
                return false;
            }
        } else if (!left.equals(other.left)) {
            return false;
        }
        if (right == null) {
            return other.right == null;
        } else {
            return right.equals(other.right);
        }
    }
}
