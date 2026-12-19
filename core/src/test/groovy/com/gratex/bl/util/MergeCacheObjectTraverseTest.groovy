// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavioral pin for {@link MergeCacheObjectTraverse}: refreshes a cached entity from a freshly
 * read one, mutating the cache IN PLACE and returning the same root instance. Only MISSING values
 * are filled - existing values are never overwritten - and paths listed in the projection are
 * skipped.
 *
 * The suite covers every branch of {@code apply/applyProperties/recursiveApply/pathCovered}:
 * scalars, null patch values, object and list properties present or missing, simple-type arrays,
 * per-item id merging, projection matching (whole subtree and exact nested path), one-of arrays,
 * and the error contracts.
 *
 * QUIRK-marked tests pin non-obvious but established behaviors, verified by reading the current
 * implementation - they are not bug claims. They must be reproduced identically by a rewrite of
 * MergeCacheObjectTraverse and may only change together with a deliberate behavior change.
 */
@CompileStatic
class MergeCacheObjectTraverseTest {

    private DslObject root, teamMeta, detailsMeta

    @BeforeEach
    void setUp() {
        root = DslTestModels.dbProjectModel()
        teamMeta = DslTestModels.dbTeamMeta(root)
        detailsMeta = DslTestModels.dbDetailsMeta(root)
    }

    // =====================================================================
    // Root contract
    // =====================================================================

    @Test
    void mergeReturnsSameCachedInstance() {
        MapExt cached = teamsTree()

        MapExt result = MergeCacheObjectTraverse.merge(cached, [code: 'PRJ1'], root, [])

        assertSame(cached, result)
    }

    @Test
    void applyFillsMissingScalar() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1') }

        MergeCacheObjectTraverse.merge(cached, [name: 'Apollo'], root, [])

        assertEquals('Apollo', cached.get('name'))
    }

    @Test
    void existingScalarIsNotOverwritten() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('name', 'Cached') }

        MergeCacheObjectTraverse.merge(cached, [name: 'Fresh'], root, [])

        assertEquals('Cached', cached.get('name'))
    }

    @Test
    void unknownTopLevelPropertyIsCopiedRaw() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1') }

        MergeCacheObjectTraverse.merge(cached, [newField: 'top'], root, [])

        assertEquals('top', cached.get('newField'))
    }

    // =====================================================================
    // Null patch values
    // =====================================================================

    /** QUIRK: a null patch value for an absent key is STORED as a null entry (the key appears). */
    @Test
    void nullPatchValueIsStoredForMissingKey() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1') }

        MergeCacheObjectTraverse.merge(cached, [name: null, details: null], root, [])

        assertTrue(cached.containsKey('name'))
        assertNull(cached.get('name'))
        assertTrue(cached.containsKey('details'))
        assertNull(cached.get('details'))
    }

    /** QUIRK: a null patch value never removes an existing non-null value - it is simply ignored. */
    @Test
    void nullPatchValueDoesNotRemoveExistingKey() {
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'keep'] as Map<String, Object>)
        MapExt cached = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('details', details)
        }

        MergeCacheObjectTraverse.merge(cached, [name: null, details: null], root, [])

        assertEquals('Apollo', cached.get('name'))
        assertSame(details, cached.get('details'))
    }

    // =====================================================================
    // Object properties
    // =====================================================================

    @Test
    void existingObjectIsMergedInPlace() {
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'keep'] as Map<String, Object>)
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', details) }

        MergeCacheObjectTraverse.merge(cached,
                [details: [note: 'fresh', id: 'D2', extra: 'x']], root, [])

        assertSame(details, cached.get('details'))
        assertEquals('keep', details.get('note'))           // existing values never overwritten
        assertEquals('D1', details.get('id'))
        assertEquals('x', details.get('extra'))             // missing value filled raw
    }

    @Test
    void missingObjectIsCopiedAsRawMap() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1') }
        Map readDetails = [id: 'D1', note: 'n']

        MergeCacheObjectTraverse.merge(cached, [details: readDetails], root, [])

        assertSame(readDetails, cached.get('details'))
        assertFalse(cached.get('details') instanceof MapExt) // no model conversion on the fill path
    }

    /**
     * QUIRK: with a plain-Map target recursiveApply builds and returns a converted MapExt copy,
     * but applyProperties ignores that return value - the stored plain map stays untouched and
     * unconverted.
     */
    @Test
    void existingPlainMapTargetIsNotConverted() {
        Map plainDetails = [id: 'D1', note: 'keep']
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', plainDetails) }

        MergeCacheObjectTraverse.merge(cached, [details: [note: 'fresh', extra: 'x']], root, [])

        assertSame(plainDetails, cached.get('details'))
        assertEquals([id: 'D1', note: 'keep'], plainDetails)
    }

    @Test
    void mapPatchOnScalarTargetFails() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', 'scalar') }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeCacheObjectTraverse.merge(cached, [details: [note: 'x']], root, [])
        }

        assertEquals('Recursive merge cache error. Expected map in target object for path in patch : details',
                ex.message)
    }

    @Test
    void listPatchOnScalarTargetFails() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', 'scalar') }

        assertThrows(ClassCastException) {
            MergeCacheObjectTraverse.merge(cached, [details: ['a']], root, [])
        }
    }

    // =====================================================================
    // Projection
    // =====================================================================

    @Test
    void projectionSkipsWholeSubtree() {
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'keep'] as Map<String, Object>)
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', details) }

        MergeCacheObjectTraverse.merge(cached, [details: [note: 'fresh', extra: 'x']], root, ['details'])

        assertEquals('keep', details.get('note'))
        assertFalse(details.containsKey('extra'))
    }

    @Test
    void projectionMatchesExactNestedPathOnly() {
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1'] as Map<String, Object>)
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('details', details) }

        MergeCacheObjectTraverse.merge(cached,
                [details: [note: 'fresh', id: 'D2']], root, ['details.note'])

        assertFalse(details.containsKey('note'))            // covered path is not filled
        assertEquals('D1', details.get('id'))               // other paths still respect "no overwrite"
    }

    @Test
    void projectionSkipsListPath() {
        MapExt cached = teamsTree()

        MergeCacheObjectTraverse.merge(cached, [teams: [[teamId: 'T1', status: 'new']]], root, ['teams'])

        assertEquals(2, teams(cached).size())
        assertNull(teams(cached).lookupId('T1').get('status'))
    }

    @Test
    void projectionSkipsMissingSubtree() {
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1') }

        MergeCacheObjectTraverse.merge(cached, [details: [id: 'D1']], root, ['details'])

        assertFalse(cached.containsKey('details'))
    }

    @Test
    void pathCoveredJoinsStackWithDots() {
        MergeCacheObjectTraverse merger = new MergeCacheObjectTraverse(root, ['details.note'])
        merger.stack.addAll(['details', 'note'])
        assertTrue(merger.pathCovered())

        merger.stack.removeLast()
        assertFalse(merger.pathCovered())                   // prefix alone is not enough
    }

    // =====================================================================
    // List properties
    // =====================================================================

    @Test
    void listItemsAreMergedByIdAndUnmatchedItemsIgnored() {
        MapExt cached = teamsTree()

        MergeCacheObjectTraverse.merge(cached, [teams: [
                [teamId: 'T1', status: 'new', name: 'Changed'],
                [teamId: 'T99', name: 'Unknown'],
        ]], root, [])

        ListExt<MapExt> teams = teams(cached)
        assertEquals(2, teams.size())                       // T99 is not added
        assertNull(teams.lookupId('T99'))
        assertEquals('new', teams.lookupId('T1').get('status'))
        assertEquals('Backend', teams.lookupId('T1').get('name'))
    }

    @Test
    void listItemUnknownPropertyIsRejected() {
        MapExt cached = teamsTree()

        assertThrows(FrameworkException) {
            MergeCacheObjectTraverse.merge(cached, [teams: [[teamId: 'T1', newField: 'x']]], root, [])
        }
    }

    @Test
    void listItemKeysMarkerIsRejected() {
        MapExt cached = teamsTree()

        assertThrows(FrameworkException) {
            MergeCacheObjectTraverse.merge(cached, [teams: [[teamId: 'T1', _keys: [teamId: 'T1']]]], root, [])
        }
    }

    /**
     * QUIRK: the cache merge has no delete semantics. '_delete' is not interpreted - on a matched
     * item it is copied into the cache as an ordinary reserved key and the item stays.
     */
    @Test
    void deleteFlagIsIgnoredAndCopied() {
        MapExt cached = teamsTree()

        MergeCacheObjectTraverse.merge(cached, [teams: [[teamId: 'T1', _delete: true]]], root, [])

        assertEquals(2, teams(cached).size())
        assertEquals(true, teams(cached).lookupId('T1').get('_delete'))
    }

    /** QUIRK: a simple-type array already present in the cache is never refreshed (the list branch is skipped). */
    @Test
    void simpleTypeListIsNotRefreshedWhenPresent() {
        DslObject meta = DslTestModels.simpleArrayModel()
        List<String> tags = ['a']
        MapExt cached = new MapExt(meta).tap { put('code', 'C'); put('tags', tags) }

        MergeCacheObjectTraverse.merge(cached, [tags: ['x', 'y']], meta, [])

        assertSame(tags, cached.get('tags'))
        assertEquals(['a'], tags)
    }

    @Test
    void simpleTypeListIsCopiedRawWhenMissing() {
        DslObject meta = DslTestModels.simpleArrayModel()
        MapExt cached = new MapExt(meta).tap { put('code', 'C') }
        List<String> patch = ['x', 'y']

        MergeCacheObjectTraverse.merge(cached, [tags: patch], meta, [])

        assertSame(patch, cached.get('tags'))
    }

    /** No array meta for an unmodelled list property: recursiveApply leaves the existing list as is. */
    @Test
    void unmodelledListPropertyIsLeftUnchanged() {
        List<String> existing = ['a']
        MapExt cached = new MapExt(root).tap { put('code', 'PRJ1'); put('extra', existing) }

        MergeCacheObjectTraverse.merge(cached, [extra: ['x']], root, [])

        assertSame(existing, cached.get('extra'))
        assertEquals(['a'], existing)
    }

    /**
     * QUIRK: a ListExt patch against a plain-List target takes the {@code from instanceof ListExt}
     * branch, creates a NEW ListExt and switches toCol to it. Item lookup then runs against that
     * new EMPTY list, so nothing matches and the stored plain list (including its modelled item)
     * is left untouched. The caller also discards recursiveApply's return value.
     */
    @Test
    void listExtPatchAgainstPlainListTargetIsDiscarded() {
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1', name: 'Backend'] as Map<String, Object>)
        List targetList = [team]
        MapExt cached = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('teams', targetList)
        }
        ListExt<MapExt> patch = new ListExt<MapExt>(teamMeta)
        patch.add(DslTestValues.of(teamMeta, [teamId: 'T1', status: 'new'] as Map<String, Object>))

        MergeCacheObjectTraverse.merge(cached, [teams: patch], root, [])

        assertSame(targetList, cached.get('teams'))
        assertNull(team.get('status'))                          // lookup ran against the new empty list
    }

    /**
     * QUIRK: for a complex list only a ListExt target or a ListExt patch is handled - a plain
     * target List with a plain patch List leaves the local toList null and the first item lookup
     * throws NullPointerException.
     */
    @Test
    void plainComplexListTargetWithPlainPatchFails() {
        MapExt cached = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('teams', [[teamId: 'T1', name: 'Backend']])
        }

        assertThrows(NullPointerException) {
            MergeCacheObjectTraverse.merge(cached, [teams: [[teamId: 'T1', status: 'new']]], root, [])
        }
    }

    // =====================================================================
    // Root conversion
    // =====================================================================

    @Test
    void plainRootMapIsConvertedToMapExt() {
        Map plain = [code: 'PRJ1']

        MapExt result = MergeCacheObjectTraverse.merge(plain, [name: 'Apollo'], root, [])

        assertNotSame(plain, result)
        assertSame(root, result.getModel())
        assertEquals('PRJ1', result.get('code'))
        assertEquals('Apollo', result.get('name'))
    }

    // =====================================================================
    // oneOf
    // =====================================================================

    @Test
    void oneOfItemMissingPropertiesAreFilled() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt person = DslTestValues.personNode(one.person, 'P1', 'Alice', null)
        MapExt cached = DslTestValues.oneOfNodesRoot(one, [person])

        MergeCacheObjectTraverse.merge(cached, [nodes: [[kind: 'person', id: 'P1', lastName: 'Smith']]], one.root, [])

        ListExt<MapExt> list = nodes(cached)
        assertEquals(1, list.size())
        assertSame(person, list.get(0))
        assertEquals('Alice', person.get('firstName'))
        assertEquals('Smith', person.get('lastName'))
    }

    /**
     * QUIRK: because existing scalars are never overwritten, an arm switch keeps the OLD
     * discriminator value while the model is re-attached to the NEW arm and the old-arm-only
     * properties are pruned.
     */
    @Test
    void oneOfArmSwitchKeepsOldDiscriminator() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt person = DslTestValues.personNode(one.person, 'P1', 'Alice', 'Smith')
        MapExt cached = DslTestValues.oneOfNodesRoot(one, [person])

        MergeCacheObjectTraverse.merge(cached, [nodes: [[kind: 'org', id: 'P1', companyName: 'ACME']]], one.root, [])

        MapExt item = nodes(cached).get(0)
        assertSame(one.org, item.getModel())
        assertEquals('person', item.get('kind'))            // old value kept - cache never overwrites
        assertEquals('ACME', item.get('companyName'))       // missing value filled
        assertFalse(item.containsKey('firstName'))          // pruned by the new arm model
        assertFalse(item.containsKey('lastName'))
    }

    @Test
    void oneOfObjectPropertyMissingValuesAreFilled() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt cat = DslTestValues.of(pet.cat, [kind: 'cat', lives: 9] as Map<String, Object>)
        MapExt cached = new MapExt(pet.root).tap { put('code', 'C'); put('pet', cat) }

        MergeCacheObjectTraverse.merge(cached, [pet: [kind: 'cat', color: 'black']], pet.root, [])

        assertSame(cat, cached.get('pet'))
        assertEquals(9, cat.get('lives'))                   // existing scalar kept
        assertEquals('black', cat.get('color'))             // missing modelled value filled
    }

    @Test
    void unknownOneOfDiscriminatorFails() {
        DslTestModels.OneOfNodesMeta one = DslTestModels.oneOfNodesModel()
        MapExt cached = DslTestValues.oneOfNodesRoot(one, [DslTestValues.personNode(one.person, 'P1', 'Alice', null)])

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeCacheObjectTraverse.merge(cached, [nodes: [[kind: 'alien', id: 'X']]], one.root, [])
        }

        assertEquals('OneOf type not found for path: nodes', ex.message)
    }

    @Test
    void unknownOneOfObjectDiscriminatorFails() {
        DslTestModels.OneOfPetMeta pet = DslTestModels.oneOfPetModel()
        MapExt cat = DslTestValues.of(pet.cat, [kind: 'cat', lives: 9] as Map<String, Object>)
        MapExt cached = new MapExt(pet.root).tap { put('code', 'C'); put('pet', cat) }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            MergeCacheObjectTraverse.merge(cached, [pet: [kind: 'alien']], pet.root, [])
        }

        assertEquals('OneOf type not found on path: pet', ex.message)
    }

    // =====================================================================
    // Traversal stack
    // =====================================================================

    @Test
    void stackIsBalancedAfterApply() {
        MergeCacheObjectTraverse merger = new MergeCacheObjectTraverse(root, [])

        merger.apply(teamsTree(), [name: 'x', teams: [[teamId: 'T1', status: 's']]] as Map)

        assertEquals([] as List<String>, merger.stack)
    }

    // =====================================================================
    // Fixtures
    // =====================================================================

    private MapExt teamsTree() {
        ListExt<MapExt> teams = new ListExt<MapExt>(teamMeta)
        teams.add(DslTestValues.of(teamMeta, [teamId: 'T1', name: 'Backend'] as Map<String, Object>))
        teams.add(DslTestValues.of(teamMeta, [teamId: 'T2', name: 'Frontend'] as Map<String, Object>))

        MapExt cached = new MapExt(root)
        cached.put('code', 'PRJ1')
        cached.put('name', 'Apollo')
        cached.put('teams', teams)
        cached
    }

    private static ListExt<MapExt> teams(MapExt entity) {
        (ListExt<MapExt>) entity.get('teams')
    }

    private static ListExt<MapExt> nodes(MapExt entity) {
        (ListExt<MapExt>) entity.get('nodes')
    }

}
