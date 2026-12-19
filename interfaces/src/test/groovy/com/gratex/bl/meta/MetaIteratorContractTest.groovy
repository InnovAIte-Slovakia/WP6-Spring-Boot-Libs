// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta

import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.NoSuchElementException

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behaviour-pinning tests for the iterators returned by {@link MetaKeySet}, {@link MetaSet} and
 * {@link MetaValues} through {@link MapObject#keySet()}, {@link MapObject#entrySet()} and
 * {@link MapObject#values()}.
 *
 * <p>The iterators follow the {@link java.util.Iterator} contract: {@code next()} throws
 * {@link NoSuchElementException} when exhausted and {@code remove()} throws
 * {@link IllegalStateException} when {@code next()} has not been called or when {@code remove()}
 * was already called after the last {@code next()}. Removal delegates to
 * {@link MapObject#remove(Object)}, so it also drops additional-property entries.</p>
 *
 * <p>Iteration order is not part of the contract (the generated {@code properties()} array comes
 * from a hash map), so the tests compare sets and maps rather than ordered lists.</p>
 */
@CompileStatic
class MetaIteratorContractTest {

    // =====================================================================
    // iterator content
    // =====================================================================

    @Test
    void keySetIteratorYieldsNonNullDeclaredAndAdditionalKeys() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)
        e.put('extra', 'v')
        e.put('name', null)

        List<String> keys = new ArrayList<String>(e.keySet())

        assertEquals(['age', 'extra'] as Set, keys as Set)
        assertEquals(2, keys.size())
    }

    @Test
    void valuesIteratorYieldsNonNullValues() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)
        e.put('extra', 'v')
        e.put('name', null)

        List<Object> values = new ArrayList<Object>(e.values())

        assertEquals([10L, 'v'] as Set, values as Set)
        assertEquals(2, values.size())
    }

    @Test
    void entrySetIteratorYieldsKeyValuePairs() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)
        e.put('extra', 'v')
        e.put('name', null)

        Map<String, Object> seen = new LinkedHashMap<String, Object>()
        for (Map.Entry<String, Object> entry : e.entrySet()) {
            seen.put(entry.getKey(), entry.getValue())
        }

        assertEquals(['age': 10L, 'extra': 'v'], seen)
    }

    @Test
    void emptyObjectIteratorsHaveNoElements() {
        TestEnt e = new TestEnt(null)

        assertFalse(e.keySet().iterator().hasNext())
        assertFalse(e.values().iterator().hasNext())
        assertFalse(e.entrySet().iterator().hasNext())
    }

    // =====================================================================
    // iterator removal
    // =====================================================================

    @Test
    void keySetIteratorRemoveClearsDeclaredProperty() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)

        Iterator<String> iterator = e.keySet().iterator()
        boolean removed = false
        while (iterator.hasNext()) {
            if ('name' == iterator.next()) {
                iterator.remove()
                removed = true
            }
        }

        assertTrue(removed)
        assertFalse(e.containsKey('name'))
        assertTrue(e.containsKey('age'))
        assertEquals(1, e.keySet().size())
    }

    @Test
    void valuesIteratorRemoveClearsDeclaredProperty() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)

        Iterator<Object> iterator = e.values().iterator()
        boolean removed = false
        while (iterator.hasNext()) {
            if ('x'.equals(iterator.next())) {
                iterator.remove()
                removed = true
            }
        }

        assertTrue(removed)
        assertFalse(e.containsKey('name'))
        assertTrue(e.containsKey('age'))
        assertEquals(1, e.values().size())
    }

    @Test
    void entrySetIteratorRemoveClearsDeclaredProperty() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)

        Iterator<Map.Entry<String, Object>> iterator = e.entrySet().iterator()
        boolean removed = false
        while (iterator.hasNext()) {
            if ('name' == iterator.next().getKey()) {
                iterator.remove()
                removed = true
            }
        }

        assertTrue(removed)
        assertFalse(e.containsKey('name'))
        assertTrue(e.containsKey('age'))
        assertEquals(1, e.entrySet().size())
    }

    @Test
    void keySetIteratorRemoveDropsAdditionalEntry() {
        TestEnt e = new TestEnt(null)
        e.put('extra', 'v')

        Iterator<String> iterator = e.keySet().iterator()
        assertEquals('extra', iterator.next())
        iterator.remove()

        assertFalse(e.containsKey('extra'))
        assertFalse(e.getAdditionalProperties().containsKey('extra'))
        assertNull(e.get('extra'))
    }

    // =====================================================================
    // iterator contract errors
    // =====================================================================

    @Test
    void keySetNextOnExhaustedIteratorThrowsNoSuchElementException() {
        TestEnt e = new TestEnt(null)
        Iterator<String> iterator = e.keySet().iterator()
        assertFalse(iterator.hasNext())

        assertThrows(NoSuchElementException) {
            iterator.next()
        }
    }

    @Test
    void entrySetNextOnExhaustedIteratorThrowsNoSuchElementException() {
        TestEnt e = new TestEnt(null)
        Iterator<Map.Entry<String, Object>> iterator = e.entrySet().iterator()
        assertFalse(iterator.hasNext())

        assertThrows(NoSuchElementException) {
            iterator.next()
        }
    }

    @Test
    void valuesNextOnExhaustedIteratorThrowsNoSuchElementException() {
        TestEnt e = new TestEnt(null)
        e.put('age', 10L)
        Iterator<Object> iterator = e.values().iterator()

        assertEquals(10L, iterator.next())
        assertFalse(iterator.hasNext())

        assertThrows(NoSuchElementException) {
            iterator.next()
        }
    }

    @Test
    void removeBeforeNextThrowsIllegalStateException() {
        TestEnt e = new TestEnt(null)
        e.put('age', 10L)
        Iterator<String> iterator = e.keySet().iterator()

        assertThrows(IllegalStateException) {
            iterator.remove()
        }
    }
}
