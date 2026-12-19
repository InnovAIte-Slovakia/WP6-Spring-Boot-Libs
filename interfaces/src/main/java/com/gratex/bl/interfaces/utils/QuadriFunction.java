// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.utils;

/**
 * Functional interface for a function that accepts four arguments and produces a result.
 *
 * <p>Complements Java's built-in {@code Function} and {@code BiFunction} with a quad-ary variant.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@FunctionalInterface
public interface QuadriFunction<A, B, C, D, R> {

    /**
     * Applies this function to the given arguments.
     *
     * @param a first argument
     * @param b second argument
     * @param c third argument
     * @param d fourth argument
     * @return result of the function
     */
    R apply(A a, B b, C c, D d);
}
