package com.gratex.bl.utils

import groovy.transform.CompileStatic

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for the {@link Traversable} factory.
 */
@CompileStatic
class TraversableTest {

    @Test
    void traversableVisitsEveryElementInIterationOrder() {
        List<String> seen = []

        Traversable.traversable(['a', 'b', 'c']).forEach { String s -> seen.add(s) }

        assertEquals(['a', 'b', 'c'], seen)
    }

    @Test
    void traversableOfEmptyIterableVisitsNothing() {
        List<String> seen = []

        Traversable.traversable([]).forEach { String s -> seen.add(s) }

        assertTrue(seen.isEmpty())
    }

    @Test
    void traversableAcceptsPlainIterable() {
        Iterable<Integer> iterable = new LinkedHashSet<Integer>([1, 2, 3])
        List<Integer> seen = []

        Traversable.traversable(iterable).forEach { Integer i -> seen.add(i) }

        assertEquals([1, 2, 3], seen)
    }
}
