// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.utils;

import java.util.function.Consumer;

/**
 * Minimal abstraction over a source of elements that can be consumed with a {@link Consumer}.
 *
 * <p>Unlike {@link Iterable}, this interface exposes only a terminal {@code forEach} operation,
 * which keeps wrappers from leaking their underlying iteration model.</p>
 *
 * @param <T> type of the traversed elements
 */
@FunctionalInterface
public interface Traversable<T> {

    /**
     * Passes every element of this traversable to the supplied consumer.
     *
     * @param block consumer invoked once per element; must not be {@code null}
     */
    void forEach(Consumer<? super T> block);

    /**
     * Creates a {@link Traversable} that delegates iteration to the supplied {@link Iterable}.
     *
     * @param i source iterable to delegate to
     * @param <T> element type
     * @return traversable backed by {@code i}
     */
    static <T> Traversable<T> traversable(final Iterable<T> i) {
        return new Traversable<T>() {
            /**
             * {@inheritDoc}
             */
            @Override
            public void forEach(Consumer<? super T> block) {
                i.forEach(block);
            }
        };
    }

}
