// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.utils;

/**
 * Functional interface for a function that accepts three arguments and produces a result.
 *
 * <p>Complements Java's built-in {@code Function} and {@code BiFunction} with a tri-ary variant.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@FunctionalInterface
public interface TriFunction<A, B, C, R> {

    /**
     * Applies this function to the given arguments.
     *
     * @param a first argument
     * @param b second argument
     * @param c third argument
     * @return result of the function
     */
    R apply(A a, B b, C c);
}
