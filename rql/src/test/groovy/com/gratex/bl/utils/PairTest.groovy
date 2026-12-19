package com.gratex.bl.utils

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

import java.util.AbstractMap.SimpleEntry

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link Pair}, in source member order.
 *
 * Exact hashCode values are recorded observed behavior (the deterministic 31-based combination),
 * not a published API contract; they exist to catch an accidental rewrite changing the formula.
 */
@CompileStatic
class PairTest {

    // =====================================================================
    // setLeft
    // =====================================================================

    @Test
    void setLeftReplacesOnlyLeftComponent() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        pair.setLeft('z')

        assertEquals('z', pair.left())
        assertEquals('b', pair.right())
    }

    @Test
    void setLeftAcceptsNull() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        pair.setLeft(null)

        assertNull(pair.left())
        assertEquals('b', pair.right())
    }

    // =====================================================================
    // setRight
    // =====================================================================

    @Test
    void setRightReplacesOnlyRightComponent() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        pair.setRight('z')

        assertEquals('a', pair.left())
        assertEquals('z', pair.right())
    }

    @Test
    void setRightAcceptsNull() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        pair.setRight(null)

        assertEquals('a', pair.left())
        assertNull(pair.right())
    }

    // =====================================================================
    // Pair(L, R)
    // =====================================================================

    @Test
    void constructorStoresLeftAndRightComponents() {
        Object left = new Object()
        Object right = new Object()

        Pair<Object, Object> pair = new Pair<Object, Object>(left, right)

        assertSame(left, pair.left())
        assertSame(right, pair.right())
    }

    @Test
    void constructorAllowsNullComponents() {
        Pair<String, String> pair = new Pair<String, String>(null, null)

        assertNull(pair.left())
        assertNull(pair.right())
    }

    // =====================================================================
    // Pair(Map.Entry)
    // =====================================================================

    @Test
    void entryConstructorMapsKeyToLeftAndValueToRight() {
        String key = 'key'
        String value = 'value'
        Map.Entry<String, String> entry = new SimpleEntry<String, String>(key, value)

        Pair<String, String> pair = new Pair<String, String>(entry)

        assertSame(key, pair.left())
        assertSame(value, pair.right())
    }

    @Test
    void entryConstructorRejectsNullEntry() {
        assertThrows(NullPointerException) {
            new Pair<String, String>((Map.Entry<String, String>) null)
        }
    }

    // =====================================================================
    // left and right
    // =====================================================================

    @Test
    void leftReturnsComponentAssignedByConstructor() {
        assertEquals('a', new Pair<String, String>('a', 'b').left())
    }

    @Test
    void rightReturnsComponentAssignedByConstructor() {
        assertEquals('b', new Pair<String, String>('a', 'b').right())
    }

    // =====================================================================
    // toString
    // =====================================================================

    @Test
    void toStringFormatsComponentsAsParenthesizedPair() {
        assertEquals('(L, R)', new Pair<String, String>('L', 'R').toString())
    }

    @Test
    void toStringRendersNullComponentsAsLiteralNull() {
        assertEquals('(null, null)', new Pair<String, String>(null, null).toString())
    }

    @Test
    void toStringUsesComponentToString() {
        assertEquals('(1, x)', new Pair<Integer, String>(1, 'x').toString())
    }

    // =====================================================================
    // hashCode
    // =====================================================================

    @Test
    void hashCodeIsEqualForPairsWithEqualValues() {
        assertEquals(new Pair<String, String>('a', 'b').hashCode(), new Pair<String, String>('a', 'b').hashCode())
    }

    @Test
    void hashCodeRecordsObservedValueForNonNullComponents() {
        assertEquals(4066, new Pair<String, String>('a', 'b').hashCode())
    }

    @Test
    void hashCodeRecordsObservedValueForNullLeftComponent() {
        assertEquals(1059, new Pair<String, String>(null, 'b').hashCode())
    }

    @Test
    void hashCodeRecordsObservedValueForNullRightComponent() {
        assertEquals(3968, new Pair<String, String>('a', null).hashCode())
    }

    @Test
    void hashCodeOfBothNullComponentsIsStable() {
        assertEquals(961, new Pair<String, String>(null, null).hashCode())
        assertEquals(new Pair<String, String>(null, null).hashCode(), new Pair<String, String>(null, null).hashCode())
    }

    // =====================================================================
    // equals
    // =====================================================================

    @Test
    void equalsReturnsTrueForSameInstance() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        assertTrue(pair.equals(pair))
    }

    @Test
    void equalsReturnsFalseForNullArgument() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        assertFalse(pair.equals(null))
    }

    @Test
    void equalsReturnsFalseForNonPairObject() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')

        assertFalse(pair.equals('(a, b)'))
    }

    @Test
    void equalsReturnsFalseForSubclassWithEqualValues() {
        Pair<String, String> pair = new Pair<String, String>('a', 'b')
        Pair<String, String> subclass = new PairSubclass<String, String>('a', 'b')

        assertFalse(pair.equals(subclass))
        assertFalse(subclass.equals(pair))
    }

    @Test
    void equalsReturnsTrueForPairsWithEqualValues() {
        Pair<String, String> first = new Pair<String, String>('a', 'b')
        Pair<String, String> second = new Pair<String, String>('a', 'b')

        assertTrue(first.equals(second))
        assertTrue(second.equals(first))
    }

    @Test
    void equalsReturnsFalseWhenLeftComponentsDiffer() {
        assertFalse(new Pair<String, String>('a', 'b').equals(new Pair<String, String>('z', 'b')))
    }

    @Test
    void equalsReturnsFalseWhenRightComponentsDiffer() {
        assertFalse(new Pair<String, String>('a', 'b').equals(new Pair<String, String>('a', 'z')))
    }

    @Test
    void equalsReturnsTrueWhenBothComponentsAreNull() {
        assertTrue(new Pair<String, String>(null, null).equals(new Pair<String, String>(null, null)))
    }

    @Test
    void equalsReturnsTrueWhenNullLeftComponentsMatch() {
        assertTrue(new Pair<String, String>(null, 'b').equals(new Pair<String, String>(null, 'b')))
    }

    @Test
    void equalsReturnsTrueWhenNullRightComponentsMatch() {
        assertTrue(new Pair<String, String>('a', null).equals(new Pair<String, String>('a', null)))
    }

    @Test
    void equalsReturnsFalseWhenLeftIsNullAndOtherIsNot() {
        assertFalse(new Pair<String, String>(null, 'b').equals(new Pair<String, String>('a', 'b')))
    }

    @Test
    void equalsReturnsFalseWhenRightIsNullAndOtherIsNot() {
        assertFalse(new Pair<String, String>('a', null).equals(new Pair<String, String>('a', 'b')))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static class PairSubclass<L, R> extends Pair<L, R> {

        PairSubclass(L left, R right) {
            super(left, right)
        }
    }
}
