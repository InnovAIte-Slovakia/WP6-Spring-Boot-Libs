// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslRuleType
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Consumer
import java.util.function.Function

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*
import static org.mockito.Mockito.*

/**
 * Characterization (pinning) tests for {@link ObjectTraverse}, written as the safety net for the
 * planned Groovy-to-Java rewrite of the class.
 *
 * Every test pins the OBSERVED contract of the current implementation. QUIRK-marked tests document
 * non-obvious but established behaviors that must survive the rewrite unchanged; they are not bug
 * claims and may only change together with a deliberate production behavior change.
 *
 * Models for the standard project tree come from the shared test-support fixtures (DslTestModels,
 * DslTestValues). Scenario-specific models live in the fixture section at the bottom of this file.
 */
@CompileStatic
class ObjectTraverseTest {

    // =====================================================================
    // configuration
    // =====================================================================

    @Test
    void fluentConfigurationReturnsTheSameTraverseAndStoresTheFlags() {
        DslObject model = simpleModel()
        ObjectTraverse traverse = new ObjectTraverse(model)
        Function<RuleContext, Object> body = capture([], null)

        assertSame(traverse, traverse.removeNull())
        assertSame(traverse, traverse.removeByModel())
        assertSame(traverse, traverse.ruleType(DslRuleType.saveRule))
        assertSame(traverse, traverse.closure(body))
        assertSame(model, traverse.getModel())
        assertTrue(traverse.isRemoveNull())
        assertTrue(traverse.isRemoveByModel())
        assertEquals(DslRuleType.saveRule, traverse.getRuleType())
        assertSame(body, traverse.getClosure())
    }

    @Test
    void defaultTraverseKeepsNullsUnknownsAndRawContainers() {
        DslObject model = simpleModel()
        MapExt details = new MapExt(objectMeta(model, 'details')).tap {
            put('id', 'D1')
            put('note', null)
            put('extra', 'x')
        }
        Map<String, Object> rawUnknown = [a: 1] as Map<String, Object>
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
            put('details', details)
            put('rawUnknown', rawUnknown)
        }

        traverseEntity(model, entity, new ObjectTraverse(model))

        assertEquals('P1', entity.get('code'))
        assertTrue(entity.containsKey('name'))
        assertNull(entity.get('name'))
        assertSame(details, entity.get('details'))
        assertEquals([id: 'D1', note: null, extra: 'x'] as Map<String, Object>, details)
        assertSame(rawUnknown, entity.get('rawUnknown'))
        assertEquals([a: 1] as Map<String, Object>, rawUnknown)
    }

    @Test
    void removeMarkerIsAnIdentitySingletonThatRejectsCopying() {
        assertSame(ObjectTraverse.ReturnValue.REMOVE, ObjectTraverse.ReturnValue.REMOVE)
        assertTrue(ObjectTraverse.ReturnValue.REMOVE instanceof DslModelItem)
        assertThrows(UnsupportedOperationException) {
            ObjectTraverse.ReturnValue.REMOVE.copy()
        }
    }

    @Test
    void plainRootMapIsNotConvertedBecauseTheParentIsNotAMapExt() {
        DslObject model = simpleModel()
        Map<String, Object> root = new LinkedHashMap<String, Object>()
        Map<String, Object> details = [id: 'D1', note: 'n'] as Map<String, Object>
        root.put('code', 'P1')
        root.put('details', details)
        MapExt entity = new MapExt(model)

        new ObjectTraverse(model).apply((TransactionContext) null, root, entity)

        assertSame(details, root.get('details'))
        assertFalse(details instanceof MapExt)
        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, details)
    }

    // =====================================================================
    // closure traversal order
    // =====================================================================

    @Test
    void postOrderClosureVisitsChildrenBeforeParentsAndRootLast() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertEquals([
                '$.code',
                '$.name',
                '$.flag',
                '$.details.id',
                '$.details.note',
                '$.details',
                '$.tags[0]',
                '$.tags[1]',
                '$.tags',
                '$.items[0].itemId',
                '$.items[0].label',
                '$.items[0]',
                '$.items[1].itemId',
                '$.items[1].label',
                '$.items[1]',
                '$.items',
                '$',
        ], calls*.path)
        assertEquals([
                'DslProperty', 'DslProperty', 'DslProperty',
                'DslProperty', 'DslProperty', 'DslObject',
                'DslProperty', 'DslProperty', 'DslArray',
                'DslProperty', 'DslProperty', 'DslObject',
                'DslProperty', 'DslProperty', 'DslObject',
                'DslArray', 'DslObject',
        ], calls*.metaType)
        assertEquals('$', calls.last().name)
        assertSame(model, calls.last().meta)
        assertTrue(calls.every { Call c -> c.schemaType == JsonSchemaGenerator.SchemaType.create })
    }

    @Test
    void preOrderClosureVisitsRootFirstAndParentsBeforeChildren() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).closure(capture(calls, null))
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertEquals([
                '$',
                '$.code',
                '$.name',
                '$.flag',
                '$.details',
                '$.details.id',
                '$.details.note',
                '$.tags',
                '$.tags[0]',
                '$.tags[1]',
                '$.items',
                '$.items[0]',
                '$.items[0].itemId',
                '$.items[0].label',
                '$.items[1]',
                '$.items[1].itemId',
                '$.items[1].label',
        ], calls*.path)
    }

    @Test
    void closureSeesNamesValuesAndMetadataOfTheCurrentNode() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        Call code = calls.find { Call c -> c.path == '$.code' }
        assertEquals('code', code.name)
        assertEquals('P1', code.value)
        assertSame(((DslObject) model).selectOne('code'), code.meta)
        assertEquals('code', code.propertyId)

        Call details = calls.find { Call c -> c.path == '$.details' }
        assertEquals('details', details.name)
        assertSame(objectMeta(model, 'details'), details.meta)
        assertSame(entity.get('details'), details.value)

        Call tags = calls.find { Call c -> c.path == '$.tags' }
        assertSame(arrayMeta(model, 'tags'), tags.meta)
        assertSame(entity.get('tags'), tags.value)
    }

    @Test
    void closureCanReplaceScalarObjectAndCollectionProperties() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        DslObject detailsMeta = objectMeta(model, 'details')
        MapExt replacementDetails = new MapExt(detailsMeta).tap {
            put('id', 'D2')
            put('note', 'replaced')
        }
        List<MapExt> replacementItems = [
                new MapExt(arrayItemMeta(model, 'items')).tap { put('itemId', 'I9'); put('label', 'L9') },
        ]
        Function<RuleContext, Object> body = { RuleContext c ->
            switch (c.name) {
                case 'name':
                    return 'Beta'
                case 'flag':
                    return false
                case 'tags':
                    return ['x', 'y'] as List
                case 'details':
                    return replacementDetails
                case 'items':
                    return replacementItems
            }
            return null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        assertEquals('Beta', entity.get('name'))
        assertEquals(false, entity.get('flag'))
        assertSame(replacementDetails, entity.get('details'))
        assertEquals(['x', 'y'] as List, entity.get('tags'))
        assertSame(replacementItems, entity.get('items'))
    }

    /** QUIRK: an EMPTY container returned from the closure is treated as "no result" for a property. */
    @Test
    void closureReturningEmptyContainersIsIgnoredForProperties() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Object originalDetails = entity.get('details')
        Object originalTags = entity.get('tags')
        Function<RuleContext, Object> body = { RuleContext c ->
            if (c.name == 'details')
                return [:] as Map
            if (c.name == 'tags')
                return [] as List
            return null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        assertSame(originalDetails, entity.get('details'))
        assertSame(originalTags, entity.get('tags'))
        assertFalse(((Map) entity.get('details')).isEmpty())
        assertEquals(2, ((List) entity.get('tags')).size())
    }

    /** QUIRK: for an array ITEM an empty map returned from the closure does replace the item. */
    @Test
    void closureReturningEmptyMapReplacesArrayItem() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Function<RuleContext, Object> body = { RuleContext c ->
            if (c.path == '$.items[0]')
                return [:] as Map
            return null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        List items = (List) entity.get('items')
        assertEquals(2, items.size())
        assertEquals([:] as Map, items.get(0))
        assertEquals('L2', ((Map) items.get(1)).get('label'))
    }

    @Test
    void applyClosureClearsMapsAndCollectionsButIgnoresScalarsOnRemove() {
        ObjectTraverse traverse = new ObjectTraverse(simpleModel()).closure({ RuleContext ignored ->
            ObjectTraverse.ReturnValue.REMOVE
        } as Function<RuleContext, Object>)
        CoreRuleContext ctx = new CoreRuleContext()
        List<Object> list = new ArrayList<Object>(['a', 'b'])
        Map<String, Object> map = new LinkedHashMap<String, Object>([a: 1])

        traverse.applyClosure(ctx, list)
        traverse.applyClosure(ctx, map)
        traverse.applyClosure(ctx, 'scalar')

        assertTrue(list.isEmpty())
        assertTrue(map.isEmpty())
    }

    @Test
    void closureReturningRemoveValueClearsTheRoot() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Function<RuleContext, Object> body = { RuleContext c ->
            c.name == '$' ? ObjectTraverse.ReturnValue.REMOVE : null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        assertTrue(entity.isEmpty())
    }

    @Test
    void closureReturningRemoveValueRemovesAProperty() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Function<RuleContext, Object> body = { RuleContext c ->
            c.name == 'name' ? ObjectTraverse.ReturnValue.REMOVE : null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        assertFalse(entity.containsKey('name'))
        assertEquals('P1', entity.get('code'))
    }

    /** QUIRK: for an array ITEM the REMOVE marker is STORED in the list instead of removing the item. */
    @Test
    void closureReturningRemoveValueForArrayItemStoresTheMarkerInTheList() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Function<RuleContext, Object> body = { RuleContext c ->
            c.path == '$.items[0]' ? ObjectTraverse.ReturnValue.REMOVE : null
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        List items = (List) entity.get('items')
        assertEquals(2, items.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, items.get(0))
        assertEquals('L2', ((Map) items.get(1)).get('label'))
    }

    // =====================================================================
    // removeNull
    // =====================================================================

    @Test
    void nullValuedPropertiesAreVisitedOnlyWhenRemoveNullIsOff() {
        DslObject model = simpleModel()
        MapExt visited = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
        }
        List<Call> withNulls = []
        traverseEntity(model, visited, new ObjectTraverse(model).closure(capture(withNulls, null)))

        MapExt skipped = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
        }
        List<Call> withoutNulls = []
        traverseEntity(model, skipped,
                new ObjectTraverse(model).removeNull().closure(capture(withoutNulls, null)))

        assertTrue(withNulls*.path.contains('$.name'))
        assertFalse(withoutNulls*.path.contains('$.name'))
    }

    @Test
    void removeNullDropsNullValuedPropertiesRecursively() {
        DslObject model = simpleModel()
        MapExt details = new MapExt(objectMeta(model, 'details')).tap {
            put('id', 'D1')
            put('note', null)
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
            put('details', details)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeNull())

        assertFalse(entity.containsKey('name'))
        assertTrue(entity.containsKey('details'))
        assertEquals([id: 'D1'] as Map<String, Object>, entity.get('details'))
    }

    @Test
    void removeNullDropsObjectsAndCollectionsThatBecomeEmpty() {
        DslObject model = simpleModel()
        MapExt details = new MapExt(objectMeta(model, 'details')).tap { put('note', null) }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', details)
            put('tags', [] as List)
            put('items', new ListExt<MapExt>(arrayMeta(model, 'items')))
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeNull())

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    @Test
    void saveNullValuesDisablesRemovalOnlyForThatNodeAndIsRestored() {
        DslObject model = saveNullModel()
        MapExt keep = new MapExt(objectMeta(model, 'keep')).tap {
            put('id', 'K1')
            put('note', null)
        }
        MapExt drop = new MapExt(objectMeta(model, 'drop')).tap {
            put('note', null)
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
            put('keep', keep)
            put('drop', drop)
        }
        ObjectTraverse traverse = new ObjectTraverse(model).removeNull()

        traverseEntity(model, entity, traverse)

        assertFalse(entity.containsKey('name'))
        assertEquals([id: 'K1', note: null] as Map<String, Object>, entity.get('keep'))
        assertFalse(entity.containsKey('drop'))
        assertTrue(traverse.isRemoveNull())
    }

    /**
     * QUIRK: when an empty object item is removed from an object array the context pop is skipped,
     * so later items and the array property itself are reported under a nested path.
     */
    @Test
    void removeNullOfEmptyArrayItemLeaksTheItemContextIntoFollowingVisits() {
        DslObject model = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(model)
        ListExt<MapExt> rows = new ListExt<MapExt>(rowMeta)
        rows.add(new MapExt(rowMeta))
        rows.add(new MapExt(rowMeta).tap { put('text', 'B') })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('rows', rows)
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).removeNull().closure(capture(calls, null))

        traverseEntity(model, entity, traverse)

        assertEquals(1, ((List) entity.get('rows')).size())
        assertEquals([
                '$.code',
                '$.rows[0][0].text',
                '$.rows[0][0]',
                '$.rows[0]',
                '$.rows',
        ], calls*.path)
        assertEquals('DslObject', calls[3].metaType)
        assertEquals('[0]', calls[3].name)
        assertEquals('DslArray', calls[4].metaType)
        assertEquals('rows', calls[4].name)
    }

    /**
     * QUIRK: the same skipped pop also hits an empty nested list under an untyped additional
     * property; following wrappers are then reported under the leaked context path.
     */
    @Test
    void removeNullOfEmptyNestedListItemAlsoLeaksItsContext() {
        DslObject model = additionalAnyModel()
        DslObject extraMeta = objectMeta(model, 'extra')
        List<Object> matrix = [[], ['a'] as List] as List<Object>
        MapExt extra = new MapExt(extraMeta).tap { put('matrix', matrix) }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('extra', extra)
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).removeNull().closure(capture(calls, null))

        traverseEntity(model, entity, traverse)

        assertEquals([['a'] as List] as List<Object>, extra.get('matrix'))
        assertEquals([
                '$.code',
                '$.extra.matrix[0][0][0]',
                '$.extra.matrix[0][0]',
                '$.extra.matrix[0]',
                '$.extra.matrix',
                '$.extra',
        ], calls*.path)
        assertNull(calls[3].metaType)
        assertNull(calls[4].metaType)
        assertEquals('DslObject', calls[5].metaType)
    }

    // =====================================================================
    // removeByModel
    // =====================================================================

    @Test
    void removeByModelDropsUnknownAndInternalProperties() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
            put('secret', 'hidden')
            put('unknown', 'x')
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertEquals([code: 'P1', name: 'Alpha'] as Map<String, Object>, entity)
    }

    @Test
    void removeByModelRecursesIntoNestedObjectsAndObjectArrayItems() {
        DslObject model = removalModel()
        MapExt detail = new MapExt(objectMeta(model, 'detail')).tap {
            put('id', 'D1')
            put('note', 'n')
            put('hidden', 'h')
            put('junk', 'j')
        }
        ListExt<MapExt> rows = new ListExt<MapExt>(arrayMeta(model, 'rows'))
        rows.add(new MapExt(arrayItemMeta(model, 'rows')).tap {
            put('itemId', 'R1')
            put('label', 'L1')
            put('hidden', 'h')
            put('junk', 'j')
        })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('detail', detail)
            put('rows', rows)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, entity.get('detail'))
        List<Map> rowsResult = (List<Map>) entity.get('rows')
        assertEquals(1, rowsResult.size())
        assertEquals([itemId: 'R1', label: 'L1'] as Map<String, Object>, rowsResult.get(0))
    }

    @Test
    void removeByModelDropsInternalArrayProperty() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('internalList', ['a', 'b'] as List)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    @Test
    void removeByModelKeepsUnknownPropertiesUnderAdditionalPropertiesAny() {
        DslObject model = additionalAnyModel()
        Map<String, Object> nested = [b: 'y'] as Map<String, Object>
        Map<String, Object> extra = [a: 'x', nested: nested] as Map<String, Object>
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('extra', extra)
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).removeByModel().closure(capture(calls, null))

        traverseEntity(model, entity, traverse)

        assertSame(extra, entity.get('extra'))
        assertFalse(entity.get('extra') instanceof MapExt)
        assertEquals([a: 'x', nested: [b: 'y'] as Map<String, Object>] as Map<String, Object>, extra)
        assertSame(nested, extra.get('nested'))
        assertFalse(calls*.path.contains('$.extra.nested.b'))
    }

    /**
     * QUIRK: the typed additionalProperties model carries no propertyId, so lazyConvertValue asks
     * the parent to convert a property with a NULL name. The value under the real key is left as a
     * plain map (never visited) and an empty MapExt is stored under the null key instead.
     */
    @Test
    void typedAdditionalPropertiesObjectIsConvertedUnderANullKey() {
        DslObject model = typedAdditionalModel()
        DslObject extraMeta = objectMeta(model, 'extra')
        DslObject additionalMeta = ((DslObject) extraMeta.additionalProperties).asObject()
        MapExt extra = new MapExt(extraMeta).tap {
            put('note', 'n')
            put('hidden', 'h')
            put('dyn', [v: 'ok', internalV: 'gone'] as Map<String, Object>)
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('extra', extra)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertEquals('n', extra.get('note'))
        assertFalse(extra.containsKey('hidden'))
        Map dyn = (Map) extra.get('dyn')
        assertFalse(dyn instanceof MapExt)
        assertEquals([v: 'ok', internalV: 'gone'] as Map<String, Object>, dyn)
        MapExt stray = (MapExt) extra.get(null)
        assertTrue(stray.isEmpty())
        assertSame(additionalMeta, stray.getModel())
    }

    @Test
    void removeByModelDropsUnknownKeysOfAnAlreadyModelledChild() {
        DslObject model = removalModel()
        MapExt detail = new MapExt(objectMeta(model, 'detail')).tap {
            put('id', 'D1')
            put('junk', new MapExt(null).tap { put('a', 1) })
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('detail', detail)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertEquals([id: 'D1'] as Map<String, Object>, entity.get('detail'))
    }

    /**
     * QUIRK: a plain nested map is converted through MapExt.create (create mode) regardless of the
     * removeByModel flag, so an unknown non-null property is rejected BEFORE traversal could drop it.
     */
    @Test
    void removeByModelCannotDropUnknownPropertiesOfAPlainNestedMap() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('detail', [id: 'D1', junk: 'j'] as Map<String, Object>)
        }

        assertThrows(FrameworkException) {
            traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())
        }
    }

    @Test
    void removeByModelConvertsPlainObjectListInRemoveMode() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('rows', [
                    [itemId: 'R1', label: 'L1', hidden: 'h', junk: 'j'] as Map<String, Object>,
            ] as List)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        ListExt<MapExt> rows = (ListExt<MapExt>) entity.get('rows')
        assertEquals(1, rows.size())
        assertEquals([itemId: 'R1', label: 'L1'] as Map<String, Object>, rows.get(0))
        assertSame(arrayItemMeta(model, 'rows'), rows.get(0).getModel())
    }

    @Test
    void defaultTraverseConvertsPlainObjectListInValidateMode() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('rows', [
                    [itemId: 'R1', label: 'L1', junk: 'j'] as Map<String, Object>,
            ] as List)
        }

        assertThrows(FrameworkException) {
            traverseEntity(model, entity, new ObjectTraverse(model))
        }
    }

    @Test
    void removeByModelKeepsNullValuedModelledProperties() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel())

        assertTrue(entity.containsKey('name'))
        assertNull(entity.get('name'))
    }

    @Test
    void removeByModelDoesNotInvokeClosureForRemovedProperties() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('secret', 'hidden')
            put('unknown', 'x')
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).removeByModel().closure(capture(calls, null)))

        assertEquals(['$.code', '$'], calls*.path)
    }

    @Test
    void removeNullAndRemoveByModelCanBeCombined() {
        DslObject model = removalModel()
        MapExt detail = new MapExt(objectMeta(model, 'detail')).tap {
            put('id', 'D1')
            put('note', 'n')
            put('hidden', 'h')
        }
        ListExt<MapExt> rows = new ListExt<MapExt>(arrayMeta(model, 'rows'))
        rows.add(new MapExt(arrayItemMeta(model, 'rows')).tap {
            put('itemId', 'R1')
            put('label', 'L1')
            put('hidden', 'h')
        })
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', null)
            put('secret', 'hidden')
            put('detail', detail)
            put('rows', rows)
            put('unknown', 'x')
        }

        traverseEntity(model, entity, new ObjectTraverse(model).removeNull().removeByModel())

        assertEquals([code: 'P1', detail: [id: 'D1', note: 'n'] as Map<String, Object>] as Map<String, Object>,
                entity.findAll { it.key != 'rows' })
        List<Map> rowsResult = (List<Map>) entity.get('rows')
        assertEquals(1, rowsResult.size())
        assertEquals([itemId: 'R1', label: 'L1'] as Map<String, Object>, rowsResult.get(0))
    }

    // =====================================================================
    // static removeByModel
    // =====================================================================

    @Test
    void staticRemoveByModelMutatesAndReturnsTheSameInstance() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('secret', 'hidden')
            put('unknown', 'x')
        }

        Object result = ObjectTraverse.removeByModel(entity, model)

        assertSame(entity, result)
        assertEquals([code: 'P1'] as Map<String, Object>, entity)

        MapExt withContext = new MapExt(model).tap {
            put('code', 'P2')
            put('secret', 'hidden')
        }
        Object contextResult = ObjectTraverse.removeByModel(withContext, model, mock(TransactionContext))

        assertSame(withContext, contextResult)
        assertEquals([code: 'P2'] as Map<String, Object>, withContext)
    }

    @Test
    void staticRemoveByModelAcceptsContextAndClosure() {
        DslObject model = removalModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
            put('unknown', 'x')
        }
        TransactionContext tctx = mock(TransactionContext)
        Function<RuleContext, Object> body = { RuleContext c ->
            c.name == 'name' ? 'Beta' : null
        } as Function<RuleContext, Object>

        Object result = ObjectTraverse.removeByModel(entity, model, tctx, body)

        assertSame(entity, result)
        assertEquals([code: 'P1', name: 'Beta'] as Map<String, Object>, entity)
    }

    // =====================================================================
    // ruleType filtering
    // =====================================================================

    @Test
    void ruleTypeSkipsSubtreesWithoutTheRuleButStillVisitsDirectProperties() {
        DslObject model = rulesModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('plain', new MapExt(objectMeta(model, 'plain')).tap { put('a', 'x') })
            put('ruled', new MapExt(objectMeta(model, 'ruled')).tap { put('b', 'y') })
            put('scalar', 'z')
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model)
                .ruleType(DslRuleType.saveRule)
                .closure(capture(calls, null))

        traverseEntity(model, entity, traverse)

        assertEquals(['$.code', '$.plain', '$.ruled.b', '$.ruled', '$.scalar', '$'], calls*.path)
    }

    @Test
    void ruleTypeInputRuleDescendsIntoInitRuleOnlySubtrees() {
        DslObject model = initOnlyRuleModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('ruled', new MapExt(objectMeta(model, 'ruled')).tap { put('b', 'y') })
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model)
                .ruleType(DslRuleType.inputRule)
                .closure(capture(calls, null))

        traverseEntity(model, entity, traverse)

        assertEquals(['$.code', '$.ruled.b', '$.ruled', '$'], calls*.path)
    }

    /** QUIRK: DslModelItem.containsRule has no deleteRule/readRule cases, so those filters never descend. */
    @Test
    void ruleTypeDeleteRuleAndReadRuleNeverDescend() {
        DslObject model = deleteRuleModel()
        List<Call> deleteCalls = []
        MapExt deleteEntity = new MapExt(model).tap {
            put('code', 'P1')
            put('ruled', new MapExt(objectMeta(model, 'ruled')).tap { put('b', 'y') })
        }
        traverseEntity(model, deleteEntity, new ObjectTraverse(model)
                .ruleType(DslRuleType.deleteRule)
                .closure(capture(deleteCalls, null)))

        List<Call> readCalls = []
        DslObject readModel = readRuleModel()
        MapExt readEntity = new MapExt(readModel).tap {
            put('code', 'P1')
            put('ruled', new MapExt(objectMeta(readModel, 'ruled')).tap { put('b', 'y') })
        }
        traverseEntity(readModel, readEntity, new ObjectTraverse(readModel)
                .ruleType(DslRuleType.readRule)
                .closure(capture(readCalls, null)))

        assertEquals(['$'], deleteCalls*.path)
        assertEquals(['$'], readCalls*.path)
    }

    // =====================================================================
    // closure and pre-order interactions
    // =====================================================================

    @Test
    void preOrderClosureCanReplaceAnObjectBeforeItsChildrenAreVisited() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        List<Call> calls = []
        Function<RuleContext, Object> body = { RuleContext c ->
            calls.add(Call.of(c))
            if (c.path == '$.name')
                return 'Beta'
            if (c.path == '$.details')
                return 'replaced'
            return null
        } as Function<RuleContext, Object>
        ObjectTraverse traverse = new ObjectTraverse(model).closure(body)
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertEquals('Beta', entity.get('name'))
        assertEquals('replaced', entity.get('details'))
        assertFalse(calls*.path.contains('$.details.id'))
        assertFalse(calls*.path.contains('$.details.note'))
        assertEquals(['$', '$.code', '$.name', '$.flag', '$.details', '$.tags', '$.tags[0]', '$.tags[1]',
                      '$.items', '$.items[0]', '$.items[0].itemId', '$.items[0].label',
                      '$.items[1]', '$.items[1].itemId', '$.items[1].label'], calls*.path)
    }

    /** QUIRK: an empty container returned in PRE-order is ignored for the value as well. */
    @Test
    void preOrderClosureReturningEmptyContainersIsIgnoredForChildren() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        Object details = entity.get('details')
        Object tags = entity.get('tags')
        List<Call> calls = []
        Function<RuleContext, Object> body = { RuleContext c ->
            calls.add(Call.of(c))
            if (c.path == '$.details')
                return [:] as Map
            if (c.path == '$.tags')
                return [] as List
            return null
        } as Function<RuleContext, Object>
        ObjectTraverse traverse = new ObjectTraverse(model).closure(body)
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertSame(details, entity.get('details'))
        assertSame(tags, entity.get('tags'))
        assertTrue(calls*.path.contains('$.details.id'))
        assertTrue(calls*.path.contains('$.details.note'))
        assertTrue(calls*.path.contains('$.tags[0]'))
    }

    @Test
    void preOrderClosureReplacementMapIsRecursedInto() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        DslObject detailsMeta = objectMeta(model, 'details')
        MapExt replacement = new MapExt(detailsMeta).tap {
            put('id', 'D9')
            put('note', 'new')
        }
        List<Call> calls = []
        Function<RuleContext, Object> body = { RuleContext c ->
            calls.add(Call.of(c))
            c.path == '$.details' ? replacement : null
        } as Function<RuleContext, Object>
        ObjectTraverse traverse = new ObjectTraverse(model).closure(body)
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertSame(replacement, entity.get('details'))
        assertEquals(['$', '$.code', '$.name', '$.flag', '$.details', '$.details.id', '$.details.note',
                      '$.tags', '$.tags[0]', '$.tags[1]', '$.items', '$.items[0]', '$.items[0].itemId',
                      '$.items[0].label', '$.items[1]', '$.items[1].itemId', '$.items[1].label'], calls*.path)
    }

    @Test
    void preOrderOneOfArmRemovalSkipsTheGenericOneOfCall() {
        DslObject model = oneOfPropertyModel()
        DslOneOf oneOf = (DslOneOf) model.selectOne('node')
        DslObject arm = oneOf.types.get(0)
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', new MapExt(arm).tap {
                put('kind', 'person')
                put('id', 'N1')
                put('firstName', 'Ada')
            })
        }
        List<Call> calls = []
        Function<RuleContext, Object> body = { RuleContext c ->
            calls.add(Call.of(c))
            c.path == '$.node' && c.meta.is(arm) ? ObjectTraverse.ReturnValue.REMOVE : null
        } as Function<RuleContext, Object>
        ObjectTraverse traverse = new ObjectTraverse(model).closure(body)
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertFalse(entity.containsKey('node'))
        assertEquals(1, calls.count { Call c -> c.path == '$.node' })
        assertEquals(['$', '$.code', '$.node', '$.node.kind', '$.node.id', '$.node.firstName'], calls*.path)
    }

    @Test
    void preOrderClosureReplacementOfArrayItemKeepsVisitingTheOriginalChildren() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        MapExt replacement = new MapExt(arrayItemMeta(model, 'items')).tap {
            put('itemId', 'I9')
            put('label', 'R9')
        }
        List<Call> calls = []
        Function<RuleContext, Object> body = { RuleContext c ->
            calls.add(Call.of(c))
            c.path == '$.items[0]' ? replacement : null
        } as Function<RuleContext, Object>
        ObjectTraverse traverse = new ObjectTraverse(model).closure(body)
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertSame(replacement, ((List) entity.get('items')).get(0))
        assertEquals('I1', calls.find { Call c -> c.path == '$.items[0].itemId' }.value)
        assertEquals('L1', calls.find { Call c -> c.path == '$.items[0].label' }.value)
    }

    @Test
    void preOrderClosureVisitsOneOfPropertyTwiceArmFirst() {
        DslObject model = oneOfPropertyModel()
        DslOneOf oneOf = (DslOneOf) model.selectOne('node')
        DslObject arm = oneOf.types.get(0)
        MapExt node = new MapExt(arm).tap {
            put('kind', 'person')
            put('id', 'N1')
            put('firstName', 'Ada')
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', node)
        }
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).closure(capture(calls, null))
        traverse.preOrderClosureEval = true

        traverseEntity(model, entity, traverse)

        assertEquals(['$', '$.code', '$.node', '$.node', '$.node.kind', '$.node.id', '$.node.firstName'],
                calls*.path)
        assertSame(arm, calls[2].meta)
        assertSame(oneOf, calls[3].meta)
    }

    @Test
    void postOrderClosureVisitsOneOfPropertyTwiceArmFirst() {
        DslObject model = oneOfPropertyModel()
        DslOneOf oneOf = (DslOneOf) model.selectOne('node')
        DslObject arm = oneOf.types.get(0)
        MapExt node = new MapExt(arm).tap {
            put('kind', 'person')
            put('id', 'N1')
            put('firstName', 'Ada')
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', node)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertEquals(['$.code', '$.node.kind', '$.node.id', '$.node.firstName', '$.node', '$.node', '$'],
                calls*.path)
        assertSame(arm, calls[4].meta)
        assertSame(oneOf, calls[5].meta)
    }

    @Test
    void postOrderClosureOneOfOneOfResultOverridesTheArmResult() {
        DslObject model = oneOfPropertyModel()
        DslOneOf oneOf = (DslOneOf) model.selectOne('node')
        DslObject arm = oneOf.types.get(0)
        MapExt node = new MapExt(arm).tap {
            put('kind', 'person')
            put('id', 'N1')
            put('firstName', 'Ada')
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', node)
        }
        Function<RuleContext, Object> body = { RuleContext c ->
            if (c.path != '$.node')
                return null
            return c.meta.is(arm) ? 'arm' : 'oneOf'
        } as Function<RuleContext, Object>

        traverseEntity(model, entity, new ObjectTraverse(model).closure(body))

        assertEquals('oneOf', entity.get('node'))
    }

    // =====================================================================
    // schema type propagation
    // =====================================================================

    @Test
    void schemaTypeIsPropagatedFromPropertyAndModelOverrides() {
        DslObject model = schemaModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'n')
            put('details', new MapExt(objectMeta(model, 'details')).tap {
                put('id', 'D1')
                put('note', 'x')
            })
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertEquals(JsonSchemaGenerator.SchemaType.create, calls.find { Call c -> c.path == '$' }.schemaType)
        assertEquals(JsonSchemaGenerator.SchemaType.update,
                calls.find { Call c -> c.path == '$.name' }.schemaType)
        assertEquals(JsonSchemaGenerator.SchemaType.create,
                calls.find { Call c -> c.path == '$.details' }.schemaType)
        assertEquals(JsonSchemaGenerator.SchemaType.create,
                calls.find { Call c -> c.path == '$.details.note' }.schemaType)
    }

    // =====================================================================
    // apply entry points and context seeding
    // =====================================================================

    @Test
    void repositoryEntityIdIsExposedToTheClosure() {
        DslObject model = simpleModel()
        MapExt entity = simpleEntity(model)
        EntityRepository repository = mock(EntityRepository)
        doReturn('E1').when(repository).entityId(entity)
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(model).closure(capture(calls, null))
        traverse.repository = repository

        traverse.apply((TransactionContext) null, entity, entity)

        assertEquals('E1', calls.find { Call c -> c.path == '$' }.entityId)

        List<Call> withoutRepository = []
        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(withoutRepository, null)))
        assertNull(withoutRepository.find { Call c -> c.path == '$' }.entityId)
    }

    @Test
    void fourArgApplyUsesTheSuppliedRootModel() {
        DslObject constructorModel = simpleModel()
        DslObject rootModel = from(object([
                code : string().entityId(),
                other: string(),
        ])).json(false).build()
        MapExt entity = new MapExt(rootModel).tap {
            put('code', 'P1')
            put('other', 'o')
        }
        List<Call> calls = []

        new ObjectTraverse(constructorModel)
                .closure(capture(calls, null))
                .apply((TransactionContext) null, entity, entity, rootModel)

        assertEquals(['$.code', '$.other', '$'], calls*.path)
        assertSame(rootModel, calls.last().meta)
    }

    @Test
    void fourArgApplyExposesTheRepositoryEntityId() {
        DslObject constructorModel = simpleModel()
        DslObject rootModel = from(object([
                code : string().entityId(),
                other: string(),
        ])).json(false).build()
        MapExt entity = new MapExt(rootModel).tap {
            put('code', 'P1')
            put('other', 'o')
        }
        EntityRepository repository = mock(EntityRepository)
        doReturn('E4').when(repository).entityId(entity)
        List<Call> calls = []
        ObjectTraverse traverse = new ObjectTraverse(constructorModel).closure(capture(calls, null))
        traverse.repository = repository

        traverse.apply((TransactionContext) null, entity, entity, rootModel)

        assertEquals('E4', calls.find { Call c -> c.path == '$' }.entityId)
    }

    @Test
    void entityContextApplyUsesEntityAtRootAndOriginalValuesForProperties() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'New')
            put('details', new MapExt(objectMeta(model, 'details')).tap {
                put('id', 'D1')
                put('note', 'NewNote')
            })
        }
        MapExt original = new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Old')
            put('details', new MapExt(objectMeta(model, 'details')).tap {
                put('id', 'D1')
                put('note', 'OldNote')
            })
        }
        EntityContext context = entityContext(entity, original, true, entity)
        List<Call> calls = []

        new ObjectTraverse(model).closure(capture(calls, null)).apply(context, entity)

        Call root = calls.find { Call c -> c.path == '$' }
        assertSame(entity, root.value)
        assertSame(original, root.original)
        assertEquals('Old', calls.find { Call c -> c.path == '$.name' }.original)
        assertEquals('OldNote', calls.find { Call c -> c.path == '$.details.note' }.original)
    }

    @Test
    void entityContextApplyMarksRootAsUpdateOnlyWhenEntityIsTheRequestAndUpdate() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }

        List<Call> updateCalls = []
        new ObjectTraverse(model).closure(capture(updateCalls, null))
                .apply(entityContext(entity, null, true, entity), entity)

        List<Call> createBecauseNotRequest = []
        new ObjectTraverse(model).closure(capture(createBecauseNotRequest, null))
                .apply(entityContext(entity, null, true, new MapExt(model)), entity)

        List<Call> createBecauseNotUpdate = []
        new ObjectTraverse(model).closure(capture(createBecauseNotUpdate, null))
                .apply(entityContext(entity, null, false, entity), entity)

        assertEquals(JsonSchemaGenerator.SchemaType.update, updateCalls.find { Call c -> c.path == '$' }.schemaType)
        assertEquals(JsonSchemaGenerator.SchemaType.create,
                createBecauseNotRequest.find { Call c -> c.path == '$' }.schemaType)
        assertEquals(JsonSchemaGenerator.SchemaType.create,
                createBecauseNotUpdate.find { Call c -> c.path == '$' }.schemaType)
    }

    @Test
    void entityContextApplyResolvesArrayItemOriginalsByItemId() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt node = DslTestValues.personNode(oneOf.person, 'N1', 'Ada', 'Lovelace')
        MapExt originalNode = DslTestValues.personNode(oneOf.person, 'N1', 'Ada', 'Byron')
        MapExt entity = DslTestValues.oneOfNodesRoot(oneOf, [node])
        MapExt original = DslTestValues.oneOfNodesRoot(oneOf, [originalNode])
        List<Call> calls = []

        new ObjectTraverse(oneOf.root).closure(capture(calls, null))
                .apply(entityContext(entity, original, false, null), entity)

        Call lastName = calls.find { Call c -> c.path == '$.nodes[0].lastName' }
        assertEquals('Byron', lastName.original)
        assertEquals('Lovelace', lastName.value)
        assertSame(originalNode, calls.find { Call c -> c.path == '$.nodes[0]' }.original)
        assertEquals('$.nodes[0][person]', calls.find { Call c -> c.path == '$.nodes[0]' }.conditionalPath)
    }

    // =====================================================================
    // model resolution and type errors
    // =====================================================================

    @Test
    void mapValueUnderScalarPropertyIsRejected() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', [a: 1] as Map<String, Object>)
        }

        IllegalArgumentException error = assertThrows(IllegalArgumentException) {
            traverseEntity(model, entity, new ObjectTraverse(model))
        }

        assertTrue(error.message.contains('Expected object in model on path $.name'))
    }

    @Test
    void mapValueUnderJsonPropertyAndLocalizedStringIsLeftUntouched() {
        DslObject model = jsonAndLocalizedModel()
        Map<String, Object> payload = [a: 1] as Map<String, Object>
        Map<String, Object> title = [en: 't'] as Map<String, Object>
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('payload', payload)
            put('title', title)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertSame(payload, entity.get('payload'))
        assertSame(title, entity.get('title'))
        assertEquals(['$.code', '$.payload', '$.title', '$'], calls*.path)
    }

    @Test
    void mapValueUnderReferencePropertyUsesTheReferenceModel() {
        DslObject model = refPropertyModel()
        DslObject target = ((DslProperty) model.selectOne('refObj')).ref.getModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('refObj', [id: 'R1', name: 'Ref'] as Map<String, Object>)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        MapExt refObj = (MapExt) entity.get('refObj')
        assertSame(target, refObj.getModel())
        assertEquals([id: 'R1', name: 'Ref'] as Map<String, Object>, refObj)
        assertEquals(['$.code', '$.refObj.id', '$.refObj.name', '$.refObj', '$'], calls*.path)
    }

    @Test
    void rqlModeSkipsRecursiveExpansionOfReferenceProperty() {
        DslObject model = refPropertyModel()
        DslObject target = ((DslProperty) model.selectOne('refObj')).ref.getModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('refObj', new MapExt(target).tap { put('id', 'R1'); put('name', 'Ref') })
        }
        List<Call> expanded = []
        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(expanded, null)))

        List<Call> skipped = []
        ObjectTraverse rqlTraverse = new ObjectTraverse(model).closure(capture(skipped, null))
        rqlTraverse.rqlMode = true
        traverseEntity(model, entity, rqlTraverse)

        assertEquals(['$.code', '$.refObj.id', '$.refObj.name', '$.refObj', '$'], expanded*.path)
        assertEquals(['$.code', '$.refObj', '$'], skipped*.path)
    }

    @Test
    void unknownOneOfDiscriminatorIsRejectedForPlainMapAndForMapExt() {
        DslObject model = oneOfPropertyModel()
        MapExt plainMapEntity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', [kind: 'ghost', id: 'N1'] as Map<String, Object>)
        }
        IllegalArgumentException fromConversion = assertThrows(IllegalArgumentException) {
            traverseEntity(model, plainMapEntity, new ObjectTraverse(model))
        }
        assertTrue(fromConversion.message.contains('oneOf option'))

        DslObject arm = ((DslOneOf) model.selectOne('node')).types.get(0)
        MapExt modelledEntity = new MapExt(model).tap {
            put('code', 'P1')
            put('node', new MapExt(arm).tap { put('kind', 'ghost'); put('id', 'N1') })
        }
        IllegalArgumentException fromResolve = assertThrows(IllegalArgumentException) {
            traverseEntity(model, modelledEntity, new ObjectTraverse(model))
        }
        assertTrue(fromResolve.message.contains('Expected object in model on path $.node'))
    }

    @Test
    void listValueUnderNonArrayPropertyIsRejected() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('name', ['a'] as List)
        }

        IllegalArgumentException error = assertThrows(IllegalArgumentException) {
            traverseEntity(model, entity, new ObjectTraverse(model))
        }

        assertTrue(error.message.contains('Expected array in model on path $.name'))
    }

    @Test
    void objectArrayItemThatIsNotAMapIsRejected() {
        DslObject model = DslTestModels.plainRowsModel()
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('rows', ['not-a-map'] as List)
        }

        assertThrows(ClassCastException) {
            traverseEntity(model, entity, new ObjectTraverse(model))
        }
    }

    /** QUIRK: items of a SIMPLE type array are opaque - a map item is never descended. */
    @Test
    void simpleTypeArrayItemsAreOpaque() {
        DslObject model = DslTestModels.simpleArrayModel()
        Map<String, Object> mapItem = [a: 1] as Map<String, Object>
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('tags', [mapItem, 'x'] as List)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertSame(mapItem, ((List) entity.get('tags')).get(0))
        assertTrue(entity.get('tags') instanceof List)
        assertFalse(entity.get('tags') instanceof ListExt)
        assertEquals(['$.code', '$.tags[0]', '$.tags[1]', '$.tags', '$'], calls*.path)
        assertFalse(calls*.path.contains('$.tags[0].a'))
    }

    /** QUIRK: a list under an untyped additional property is walked item by item but never descended. */
    @Test
    void listUnderUntypedAdditionalPropertiesIsWalkedAtItemLevelOnly() {
        DslObject model = additionalAnyModel()
        Map<String, Object> itemMap = [a: 1] as Map<String, Object>
        Map<String, Object> extra = [list: [itemMap, 'x'] as List] as Map<String, Object>
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('extra', extra)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertEquals(['$.code', '$.extra.list[0]', '$.extra.list[1]', '$.extra.list', '$.extra', '$'], calls*.path)
        assertSame(itemMap, ((List) extra.get('list')).get(0))
        assertFalse(calls*.path.contains('$.extra.list[0].a'))
    }

    /** QUIRK: an existing MapExt child is never re-bound to the property model by this traversal. */
    @Test
    void existingMapExtChildKeepsItsOwnModel() {
        DslObject model = simpleModel()
        MapExt orphan = new MapExt(null).tap {
            put('id', 'D1')
            put('note', 'n')
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', orphan)
        }
        List<Call> calls = []

        traverseEntity(model, entity, new ObjectTraverse(model).closure(capture(calls, null)))

        assertNull(orphan.getModel())
        assertSame(orphan, entity.get('details'))
        assertEquals(['$.code', '$.details.id', '$.details.note', '$.details', '$'], calls*.path)
    }

    // =====================================================================
    // helpers
    // =====================================================================

    private static MapExt traverseEntity(DslObject model, MapExt entity, ObjectTraverse traverse) {
        traverse.apply((TransactionContext) null, entity, entity)
        return entity
    }

    private static Function<RuleContext, Object> capture(List<Call> calls, Closure<Object> result) {
        return { RuleContext ctx ->
            calls.add(Call.of(ctx))
            return result == null ? null : result.call(ctx)
        } as Function<RuleContext, Object>
    }

    private static EntityContext entityContext(MapExt entity,
                                               MapExt original,
                                               boolean update,
                                               MapExt request) {
        EntityContext ctx = mock(EntityContext)
        doReturn(entity).when(ctx).getEntity()
        doReturn(entity).when(ctx).getEntityMap()
        doReturn(original).when(ctx).getOriginal()
        doReturn(entity.getModel()).when(ctx).getModel()
        doReturn(null).when(ctx).getTransactionContext()
        doReturn(null).when(ctx).getRepository()
        doReturn(null).when(ctx).getService()
        doReturn(null).when(ctx).getRootEntity()
        doReturn(null).when(ctx).getOptions()
        doReturn(null).when(ctx).getWarnings()
        doReturn(null).when(ctx).getPatch()
        doReturn(request).when(ctx).getRequest()
        doReturn(false).when(ctx).isDelete()
        doReturn(new HashMap<String, Object>()).when(ctx).extensions()
        doReturn(update).when(ctx).isUpdate()
        return ctx
    }

    @CompileStatic
    private static class Call {
        String path
        String conditionalPath
        String name
        DslModelItem meta
        Object value
        Object original
        JsonSchemaGenerator.SchemaType schemaType
        Object entityId

        static Call of(RuleContext ctx) {
            Call call = new Call()
            call.path = ctx.path
            call.conditionalPath = ctx.conditionalPath
            call.name = ctx.name
            call.meta = ctx.meta
            call.value = ctx.value
            call.original = ctx.originalValue
            call.schemaType = ctx.schemaType
            call.entityId = ctx.entityId
            return call
        }

        String getMetaType() {
            return meta == null ? null : meta.getClass().getSimpleName()
        }

        String getPropertyId() {
            return meta == null ? null : meta.propertyId
        }
    }

    // =====================================================================
    // fixture models and values
    // =====================================================================

    private static DslObject simpleModel() {
        return from(object([
                code   : string().entityId(),
                name   : string(),
                flag   : bool(),
                details: object([
                        id  : string().itemId(),
                        note: string(),
                ]),
                tags   : array(string()),
                items  : array(object([
                        itemId: string().itemId(),
                        label : string(),
                ])),
        ])).json(false).build()
    }

    private static MapExt simpleEntity(DslObject model) {
        ListExt<MapExt> items = new ListExt<MapExt>(arrayMeta(model, 'items'))
        items.add(new MapExt(arrayItemMeta(model, 'items')).tap {
            put('itemId', 'I1')
            put('label', 'L1')
        })
        items.add(new MapExt(arrayItemMeta(model, 'items')).tap {
            put('itemId', 'I2')
            put('label', 'L2')
        })
        return new MapExt(model).tap {
            put('code', 'P1')
            put('name', 'Alpha')
            put('flag', true)
            put('details', new MapExt(objectMeta(model, 'details')).tap {
                put('id', 'D1')
                put('note', 'Note')
            })
            put('tags', ['a', 'b'] as List)
            put('items', items)
        }
    }

    private static DslObject saveNullModel() {
        return from(object([
                code: string().entityId(),
                name: string(),
                keep: object([
                        id  : string().itemId(),
                        note: string(),
                ]).saveNullValues(),
                drop: object([
                        id  : string().itemId(),
                        note: string(),
                ]),
        ])).json(false).build()
    }

    private static DslObject removalModel() {
        return from(object([
                code        : string().entityId(),
                name        : string(),
                secret      : string().internal(),
                detail      : object([
                        id    : string().itemId(),
                        note  : string(),
                        hidden: string().internal(),
                ]),
                rows        : array(object([
                        itemId: string().itemId(),
                        label : string(),
                        hidden: string().internal(),
                ])),
                internalList: array(string()).internal(),
        ])).json(false).build()
    }

    private static DslObject additionalAnyModel() {
        return from(object([
                code : string().entityId(),
                extra: object().additionalProperties(),
        ])).json(false).build()
    }

    private static DslObject typedAdditionalModel() {
        return from(object([
                code : string().entityId(),
                extra: object([
                        note  : string(),
                        hidden: string().internal(),
                ]).additionalProperties(object([
                        v        : string(),
                        internalV: string().internal(),
                ])),
        ])).json(false).build()
    }

    private static DslObject oneOfPropertyModel() {
        return from(object([
                code: string().entityId(),
                node: oneOf([
                        object([
                                kind     : string().oneOfId(['person']).required(),
                                id       : string().itemId(),
                                firstName: string(),
                        ]),
                        object([
                                kind       : string().oneOfId(['org']).required(),
                                id         : string().itemId(),
                                companyName: string(),
                        ]),
                ]),
        ])).json(false).build()
    }

    private static DslObject jsonAndLocalizedModel() {
        return from(object([
                code   : string().entityId(),
                payload: json(),
                title  : string().localized(),
        ])).json(false).build()
    }

    private static DslObject refPropertyModel() {
        DslObject target = object([
                id  : string().itemId(),
                name: string(),
        ]).build()
        return from(object([
                code  : string().entityId(),
                refObj: string().ref(reference().selectModel(target)),
        ])).json(false).build()
    }

    private static DslObject schemaModel() {
        return from(object([
                code   : string().entityId(),
                name   : string().schemaType(JsonSchemaGenerator.SchemaType.update),
                details: object([
                        id  : string().itemId(),
                        note: string(),
                ]),
        ])).json(false).build()
    }

    private static DslObject rulesModel() {
        return from(object([
                code  : string().entityId(),
                plain : object([
                        a: string(),
                ]),
                ruled : object([
                        b: string().saveRule('saveB', { RuleContext ignored -> } as Consumer<RuleContext>),
                ]),
                scalar: string(),
        ])).json(false).build()
    }

    private static DslObject initOnlyRuleModel() {
        return from(object([
                code : string().entityId(),
                ruled: object([
                        b: string().initRule('initB', { RuleContext ignored -> } as Consumer<RuleContext>),
                ]),
        ])).json(false).build()
    }

    private static DslObject deleteRuleModel() {
        return from(object([
                code : string().entityId(),
                ruled: object([
                        b: string().deleteRule('deleteB', { RuleContext ignored -> } as Consumer<RuleContext>),
                ]),
        ])).json(false).build()
    }

    private static DslObject readRuleModel() {
        return from(object([
                code : string().entityId(),
                ruled: object([
                        b: string().readRule('readB', { RuleContext ignored -> } as Consumer<RuleContext>),
                ]),
        ])).json(false).build()
    }

    private static DslObject objectMeta(DslObject parent, String property) {
        return ((DslObject) parent.selectOne(property)).asObject()
    }

    private static DslArray arrayMeta(DslObject parent, String property) {
        return ((DslArray) parent.selectOne(property)).asArray()
    }

    private static DslObject arrayItemMeta(DslObject parent, String property) {
        return arrayMeta(parent, property).items.asObject()
    }
}
