// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.meta.MapObject
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.object.ObjectExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.decimal
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.oneOf
import static com.gratex.bl.dsl.DslFactory.string
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertTrue

/**
 * Behavior-pinning tests for {@link CloneUtils}: the deep-copy clone with its identity cache, the
 * create-mode cleanup that strips generated ids/parent refs/calculated values, and the
 * ObjectExt-preserving clone.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. The schema fixture at the bottom is local because only this suite
 * needs a model with a generated item id, a parent reference and calculated properties.
 */
@CompileStatic
class CloneUtilsTest {

    // =====================================================================
    // cloneForCreate
    // =====================================================================

    @Test
    void cloneForCreateStripsFrameworkKeysFromAMapExt() {
        MapExt entity = new MapExt(new DslObject())
        entity.put('_id', 'id-1')
        entity.put('_revision', 'rev-1')
        entity.put('_history', [entry: 1])
        entity.put('_events', [event: 1])
        entity.put('_eventsError', [error: 1])
        entity.put('_warning', 'warning')
        entity.put('_error', 'kept')
        entity.put('name', 'value')

        MapExt result = (MapExt) CloneUtils.cloneForCreate(entity)

        assertFalse(result.containsKey('_id'))
        assertFalse(result.containsKey('_revision'))
        assertFalse(result.containsKey('_history'))
        assertFalse(result.containsKey('_events'))
        assertFalse(result.containsKey('_eventsError'))
        assertFalse(result.containsKey('_warning'))
        assertEquals('kept', result.get('_error'))
        assertEquals('value', result.get('name'))
    }

    /**
     * QUIRK: cleanup runs only for MapExt/ListExt results, so a plain Map is cloned with all its
     * framework keys intact.
     */
    @Test
    void cloneForCreateLeavesAPlainMapUntouched() {
        Map<String, Object> entity = new LinkedHashMap<>()
        entity.put('_id', 'id-1')
        entity.put('name', 'value')

        Map result = (Map) CloneUtils.cloneForCreate(entity)

        assertEquals('id-1', result.get('_id'))
        assertEquals('value', result.get('name'))
        assertNotSame(entity, result)
    }

    @Test
    void cloneForCreateStripsGeneratedItemIdParentRefsAndCalculatedValues() {
        DslObject model = cloneModel()
        MapExt entity = entityFor(model)

        MapExt result = (MapExt) CloneUtils.cloneForCreate(entity)

        assertFalse(result.containsKey('id'))
        assertFalse(result.containsKey('parentRef'))
        assertFalse(result.containsKey('total'))
        assertEquals('A-1', result.get('plainItemId'))
        assertEquals('note', result.get('note'))
    }

    @Test
    void cloneForCreateRecursesIntoNestedMapExtValues() {
        DslObject model = cloneModel()
        MapExt entity = entityFor(model)

        MapExt result = (MapExt) CloneUtils.cloneForCreate(entity)

        MapExt detail = (MapExt) result.get('detail')
        assertNotNull(detail)
        assertFalse(detail.containsKey('detailId'))
        assertFalse(detail.containsKey('value'))
        assertEquals('text', detail.get('text'))
    }

    @Test
    void cloneForCreateRemovesEmptyNestedMaps() {
        DslObject model = cloneModel()
        MapExt entity = entityFor(model)
        entity.put('empty', new MapExt(new DslObject()))
        entity.put('emptyPlain', new LinkedHashMap())

        MapExt result = (MapExt) CloneUtils.cloneForCreate(entity)

        assertFalse(result.containsKey('empty'))
        assertFalse(result.containsKey('emptyPlain'))
    }

    @Test
    void cloneForCreateCleansItemsOfATopLevelListExt() {
        DslObject model = cloneModel()
        ListExt list = new ListExt(model)
        list.add(entityFor(model))
        list.add(entityFor(model))

        ListExt result = (ListExt) CloneUtils.cloneForCreate(list)

        assertEquals(2, result.size())
        for (Object item in result) {
            MapExt cleaned = (MapExt) item
            assertFalse(cleaned.containsKey('id'))
            assertFalse(cleaned.containsKey('parentRef'))
            assertFalse(cleaned.containsKey('total'))
            assertEquals('note', cleaned.get('note'))
        }
    }

    @Test
    void cloneForCreateCleansItemsOfAListExtStoredOnAMapExt() {
        DslObject model = cloneModel()
        ListExt rows = new ListExt(model)
        rows.add(entityFor(model))
        MapExt holder = new MapExt(model)
        holder.put('rows', rows)

        MapExt result = (MapExt) CloneUtils.cloneForCreate(holder)

        ListExt cleanedRows = (ListExt) result.get('rows')
        assertEquals(1, cleanedRows.size())
        MapExt cleaned = (MapExt) cleanedRows.getFirst()
        assertFalse(cleaned.containsKey('id'))
        assertEquals('note', cleaned.get('note'))
    }

    // =====================================================================
    // removeIdRecursiveMap
    // =====================================================================

    @Test
    void removeIdRecursiveMapMutatesTheEntityInPlace() {
        DslObject model = cloneModel()
        MapExt entity = entityFor(model)

        CloneUtils.removeIdRecursiveMap(entity)

        assertFalse(entity.containsKey('id'))
        assertFalse(entity.containsKey('parentRef'))
        assertFalse(entity.containsKey('total'))
        assertEquals('note', entity.get('note'))
    }

    @Test
    void removeIdRecursiveMapAlsoDropsEmptyNestedMapsAfterRecursion() {
        DslObject model = cloneModel()
        MapExt entity = new MapExt(model)
        MapExt detail = new MapExt(detailModel(model))
        detail.put('detailId', 'D-1')
        detail.put('value', 1)
        detail.put('text', 'text')
        entity.put('detail', detail)
        MapExt empty = new MapExt(detailModel(model))
        empty.put('detailId', 'D-2')
        entity.put('emptyDetail', empty)

        CloneUtils.removeIdRecursiveMap(entity)

        MapExt kept = (MapExt) entity.get('detail')
        assertEquals('text', kept.get('text'))
        assertFalse(entity.containsKey('emptyDetail'))
    }

    // =====================================================================
    // clone
    // =====================================================================

    @Test
    void cloneReturnsScalarsAndNullUnchanged() {
        assertNull(CloneUtils.clone(null))
        assertSame('text', CloneUtils.clone('text'))
        assertSame(Integer.valueOf(7), CloneUtils.clone(Integer.valueOf(7)))
    }

    @Test
    void cloneOfAPlainMapReturnsAnIndependentLinkedHashMap() {
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('a', 1)
        source.put('nested', [b: 2])

        Map cloned = (Map) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertTrue(cloned instanceof LinkedHashMap)
        assertEquals(1, cloned.get('a'))
        assertEquals([b: 2], cloned.get('nested'))
        assertNotSame(source.get('nested'), cloned.get('nested'))
    }

    @Test
    void cloneOfAPlainListReturnsAnIndependentLinkedList() {
        List<Object> source = new ArrayList<>()
        source.add('a')
        source.add([b: 2])

        List cloned = (List) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertEquals(LinkedList, cloned.getClass())
        assertEquals('a', cloned.get(0))
        assertNotSame(source.get(1), cloned.get(1))
    }

    @Test
    void cloneOfAPlainSetReturnsAnIndependentHashSet() {
        Set<String> source = new LinkedHashSet<>(['a', 'b'])

        Set cloned = (Set) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertEquals(HashSet, cloned.getClass())
        assertEquals(source, cloned)
    }

    @Test
    void cloneOfAMapExtKeepsTheModelAndDeepCopiesContent() {
        DslObject model = cloneModel()
        MapExt source = entityFor(model)

        MapExt cloned = (MapExt) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertSame(model, cloned.getModel())
        assertEquals('A-1', cloned.get('id'))
        assertNotSame(source.get('detail'), cloned.get('detail'))
        assertEquals('text', ((MapExt) cloned.get('detail')).get('text'))
    }

    @Test
    void cloneOfAListExtKeepsTheModelAndDeepCopiesItems() {
        DslObject model = cloneModel()
        ListExt source = new ListExt(model)
        source.add(entityFor(model))

        ListExt cloned = (ListExt) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertSame(model, cloned.getModel())
        assertEquals(1, cloned.size())
        assertNotSame(source.getFirst(), cloned.getFirst())
        assertEquals('note', ((MapExt) cloned.getFirst()).get('note'))
    }

    @Test
    void clonePreservesSharedReferencesAsASharedClone() {
        Map<String, Object> child = new LinkedHashMap<>()
        child.put('a', 1)
        Map<String, Object> parent = new LinkedHashMap<>()
        parent.put('left', child)
        parent.put('right', child)

        Map cloned = (Map) CloneUtils.clone(parent)

        assertSame(cloned.get('left'), cloned.get('right'))
        assertNotSame(child, cloned.get('left'))
    }

    @Test
    void cloneOfASharedListReusesTheCachedClone() {
        List<Object> child = new LinkedList<>()
        child.add('a')
        Map<String, Object> parent = new LinkedHashMap<>()
        parent.put('left', child)
        parent.put('right', child)

        Map cloned = (Map) CloneUtils.clone(parent)

        assertSame(cloned.get('left'), cloned.get('right'))
        assertNotSame(child, cloned.get('left'))
        assertEquals(LinkedList, cloned.get('left').getClass())
    }

    @Test
    void cloneOfASharedSetReusesTheCachedClone() {
        Set<String> child = new LinkedHashSet<>(['a'])
        Map<String, Object> parent = new LinkedHashMap<>()
        parent.put('left', child)
        parent.put('right', child)

        Map cloned = (Map) CloneUtils.clone(parent)

        assertSame(cloned.get('left'), cloned.get('right'))
        assertNotSame(child, cloned.get('left'))
        assertEquals(HashSet, cloned.get('left').getClass())
    }

    @Test
    void cloneOfASelfReferencingMapPointsTheCycleAtTheClone() {
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('name', 'cycle')
        source.put('self', source)

        Map cloned = (Map) CloneUtils.clone(source)

        assertNotSame(source, cloned)
        assertSame(cloned, cloned.get('self'))
    }

    @Test
    void cloneWithoutCachesStillBuildsAnIndependentCopy() {
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('a', 1)

        Map cloned = (Map) CloneUtils.clone(source, null, null, null)

        assertNotSame(source, cloned)
        assertEquals(1, cloned.get('a'))
    }

    @Test
    void cloneWithASharedCacheReturnsThePreviouslyClonedInstance() {
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('a', 1)
        Map<Integer, List<CloneUtils.CloneTree>> maps = new HashMap<>()
        Map<Integer, List<CloneUtils.CloneTree>> lists = new HashMap<>()
        Map<Integer, List<CloneUtils.CloneTree>> sets = new HashMap<>()

        Map first = (Map) CloneUtils.clone(source, maps, lists, sets)
        Map second = (Map) CloneUtils.clone(source, maps, lists, sets)

        assertSame(first, second)
    }

    @Test
    void cloneOfAComplexNestedStructureCopiesEveryContainerKind() {
        Map<String, Object> source = new LinkedHashMap<>()
        source.put('list', [1, 2])
        source.put('set', new LinkedHashSet<>(['x']))

        Map cloned = (Map) CloneUtils.clone(source)

        assertEquals(LinkedList, cloned.get('list').getClass())
        assertEquals(HashSet, cloned.get('set').getClass())
        assertEquals([1, 2], cloned.get('list'))
        assertEquals(['x'] as Set, cloned.get('set'))
    }

    // =====================================================================
    // createMap / createList
    // =====================================================================

    @Test
    void createMapOfAMapExtReturnsAnEmptyMapWithTheSameModel() {
        DslObject model = cloneModel()

        Map created = CloneUtils.createMap(new MapExt(model))

        assertTrue(created instanceof MapExt)
        assertSame(model, ((MapExt) created).getModel())
        assertTrue(created.isEmpty())
    }

    @Test
    void createMapOfAPlainMapReturnsAnEmptyLinkedHashMap() {
        Map created = CloneUtils.createMap([a: 1])

        assertEquals(LinkedHashMap, created.getClass())
        assertTrue(created.isEmpty())
    }

    @Test
    void createListOfAListExtReturnsAnEmptyListWithTheSameModel() {
        DslObject model = cloneModel()

        List created = CloneUtils.createList(new ListExt(model))

        assertTrue(created instanceof ListExt)
        assertSame(model, ((ListExt) created).getModel())
        assertTrue(created.isEmpty())
    }

    @Test
    void createListOfAPlainListReturnsAnEmptyLinkedList() {
        List created = CloneUtils.createList([1, 2])

        assertEquals(LinkedList, created.getClass())
        assertTrue(created.isEmpty())
    }

    // =====================================================================
    // CloneTree
    // =====================================================================

    @Test
    void cloneTreeStoresOriginalAndClone() {
        Object orig = new Object()
        Object cloned = new Object()

        CloneUtils.CloneTree tree = new CloneUtils.CloneTree(orig, cloned)

        assertSame(orig, tree.orig)
        assertSame(cloned, tree.cloned)
    }

    // =====================================================================
    // containsNative
    // =====================================================================

    @Test
    void containsNativeIsTrueForAMapObjectItself() {
        assertTrue(CloneUtils.containsNative(new StubMapObject()))
    }

    @Test
    void containsNativeIsFalseForPlainMapsAndLists() {
        assertFalse(CloneUtils.containsNative(new MapExt(new DslObject())))
        assertFalse(CloneUtils.containsNative(new ListExt((DslObject) null)))
    }

    @Test
    void containsNativeFindsANativeNestedInAMapExt() {
        MapExt holder = new MapExt(new DslObject())
        holder.put('child', new StubMapObject())

        assertTrue(CloneUtils.containsNative(holder))
    }

    @Test
    void containsNativeFindsANativeNestedInAListExt() {
        ListExt holder = new ListExt((DslObject) null)
        holder.add(new StubMapObject())

        assertTrue(CloneUtils.containsNative(holder))
    }

    // =====================================================================
    // cloneToExt
    // =====================================================================

    @Test
    void cloneToExtOfAMapExtRebuildsTheMapAndClonesNestedObjects() {
        DslObject model = cloneModel()
        MapExt source = entityFor(model)

        MapExt cloned = CloneUtils.cloneToExt(source)

        assertNotSame(source, cloned)
        assertSame(model, cloned.getModel())
        assertNotSame(source.get('detail'), cloned.get('detail'))
        assertEquals('text', ((MapExt) cloned.get('detail')).get('text'))
        assertSame(source.get('note'), cloned.get('note'))
    }

    @Test
    void cloneToExtOfAListExtWithAnObjectModelClonesItsItems() {
        DslObject model = cloneModel()
        ListExt source = new ListExt(model)
        source.add(entityFor(model))

        ListExt cloned = CloneUtils.cloneToExt(source)

        assertNotSame(source, cloned)
        assertSame(model, cloned.getModel())
        assertEquals(1, cloned.size())
        assertNotSame(source.getFirst(), cloned.getFirst())
        assertSame(model, ((MapExt) cloned.getFirst()).getModel())
    }

    @Test
    void cloneToExtOfAListExtWithAOneOfModelKeepsTheOneOfModel() {
        DslObject arm = cloneModel()
        DslOneOf oneOf = oneOf(arm)
        ListExt source = new ListExt(oneOf)
        source.add(entityFor(arm))

        ListExt cloned = CloneUtils.cloneToExt(source)

        assertNotSame(source, cloned)
        assertSame(oneOf, cloned.getModel())
        assertEquals(1, cloned.size())
        assertNotSame(source.getFirst(), cloned.getFirst())
    }

    @Test
    void cloneToExtReturnsANonExtObjectExtUnchanged() {
        FakeExt value = new FakeExt()

        assertSame(value, CloneUtils.cloneToExt(value))
    }

    // =====================================================================
    // local fixtures (one-off: generated id + parent ref + calculated props)
    // =====================================================================

    private static DslObject cloneModel() {
        object([
                id         : string().itemId().generated(),
                plainItemId: string().itemId(),
                parentRef  : string().parentRef(),
                total      : decimal().calculated(),
                note       : string(),
                detail     : object([
                        detailId: string().itemId().generated(),
                        value   : string().calculated(),
                        text    : string(),
                ]),
        ]).json(false).build()
    }

    private static DslObject detailModel(DslObject model) {
        (DslObject) model.getObjectProperties().get('detail')
    }

    private static MapExt entityFor(DslObject model) {
        MapExt entity = new MapExt(model)
        entity.put('id', 'A-1')
        entity.put('plainItemId', 'A-1')
        entity.put('parentRef', 'P-1')
        entity.put('total', new BigDecimal('10'))
        entity.put('note', 'note')

        MapExt detail = new MapExt(detailModel(model))
        detail.put('detailId', 'D-1')
        detail.put('value', 1)
        detail.put('text', 'text')
        entity.put('detail', detail)
        entity
    }

    /** Bare MapObject stub: the meta template is runtime-compiled by MetaCompiler. */
    static class StubMapObject extends MapObject {
        StubMapObject() {
            super((DslObject) null)
        }
    }

    /** Minimal ObjectExt that is neither a Map nor a List, for the cloneToExt fallback. */
    static class FakeExt implements ObjectExt {
        @Override
        DslModelItem getModel() {
            null
        }
    }
}
