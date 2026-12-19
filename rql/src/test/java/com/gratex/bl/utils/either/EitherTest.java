package com.gratex.bl.utils.either;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Behavior-pinning tests for {@link Either}, {@link Left} and {@link Right}, in source member
 * order.
 * <p>
 * The type parameters are asserted through the assigned variable types: left().map changes only
 * the left type parameter and right().map changes only the right one.
 */
public class EitherTest {

    // =====================================================================
    // Left
    // =====================================================================

    @Test
    public void leftReportsLeftAndExposesValue() {
        Left<String, Integer> left = new Left<>("L");

        assertTrue(left.isLeft());
        assertFalse(left.isRight());
        assertEquals("L", left.getLeft());
    }

    @Test
    public void noArgumentLeftHasNullValue() {
        Left<String, Integer> left = new Left<>();

        assertTrue(left.isLeft());
        assertNull(left.getLeft());
    }

    @Test
    public void leftThrowsForRightValueAndRemainsUsable() {
        Left<String, Integer> left = new Left<>("L");

        assertThrows(NoSuchElementException.class, () -> left.getRight());

        assertEquals("L", left.getLeft());
    }

    // =====================================================================
    // Right
    // =====================================================================

    @Test
    public void rightReportsRightAndExposesValue() {
        Right<String, Integer> right = new Right<>(7);

        assertTrue(right.isRight());
        assertFalse(right.isLeft());
        assertEquals(Integer.valueOf(7), right.getRight());
    }

    @Test
    public void noArgumentRightHasNullValue() {
        Right<String, Integer> right = new Right<>();

        assertTrue(right.isRight());
        assertNull(right.getRight());
    }

    @Test
    public void rightThrowsForLeftValueAndRemainsUsable() {
        Right<String, Integer> right = new Right<>(7);

        assertThrows(NoSuchElementException.class, () -> right.getLeft());

        assertEquals(Integer.valueOf(7), right.getRight());
    }

    // =====================================================================
    // left projection
    // =====================================================================

    @Test
    public void leftProjectionGetReturnsLeftValue() {
        assertEquals("L", new Left<String, Integer>("L").left().get());
    }

    @Test
    public void leftProjectionGetOnRightThrows() {
        assertThrows(NoSuchElementException.class, () -> new Right<String, Integer>(7).left().get());
    }

    // =====================================================================
    // right projection
    // =====================================================================

    @Test
    public void rightProjectionGetReturnsRightValue() {
        assertEquals(Integer.valueOf(7), new Right<String, Integer>(7).right().get());
    }

    @Test
    public void rightProjectionGetOnLeftThrows() {
        assertThrows(NoSuchElementException.class, () -> new Left<String, Integer>("L").right().get());
    }

    // =====================================================================
    // left projection map
    // =====================================================================

    @Test
    public void leftProjectionMapTransformsLeftValueAndKeepsRightType() {
        Either<Integer, Long> mapped = new Left<String, Long>("abcd")
                .left()
                .map(String::length);

        assertTrue(mapped.isLeft());
        assertEquals(Integer.valueOf(4), mapped.getLeft());
    }

    @Test
    public void leftProjectionMapOnRightReturnsSameInstance() {
        Right<String, Integer> right = new Right<>(7);

        assertSame(right, right.left().map(String::length));
    }

    // =====================================================================
    // right projection map
    // =====================================================================

    @Test
    public void rightProjectionMapTransformsRightValueAndKeepsLeftType() {
        Either<String, String> mapped = new Right<String, Integer>(7)
                .right()
                .map(i -> i.toString());

        assertTrue(mapped.isRight());
        assertEquals("7", mapped.getRight());
    }

    @Test
    public void rightProjectionMapOnLeftReturnsSameInstance() {
        Left<String, Integer> left = new Left<>("L");

        assertSame(left, left.right().map(i -> i.toString()));
    }

    // =====================================================================
    // left projection flatMap
    // =====================================================================

    @Test
    public void leftProjectionFlatMapReplacesLeftWithOppositeSide() {
        Either<String, Integer> mapped = new Left<String, Integer>("L")
                .left()
                .flatMap(s -> new Right<>(9));

        assertTrue(mapped.isRight());
        assertEquals(Integer.valueOf(9), mapped.getRight());
    }

    @Test
    public void leftProjectionFlatMapOnRightReturnsSameInstance() {
        Right<String, Integer> right = new Right<>(7);

        assertSame(right, right.left().flatMap(s -> new Right<String, Integer>(9)));
    }

    // =====================================================================
    // right projection flatMap
    // =====================================================================

    @Test
    public void rightProjectionFlatMapReplacesRightWithOppositeSide() {
        Either<String, Integer> mapped = new Right<String, Integer>(7)
                .right()
                .flatMap(i -> new Left<>("L"));

        assertTrue(mapped.isLeft());
        assertEquals("L", mapped.getLeft());
    }

    @Test
    public void rightProjectionFlatMapOnLeftReturnsSameInstance() {
        Left<String, Integer> left = new Left<>("L");

        assertSame(left, left.right().flatMap(i -> new Left<String, Integer>("L")));
    }

    // =====================================================================
    // equals
    // =====================================================================

    @Test
    public void leftWithEqualValueEqualsAndHasSameHashCode() {
        Left<String, Integer> first = new Left<>("L");
        Left<String, Integer> second = new Left<>("L");

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void rightWithEqualValueEqualsAndHasSameHashCode() {
        Right<String, Integer> first = new Right<>(7);
        Right<String, Integer> second = new Right<>(7);

        assertEquals(first, second);
        assertEquals(second, first);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    public void leftWithNullValueEqualsAnotherNullLeftAndHashesZero() {
        assertEquals(new Left<String, Integer>(null), new Left<String, Integer>(null));
        assertEquals(0, new Left<String, Integer>(null).hashCode());
    }

    @Test
    public void rightWithNullValueEqualsAnotherNullRightAndHashesZero() {
        assertEquals(new Right<String, Integer>(null), new Right<String, Integer>(null));
        assertEquals(0, new Right<String, Integer>(null).hashCode());
    }

    @Test
    public void leftWithDifferentValueIsNotEqual() {
        assertNotEquals(new Left<String, Integer>("A"), new Left<String, Integer>("B"));
    }

    @Test
    public void rightWithDifferentValueIsNotEqual() {
        assertNotEquals(new Right<String, Integer>(1), new Right<String, Integer>(2));
    }

    @Test
    public void leftWithNullValueDoesNotEqualLeftWithValue() {
        assertNotEquals(new Left<String, Integer>(null), new Left<String, Integer>("L"));
        assertNotEquals(new Left<String, Integer>("L"), new Left<String, Integer>(null));
    }

    @Test
    public void rightWithNullValueDoesNotEqualRightWithValue() {
        assertNotEquals(new Right<String, Integer>(null), new Right<String, Integer>(7));
        assertNotEquals(new Right<String, Integer>(7), new Right<String, Integer>(null));
    }

    @Test
    public void leftDoesNotEqualNullOrOtherType() {
        Left<String, Integer> left = new Left<>("L");

        assertFalse(left.equals(null));
        assertFalse(left.equals("L"));
    }

    @Test
    public void rightDoesNotEqualNullOrOtherType() {
        Right<String, Integer> right = new Right<>(7);

        assertFalse(right.equals(null));
        assertFalse(right.equals(7));
    }

    @Test
    public void leftDoesNotEqualRightWithSameValue() {
        assertFalse(new Left<String, String>("x").equals(new Right<String, String>("x")));
        assertFalse(new Right<String, String>("x").equals(new Left<String, String>("x")));
    }
}
