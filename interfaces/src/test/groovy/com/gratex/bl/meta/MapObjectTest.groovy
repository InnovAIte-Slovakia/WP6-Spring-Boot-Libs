// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Map-contract behaviour of {@link MapObject} as seen through its {@link IMeta} backing and the
 * {@link MetaSet} / {@link MetaKeySet} / {@link MetaValues} views it exposes.
 *
 * <p>This class pins the behaviour that works today. The {@link Disabled} tests document known
 * defects (entry-set views and null handling); enable them once those are fixed.
 */
@CompileStatic
class MapObjectTest {

    @Test
    void declaredPropertiesBehaveLikeMapEntries() {
        TestEnt e = new TestEnt(null)

        e.put('name', 'x')

        assertEquals('x', e.get('name'))
        assertTrue(e.containsKey('name'))
        assertEquals(1, e.size())
        assertFalse(e.isEmpty())
        assertEquals(['name'] as Set, e.keySet() as Set)
        assertEquals(['x'] as Set, e.values() as Set)
    }

    @Test
    void additionalPropertiesBehaveLikeMapEntries() {
        TestEnt e = new TestEnt(null)

        e.put('extra', 'v')

        assertEquals('v', e.get('extra'))
        assertTrue(e.containsKey('extra'))
        assertEquals(1, e.size())
        assertEquals('v', e.getAdditionalProperties().get('extra'))
        assertEquals(['extra'] as Set, e.keySet() as Set)
        assertEquals(['v'] as Set, e.values() as Set)
    }

    @Test
    void entrySetIteratesDeclaredAndAdditionalProperties() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('extra', 'v')

        Map<String, Object> seen = new LinkedHashMap<String, Object>()
        for (Map.Entry<String, Object> entry : e.entrySet()) {
            seen.put(entry.getKey(), entry.getValue())
        }

        assertEquals(['name', 'extra'] as Set, seen.keySet())
        assertEquals('x', seen.get('name'))
        assertEquals('v', seen.get('extra'))
    }

    @Test
    void nullValueIsTreatedAsAbsent() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('age', 10L)
        assertEquals(2, e.size())

        e.put('name', null)

        assertFalse(e.containsKey('name'))
        assertFalse(e.keySet().contains('name'))
        assertEquals(1, e.size())
        assertEquals(['age'] as Set, e.keySet() as Set)
    }

    @Test
    void removeDropsADeclaredProperty() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')

        assertEquals('x', e.remove('name'))

        assertFalse(e.containsKey('name'))
        assertEquals(0, e.size())
        assertTrue(e.isEmpty())
    }

    @Test
    void clearDropsEverything() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        e.put('extra', 'v')
        assertEquals(2, e.size())

        e.clear()

        assertTrue(e.isEmpty())
        assertEquals(0, e.size())
        assertTrue(e.keySet().isEmpty())
        assertTrue(e.entrySet().isEmpty())
        assertTrue(e.values().isEmpty())
    }

    @Test
    void createEmptyReturnsAFreshInstanceOfTheSameType() {
        NoModelMapObject source = new NoModelMapObject()

        MapExt empty = source.createEmpty()

        assertNotSame(source, empty)
        assertTrue(empty instanceof NoModelMapObject)
        assertTrue(empty.isEmpty())
    }

    // ------------------------------------------------------------------
    // Known defects - enable when fixed
    // ------------------------------------------------------------------

    @Test
    void entrySetContainsMatchesAnEntryWithTheSameKeyAndValue() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        Map.Entry<String, Object> entry = e.entrySet().iterator().next()

        assertTrue(e.entrySet().contains(entry))
    }

    @Test
    void entrySetRemoveDropsAnEntryWithTheSameKeyAndValue() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')
        Map.Entry<String, Object> entry = e.entrySet().iterator().next()

        assertTrue(e.entrySet().remove(entry))

        assertFalse(e.containsKey('name'))
    }

    @Test
    void removeAdditionalPropertyLeavesNoNullEntry() {
        TestEnt e = new TestEnt(null)
        e.put('extra', 'v')

        assertEquals('v', e.remove('extra'))

        assertFalse(e.getAdditionalProperties().containsKey('extra'))
    }

    @Test
    void toStringOfAModellessObjectDoesNotThrow() {
        assertNotNull(new NoModelMapObject().toString())
    }

    @Test
    void valuesDoesNotContainNull() {
        TestEnt e = new TestEnt(null)
        e.put('name', 'x')

        assertFalse(e.values().contains(null))
    }

    /**
     * Modelless {@link MapObject} with a no-arg constructor, used to exercise {@code createEmpty}
     * and {@link MapObject#toString()}.
     */
    static class NoModelMapObject extends MapObject {

        NoModelMapObject() {
            super((DslObject) null)
        }
    }
}
