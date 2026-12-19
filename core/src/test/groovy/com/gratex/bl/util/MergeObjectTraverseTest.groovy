// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*

/**
 * Behavioral pin for {@link MergeObjectTraverse}: applies a patch tree onto a modelled entity
 * IN PLACE and returns the same root instance.
 *
 * The suite covers every branch of {@code apply/applyProperties/recursiveApply/getItemId/removeKeys}:
 * scalar add/overwrite/remove, json properties, object and list properties that already exist or
 * are missing, simple-type arrays, per-item id lookup (single, composite, absent), the
 * {@code _keys}/{@code _delete} infrastructure markers, one-of arrays and one-of object properties.
 *
 * QUIRK-marked tests pin non-obvious but established behaviors, verified by reading the current
 * implementation - they are not bug claims. They must be reproduced identically by a rewrite of
 * MergeObjectTraverse and may only change together with a deliberate behavior change.
 */
@CompileStatic
class MergeObjectTraverseTest {

    private DslObject projectMeta, teamMeta, memberMeta, skillMeta

    @BeforeEach
    void setUp() {
        projectMeta = DslTestModels.projectModel()
        teamMeta = DslTestModels.teamMeta(projectMeta)
        memberMeta = DslTestModels.memberMeta(teamMeta)
        skillMeta = DslTestModels.skillMeta(memberMeta)
    }

    // =====================================================================
    // Construction
    // =====================================================================

    @Test
    void constructorDefaultsEntityIdToUndefined() {
        assertEquals('undefined', new MergeObjectTraverse(projectMeta).entityId)
    }

    @Test
    void constructorStoresProvidedEntityId() {
        assertEquals('E1', new MergeObjectTraverse(projectMeta, 'E1').entityId)
    }

    // =====================================================================
    // Scalar properties
    // =====================================================================

    @Test
    void applyMutatesAndReturnsSameEntity() {
        MapExt entity = tree()

        MapExt result = MergeObjectTraverse.merge(entity, [name: 'Zed'], projectMeta)

        assertSame(entity, result)                          // in-place contract
        assertEquals('Zed', entity.get('name'))
    }

    @Test
    void applyAddsUnknownScalarAsRawValue() {
        MapExt entity = tree()

        MergeObjectTraverse.merge(entity, [extra: 'x'], projectMeta)

        assertEquals('x', entity.get('extra'))              // no model validation on the update path
    }

    @Test
    void applyNullRemovesExistingKey() {
        MapExt entity = tree()

        MergeObjectTraverse.merge(entity, [name: null], projectMeta)

        assertFalse(entity.containsKey('name'))
    }

    @Test
    void applyNullOnAbsentKeyIsNoOp() {
        MapExt entity = tree()

        MergeObjectTraverse.merge(entity, [missing: null], projectMeta)

        assertFalse(entity.containsKey('missing'))
        assertEquals('Apollo', entity.get('name'))
    }

    // =====================================================================
    // Json properties
    // =====================================================================

    @Test
    void jsonValueIsReplacedByReferenceWithoutRecursion() {
        DslObject meta = jsonModel()
        MapExt entity = new MapExt(meta).tap { put('code', 'C'); put('payload', [old: 1]) }
        Map payload = [a: 1]

        MergeObjectTraverse.merge(entity, [payload: payload], meta)

        assertSame(payload, entity.get('payload'))          // whole json value, never merged
        assertFalse(entity.get('payload') instanceof MapExt)
    }

    @Test
    void jsonNullRemovesProperty() {
        DslObject meta = jsonModel()
        MapExt entity = new MapExt(meta).tap { put('code', 'C'); put('payload', [old: 1]) }

        MergeObjectTraverse.merge(entity, [payload: null], meta)

        assertFalse(entity.containsKey('payload'))
    }

    /**
     * QUIRK: recursiveApply treats a json-typed meta as "nothing to merge" and returns null, but
     * it does NOT pop the pushed path, so the traversal stack keeps a stale entry. The json
     * property itself is never reached through applyProperties (which replaces it directly).
     */
    @Test
    void recursiveApplyOnJsonReturnsNullAndKeepsStackEntry() {
        DslObject meta = jsonModel()
        MergeObjectTraverse merger = new MergeObjectTraverse(meta, 'E1')
        Map target = [x: 1]

        Object result = merger.recursiveApply([a: 1], target, meta.selectOne('payload'), 'payload')

        assertNull(result)
        assertEquals(['payload'], merger.stack)             // stale entry stays
        assertEquals([x: 1], target)                        // target untouched
    }

    // =====================================================================
    // recursiveApply fall-through
    // =====================================================================

    /**
     * QUIRK: a source value that is neither a Map nor a List falls through both branches and
     * returns null. Like the json path, this return does not pop the pushed path, so the stack
     * keeps the stale entry.
     */
    @Test
    void recursiveApplyWithScalarSourceReturnsNullAndKeepsStackEntry() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta, 'E1')
        Map target = [x: 1]

        Object result = merger.recursiveApply('scalar', target, projectMeta, 'prop')

        assertNull(result)
        assertEquals(['prop'], merger.stack)                // stale entry stays
        assertEquals([x: 1], target)                        // target untouched
    }

    // =====================================================================
    // Object properties
    // =====================================================================

    @Test
    void existingModelledObjectIsMergedInPlace() {
        DslObject meta = addressModel()
        DslObject addressMeta = meta.selectOne('address').asObject()
        MapExt address = new MapExt(addressMeta).tap { put('city', 'A'); put('zip', '1') }
        MapExt entity = new MapExt(meta).tap { put('code', 'C'); put('address', address) }

        MergeObjectTraverse.merge(entity, [address: [city: 'B', extra: 'x']], meta)

        assertSame(address, entity.get('address'))
        assertEquals('B', address.get('city'))
        assertEquals('x', address.get('extra'))
        assertEquals('1', address.get('zip'))
    }

    /**
     * QUIRK: when the target child is a plain Map, recursiveApply builds a NEW MapExt copy,
     * mutates that copy and returns it - but applyProperties discards the returned value. The
     * stored plain map therefore keeps its original content and is not converted.
     */
    @Test
    void existingPlainMapTargetIsNotConverted() {
        DslObject meta = addressModel()
        Map plainAddress = [city: 'A']
        MapExt entity = new MapExt(meta).tap { put('code', 'C'); put('address', plainAddress) }

        MergeObjectTraverse.merge(entity, [address: [city: 'B', zip: '2']], meta)

        assertSame(plainAddress, entity.get('address'))
        assertEquals([city: 'A'], plainAddress)             // merge result was discarded
    }

    @Test
    void missingObjectPropertyIsConvertedToModel() {
        DslObject meta = addressModel()
        DslObject addressMeta = meta.selectOne('address').asObject()
        MapExt entity = new MapExt(meta).tap { put('code', 'C') }

        MergeObjectTraverse.merge(entity, [address: [city: 'B']], meta)

        Object address = entity.get('address')
        assertTrue(address instanceof MapExt)
        assertSame(addressMeta, ((MapExt) address).getModel())
        assertEquals([city: 'B'], address as Map)
    }

    /** The raw-assignment fallthrough: an already modelled value is stored by reference, not re-merged. */
    @Test
    void missingObjectPropertyWithMapExtPatchIsAssignedRaw() {
        DslObject meta = addressModel()
        DslObject addressMeta = meta.selectOne('address').asObject()
        MapExt patchAddress = new MapExt(addressMeta).tap { put('city', 'B') }
        MapExt entity = new MapExt(meta).tap { put('code', 'C') }

        MergeObjectTraverse.merge(entity, [address: patchAddress], meta)

        assertSame(patchAddress, entity.get('address'))
    }

    @Test
    void mapPatchOntoScalarTargetFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(tree(), [name: [x: 1]], projectMeta, 'E1')
        }

        assertEquals('Recursive merge error. Expected map in target object for entity : E1 ' +
                'path in patch : $.name', ex.message)
    }

    // =====================================================================
    // List properties
    // =====================================================================

    /**
     * QUIRK: with a missing target list, applyProperties runs removeKeys BEFORE converting the
     * patch. For direct list items removeKeys deletes '_keys' without applying its values, so an
     * id carried only inside '_keys' is lost and the created item gets a null id.
     */
    @Test
    void missingComplexListDropsKeysAndCreatesItemWithoutId() {
        MapExt entity = tree()
        entity.remove('teams')
        Map patch = [teams: [[_keys: [teamId: 'T1'], name: 'Backend']]]

        MergeObjectTraverse.merge(entity, patch, projectMeta)

        ListExt<MapExt> teams = teams(entity)
        assertTrue(entity.get('teams') instanceof ListExt)
        assertEquals(1, teams.size())
        assertSame(teamMeta, teams.get(0).getModel())
        assertFalse(teams.get(0).containsKey('_keys'))      // removed before model conversion
        assertNull(teams.get(0).get('teamId'))              // id from _keys was dropped, not applied
        assertEquals('Backend', teams.get(0).get('name'))
    }

    /** The raw-assignment fallthrough: an already modelled ListExt is stored by reference. */
    @Test
    void missingComplexListWithListExtPatchIsAssignedRaw() {
        MapExt entity = new MapExt(projectMeta).tap { put('code', 'PRJ1') }
        ListExt<MapExt> patchTeams = new ListExt<MapExt>(teamMeta)
        patchTeams.add(DslTestValues.of(teamMeta, [teamId: 'T3', name: 'Data'] as Map<String, Object>))

        MergeObjectTraverse.merge(entity, [teams: patchTeams], projectMeta)

        assertSame(patchTeams, entity.get('teams'))
    }

    @Test
    void existingSimpleTypeListIsReplacedInPlace() {
        DslObject meta = DslTestModels.simpleArrayModel()
        List<String> existing = ['a']
        MapExt entity = new MapExt(meta).tap { put('code', 'C'); put('tags', existing) }

        MergeObjectTraverse.merge(entity, [tags: ['x', 'y']], meta)

        assertSame(existing, entity.get('tags'))
        assertEquals(['x', 'y'], existing)
    }

    @Test
    void missingSimpleTypeListIsCopiedRaw() {
        DslObject meta = DslTestModels.simpleArrayModel()
        MapExt entity = new MapExt(meta).tap { put('code', 'C') }
        List<String> patch = ['x', 'y']

        MergeObjectTraverse.merge(entity, [tags: patch], meta)

        assertSame(patch, entity.get('tags'))
        assertFalse(entity.get('tags') instanceof ListExt)
    }

    @Test
    void listPatchOntoScalarPropertyFails() {
        DslObject meta = from(object([code: string().entityId(), name: string()])).json(false).build()
        MapExt entity = new MapExt(meta).tap { put('code', 'C') }

        assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(entity, [name: ['a']], meta)
        }
    }

    /** With an existing scalar target, the list branch fails on the (DslArray) meta cast instead. */
    @Test
    void listPatchOntoExistingScalarTargetFails() {
        MapExt entity = new MapExt(projectMeta).tap { put('code', 'PRJ1'); put('name', 'Apollo') }

        assertThrows(ClassCastException) {
            MergeObjectTraverse.merge(entity, [name: ['a']], projectMeta)
        }
    }

    @Test
    void unmodelledListPropertyIsReplacedInPlace() {
        List<String> existing = ['a']
        MapExt entity = new MapExt(projectMeta).tap { put('code', 'PRJ1'); put('extra', existing) }

        MergeObjectTraverse.merge(entity, [extra: ['x', 'y']], projectMeta)

        assertSame(existing, entity.get('extra'))
        assertEquals(['x', 'y'], existing)
    }

    @Test
    void complexListPatchItemMustBeMap() {
        assertThrows(ClassCastException) {
            MergeObjectTraverse.merge(tree(), [teams: ['not-a-map']], projectMeta)
        }
    }

    /**
     * QUIRK: with a plain List as the target of a complex array, recursiveApply merges into a NEW
     * ListExt and returns it - applyProperties discards that value, so the stored plain list keeps
     * its original items.
     */
    @Test
    void existingPlainComplexListTargetIsNotUpdated() {
        Map plainTeam = [teamId: 'T1', name: 'Backend']
        MapExt entity = new MapExt(projectMeta).tap {
            put('code', 'PRJ1')
            put('teams', [plainTeam])
        }

        MergeObjectTraverse.merge(entity, [teams: [[teamId: 'T1', name: 'Changed']]], projectMeta)

        List target = (List) entity.get('teams')
        assertFalse(target instanceof ListExt)
        assertEquals(1, target.size())
        assertEquals([teamId: 'T1', name: 'Backend'], plainTeam)
    }

    // =====================================================================
    // removeKeys
    // =====================================================================

    /**
     * QUIRK: for a List only DIRECT Map items lose '_keys'; maps nested inside an item and lists
     * nested inside the list are not visited at all.
     */
    @Test
    void removeKeysStripsOnlyTopLevelKeysOfListItems() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)
        Map nestedMap = [child: [_keys: [j: 3]]]
        Map item = [_keys: [i: 1], value: 1, nested: nestedMap]
        List innerList = [[_keys: [i: 4]]]
        List list = [item, innerList]

        merger.removeKeys(list)

        assertFalse(item.containsKey('_keys'))
        assertTrue(nestedMap.get('child').containsKey('_keys'))
        assertTrue(((Map) innerList.get(0)).containsKey('_keys'))
    }

    /**
     * QUIRK: the Map branch only descends into the map's VALUES - it never removes '_keys' from
     * the map itself. A '_keys' entry is therefore stripped only from Map items that are DIRECT
     * elements of a visited list.
     */
    @Test
    void removeKeysOnlyStripsKeysOfListItemsReachedThroughMaps() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)
        Map direct = [_keys: [i: 1]]
        Map listItem = [_keys: [i: 2]]
        Map source = [direct: direct, nestedList: [listItem]]

        merger.removeKeys(source)

        assertTrue(direct.containsKey('_keys'))             // a plain map value keeps its marker
        assertFalse(listItem.containsKey('_keys'))          // a direct list item loses it
    }

    @Test
    void removeKeysIgnoresScalars() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)

        merger.removeKeys('text')
        merger.removeKeys(null)
    }

    // =====================================================================
    // getItemId
    // =====================================================================

    @Test
    void getItemIdUsesEntityIdProperty() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)

        assertEquals('C', merger.getItemId([code: 'C'], projectMeta))
    }

    @Test
    void getItemIdUsesSingleItemIdProperty() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)

        assertEquals('T1', merger.getItemId([teamId: 'T1'], teamMeta))
    }

    @Test
    void getItemIdBuildsCompositeKeyMap() {
        DslObject meta = DslTestModels.multiIdModel()
        DslObject itemMeta = DslTestModels.rowsMeta(meta)
        MergeObjectTraverse merger = new MergeObjectTraverse(meta)

        assertEquals([code: 'C1', role: 'R1'],
                merger.getItemId([code: 'C1', role: 'R1', text: 'x'], itemMeta))
    }

    @Test
    void getItemIdReturnsNullWithoutIdProperties() {
        DslObject meta = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(meta)
        MergeObjectTraverse merger = new MergeObjectTraverse(meta)

        assertNull(merger.getItemId([text: 'x'], itemMeta))
    }

    @Test
    void getItemIdPrefersEntityIdOverItemId() {
        DslObject meta = from(object([
                key: string().entityId(),
                alt: string().itemId(),
        ])).json(false).build()
        MergeObjectTraverse merger = new MergeObjectTraverse(meta)

        assertEquals('K', merger.getItemId([key: 'K', alt: 'A'], meta))
    }

    // =====================================================================
    // List items
    // =====================================================================

    @Test
    void existingItemIsUpdatedInPlaceById() {
        MapExt entity = tree()
        MapExt team = teams(entity).lookupId('T1')

        MergeObjectTraverse.merge(entity, [teams: [[teamId: 'T1', name: 'Backend2']]], projectMeta)

        assertEquals(2, teams(entity).size())
        assertSame(team, teams(entity).lookupId('T1'))
        assertEquals('Backend2', team.get('name'))
    }

    @Test
    void missingItemIsCreatedWithItemModel() {
        MapExt entity = tree()

        MergeObjectTraverse.merge(entity, [teams: [[teamId: 'T3', name: 'Data']]], projectMeta)

        ListExt<MapExt> teams = teams(entity)
        assertEquals(3, teams.size())
        MapExt created = teams.lookupId('T3')
        assertSame(teamMeta, created.getModel())
        assertEquals('Data', created.get('name'))
    }

    /**
     * QUIRK: '_keys' entries are re-put through ModelUtils.convertByProperty unconditionally.
     * That converter returns null for a String property whose value is a String ("not modified"),
     * so a string item id is nulled, the lookup misses and the item is APPENDED as a duplicate
     * (teamId == null) instead of matching the existing one.
     */
    @Test
    void stringKeysAreNulledAndItemIsDuplicated() {
        MapExt entity = tree()
        Map patch = [teams: [[teamId: 'T1', name: 'Backend2', _keys: [teamId: 'T1']]]]

        MergeObjectTraverse.merge(entity, patch, projectMeta)

        ListExt<MapExt> teams = teams(entity)
        assertEquals(3, teams.size())                       // duplicate appended
        assertEquals('T1', teams.get(0).get('teamId'))      // original kept
        assertNull(teams.get(2).get('teamId'))              // id nulled by the conversion
        assertEquals('Backend2', teams.get(2).get('name'))
    }

    @Test
    void numericKeysAreConvertedBeforeLookup() {
        DslObject meta = DslTestModels.numSingleModel()
        DslObject itemMeta = DslTestModels.numRowsItemMeta(meta)
        MapExt item = new MapExt(itemMeta).tap { put('numId', 3); put('label', 'old') }
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('nums', new ListExt<MapExt>(itemMeta).tap { add(item) })
        }

        MergeObjectTraverse.merge(entity, [nums: [[_keys: [numId: '3'], label: 'new']]], meta)

        ListExt<MapExt> nums = list(entity, 'nums')
        assertEquals(1, nums.size())
        assertSame(item, nums.get(0))
        assertEquals(3, item.get('numId'))                  // converted from the string key
        assertEquals('new', item.get('label'))
        assertFalse(item.containsKey('_keys'))
    }

    @Test
    void deleteFlagRemovesMatchedItem() {
        DslObject meta = DslTestModels.numSingleModel()
        DslObject itemMeta = DslTestModels.numRowsItemMeta(meta)
        MapExt first = new MapExt(itemMeta).tap { put('numId', 3); put('label', 'a') }
        MapExt second = new MapExt(itemMeta).tap { put('numId', 4); put('label', 'b') }
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('nums', new ListExt<MapExt>(itemMeta).tap { add(first); add(second) })
        }

        MergeObjectTraverse.merge(entity, [nums: [[_keys: [numId: '3'], _delete: true]]], meta)

        ListExt<MapExt> nums = list(entity, 'nums')
        assertEquals(1, nums.size())
        assertEquals(4, nums.get(0).get('numId'))
    }

    @Test
    void deleteFlagOnMissingItemFails() {
        DslObject meta = DslTestModels.numSingleModel()
        DslObject itemMeta = DslTestModels.numRowsItemMeta(meta)
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('nums', new ListExt<MapExt>(itemMeta))
        }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(entity, [nums: [[_keys: [numId: '9'], _delete: true]]], meta, 'E9')
        }

        assertTrue(ex.message.contains('Deleted id not found: 9 on entity: E9'))
    }

    /**
     * QUIRK: the missing-item guard uses Groovy truthiness ({@code !fromItem.get('_delete')}),
     * while the matched-item guard uses identity ({@code true == fromItem.get('_delete')}). A
     * truthy non-boolean marker ('yes') thus triggers the guard for a missing item but is treated
     * as a plain update when the item exists.
     */
    @Test
    void truthyDeleteFlagOnMissingItemFails() {
        DslObject meta = DslTestModels.numSingleModel()
        DslObject itemMeta = DslTestModels.numRowsItemMeta(meta)
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('nums', new ListExt<MapExt>(itemMeta))
        }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(entity, [nums: [[_keys: [numId: '9'], _delete: 'yes']]], meta, 'E9')
        }

        assertTrue(ex.message.contains('Deleted id not found: 9 on entity: E9'))
    }

    @Test
    void falseDeleteFlagOnMissingItemCreatesItem() {
        DslObject meta = DslTestModels.numSingleModel()
        DslObject itemMeta = DslTestModels.numRowsItemMeta(meta)
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('nums', new ListExt<MapExt>(itemMeta))
        }

        MergeObjectTraverse.merge(entity, [nums: [[_keys: [numId: '9'], label: 'x', _delete: false]]], meta)

        ListExt<MapExt> nums = list(entity, 'nums')
        assertEquals(1, nums.size())
        assertEquals(false, nums.get(0).get('_delete'))
    }

    @Test
    void compositeItemIdMatchesExistingItem() {
        DslObject meta = DslTestModels.multiIdModel()
        DslObject itemMeta = DslTestModels.rowsMeta(meta)
        MapExt row = new MapExt(itemMeta).tap { put('code', 'C1'); put('role', 'R1'); put('text', 'old') }
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('rows', new ListExt<MapExt>(itemMeta).tap { add(row) })
        }

        MergeObjectTraverse.merge(entity, [rows: [[code: 'C1', role: 'R1', text: 'new']]], meta)

        ListExt<MapExt> rows = list(entity, 'rows')
        assertEquals(1, rows.size())
        assertSame(row, rows.get(0))
        assertEquals('new', row.get('text'))
    }

    /** QUIRK: an item model without id properties always yields a null id, so every patch item is appended. */
    @Test
    void keylessItemsAreAlwaysAppended() {
        DslObject meta = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(meta)
        MapExt row = new MapExt(itemMeta).tap { put('text', 'old') }
        MapExt entity = new MapExt(meta).tap {
            put('code', 'C')
            put('rows', new ListExt<MapExt>(itemMeta).tap { add(row) })
        }

        MergeObjectTraverse.merge(entity, [rows: [[text: 'new']]], meta)

        ListExt<MapExt> rows = list(entity, 'rows')
        assertEquals(2, rows.size())
        assertEquals('old', rows.get(0).get('text'))
        assertEquals('new', rows.get(1).get('text'))
    }

    @Test
    void unknownPropertyInCreatedItemIsRejected() {
        MapExt entity = tree()

        assertThrows(FrameworkException) {
            MergeObjectTraverse.merge(entity, [teams: [[teamId: 'T9', name: 'X', bogus: 'b']]], projectMeta)
        }
    }

    @Test
    void unknownPropertyOnUpdatedItemIsCopiedRaw() {
        MapExt entity = tree()

        MergeObjectTraverse.merge(entity, [teams: [[teamId: 'T1', bogus: 'b']]], projectMeta)

        assertEquals('b', teams(entity).lookupId('T1').get('bogus'))
    }

    // =====================================================================
    // oneOf
    // =====================================================================

    @Test
    void oneOfItemIsUpdatedBySharedId() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt person = DslTestValues.personNode(one.person, 'P1', 'Alice', null)
        MapExt entity = DslTestValues.oneOfNodesRoot(one, [person])

        MergeObjectTraverse.merge(entity, [nodes: [[kind: 'person', id: 'P1', lastName: 'Smith']]], one.root)

        ListExt<MapExt> nodes = list(entity, 'nodes')
        assertEquals(1, nodes.size())
        assertSame(person, nodes.get(0))
        assertEquals('Alice', person.get('firstName'))
        assertEquals('Smith', person.get('lastName'))
    }

    @Test
    void missingOneOfItemIsCreatedWithPolymorphicModel() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt entity = DslTestValues.oneOfNodesRoot(one, [DslTestValues.personNode(one.person, 'P1', 'Alice', null)])

        MergeObjectTraverse.merge(entity, [nodes: [[kind: 'org', id: 'O9', companyName: 'New']]], one.root)

        ListExt<MapExt> nodes = list(entity, 'nodes')
        assertEquals(2, nodes.size())
        assertSame(one.org, nodes.get(1).getModel())
        assertEquals('New', nodes.get(1).get('companyName'))
    }

    @Test
    void oneOfArmSwitchRearmsModelAndPrunesOldArmProperties() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt person = DslTestValues.personNode(one.person, 'P1', 'Alice', null)
        MapExt entity = DslTestValues.oneOfNodesRoot(one, [person])

        MergeObjectTraverse.merge(entity, [nodes: [[kind: 'org', id: 'P1', companyName: 'ACME']]], one.root)

        ListExt<MapExt> nodes = list(entity, 'nodes')
        MapExt node = nodes.get(0)
        assertSame(one.org, node.getModel())                // model re-attached in remove mode
        assertEquals('org', node.get('kind'))
        assertEquals('ACME', node.get('companyName'))
        assertFalse(node.containsKey('firstName'))          // old-arm property pruned
        assertEquals(3, node.size())
    }

    @Test
    void unknownOneOfDiscriminatorFails() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt entity = DslTestValues.oneOfNodesRoot(one, [DslTestValues.personNode(one.person, 'P1', 'Alice', null)])

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(entity, [nodes: [[kind: 'alien', id: 'X']]], one.root, 'E1')
        }

        assertTrue(ex.message.contains('OneOf type not found for entity : E1 on path: $.nodes[0]'))
    }

    @Test
    void oneOfObjectPropertyIsUpdatedInPlace() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt cat = DslTestValues.of(pet.cat, [kind: 'cat', lives: 9] as Map<String, Object>)
        MapExt entity = new MapExt(pet.root).tap { put('code', 'C'); put('pet', cat) }

        MergeObjectTraverse.merge(entity, [pet: [kind: 'cat', lives: 8]], pet.root)

        assertSame(cat, entity.get('pet'))
        assertEquals(8, cat.get('lives'))
    }

    @Test
    void oneOfObjectPropertyArmSwitchPrunesOldArm() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt cat = DslTestValues.of(pet.cat, [kind: 'cat', lives: 9] as Map<String, Object>)
        MapExt entity = new MapExt(pet.root).tap { put('code', 'C'); put('pet', cat) }

        MergeObjectTraverse.merge(entity, [pet: [kind: 'dog', breed: 'lab']], pet.root)

        assertSame(cat, entity.get('pet'))
        assertSame(pet.dog, cat.getModel())
        assertEquals('dog', cat.get('kind'))
        assertEquals('lab', cat.get('breed'))
        assertFalse(cat.containsKey('lives'))
    }

    /**
     * QUIRK: creating a missing one-of OBJECT property falls into MapExt.makeMap, whose
     * pathObject() casts the DslOneOf model to DslObject - the patch is rejected with a
     * ClassCastException instead of being resolved through the discriminator.
     */
    @Test
    void missingOneOfObjectPropertyFails() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt entity = new MapExt(pet.root).tap { put('code', 'C') }

        assertThrows(ClassCastException) {
            MergeObjectTraverse.merge(entity, [pet: [kind: 'cat', lives: 8]], pet.root)
        }
    }

    @Test
    void unknownOneOfObjectDiscriminatorFails() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt cat = DslTestValues.of(pet.cat, [kind: 'cat', lives: 9] as Map<String, Object>)
        MapExt entity = new MapExt(pet.root).tap { put('code', 'C'); put('pet', cat) }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeObjectTraverse.merge(entity, [pet: [kind: 'alien']], pet.root, 'E1')
        }

        assertEquals('OneOf type not found for entity : E1 on path: $.pet', ex.message)
    }

    // =====================================================================
    // Traversal stack
    // =====================================================================

    @Test
    void stackIsBalancedAfterApply() {
        MergeObjectTraverse merger = new MergeObjectTraverse(projectMeta)

        merger.apply(tree(), [
                name : 'X',
                teams: [[teamId: 'T1', members: [[userId: 'U1', name: 'Z']]]],
        ] as Map)

        assertEquals([] as List<String>, merger.stack)
    }

    // =====================================================================
    // Fixtures
    // =====================================================================

    private MapExt tree() {
        MapExt u1 = DslTestValues.member(memberMeta, 'U1', 'Alice', true,
                [DslTestValues.skill(skillMeta, 'S1', 3, 4.5)])
        MapExt u2 = DslTestValues.member(memberMeta, 'U2', 'Bob', false,
                [DslTestValues.skill(skillMeta, 'S2', 2, 3.0)])
        MapExt t1 = DslTestValues.team(teamMeta, 'T1', 'Backend', [u1])
        MapExt t2 = DslTestValues.team(teamMeta, 'T2', 'Frontend', [u2])
        DslTestValues.project(projectMeta, 'PRJ1', 'Apollo', 1000.0, [t1, t2])
    }

    private static ListExt<MapExt> teams(MapExt entity) {
        (ListExt<MapExt>) entity.get('teams')
    }

    private static ListExt<MapExt> list(MapExt entity, String property) {
        (ListExt<MapExt>) entity.get(property)
    }

    /** One-off model for the json-property branch; no shared fixture covers a json payload. */
    private static DslObject jsonModel() {
        from(object([
                code   : string().entityId(),
                payload: json(),
                name   : string(),
        ])).json(false).build()
    }

    /** One-off nested-object model for the address branch; shared fixtures use different shapes. */
    private static DslObject addressModel() {
        from(object([
                code   : string().entityId(),
                address: object([city: string(), zip: string()]),
        ])).json(false).build()
    }

}
