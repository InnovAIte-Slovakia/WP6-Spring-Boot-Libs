// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.persistence.PersistenceContext
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

/**
 * Behavioral pin for {@link MapDiffUtils#diff()}. These tests define the contract the Java translation
 * has to reproduce one-to-one.
 *
 * Tests marked QUIRK pin non-obvious but established behaviors of the current implementation -
 * verified at runtime, treated as intended, and reproduced identically by the rewrite. They are
 * not bug claims. They may be changed only together with a deliberate behavior change of
 * MapDiffUtils.diff() itself, never silently during refactorings.
 *
 * Modes group into two families. Reverse modes (PATCH, HISTORY) record the OLD value of a changed
 * property; forward modes (PERMISSION, DATABASE) record the NEW value.
 *
 * Every branch of diff() (object / list / scalar x the 4 modes, including the recursive DATABASE
 * persistence-context flows) is exercised by at least one test.
 */
@CompileStatic
class MapDiffUtilsTest {

    private DslObject projectMeta, teamMeta, memberMeta, skillMeta
    private MapExt value
    private MapExt original

    @BeforeEach
    void setUp() {
        projectMeta = DslTestModels.projectModel()
        teamMeta = DslTestModels.teamMeta(projectMeta)
        memberMeta = DslTestModels.memberMeta(teamMeta)
        skillMeta = DslTestModels.skillMeta(memberMeta)
        value = standardTree()
        original = standardTree()
    }

    // =====================================================================
    // isPatch
    // =====================================================================

    @Test
    void isPatchOnlyTrueForReverseModes() {
        assertTrue(MapDiffUtils.isPatch(MapDiffUtils.DiffMode.PATCH))
        assertTrue(MapDiffUtils.isPatch(MapDiffUtils.DiffMode.HISTORY))
        assertFalse(MapDiffUtils.isPatch(MapDiffUtils.DiffMode.PERMISSION))
        assertFalse(MapDiffUtils.isPatch(MapDiffUtils.DiffMode.DATABASE))
    }

    // =====================================================================
    // Simple values
    // =====================================================================

    @Test
    void noChangeAnywhereProducesNull() {
        assertNull(MapDiffUtils.diff(value, original))
    }

    /** REVERSE rule: changed scalar carries the OLD value; unchanged keys are absent. */
    @Test
    void changedScalarRecordsOldValueInReverseModes() {
        value.put('budget', 2000.0)

        MapExt patch = MapDiffUtils.diff(value, original)
        assertEquals([budget: 1000.0], patch)                               // PATCH

        MapExt history = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.HISTORY)
        assertEquals([budget: 1000.0], history)                             // HISTORY
    }

    /** FORWARD rule: changed scalar carries the NEW value. */
    @Test
    void changedScalarRecordsNewValueInForwardModes() {
        value.put('budget', 2000.0)

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([budget: 2000.0], permission)

        MapExt database = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)
        assertEquals([budget: 2000.0], database)
    }

    /**
     * QUIRK: a property added to the NEW state is recorded with its NEW value in reverse modes
     * (direction depends on whether the property previously existed!), but HISTORY records it
     * as a null entry - the key is present with a null value.
     */
    @Test
    void addedScalarPropertyRecordsNewValueInPatchAndNullInHistory() {
        def v = DslTestValues.of(projectMeta, [code: 'PRJ1', budget: 500.0] as Map<String, Object>)
        def o = DslTestValues.of(projectMeta, [code: 'PRJ1'] as Map<String, Object>)

        MapExt patch = MapDiffUtils.diff(v, o)
        assertEquals([budget: 500.0], patch)                                // PATCH: new value

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)
        assertEquals([budget: null], history)                               // HISTORY: null entry
    }

    /** FastUtils.equal uses compareTo for BigDecimal, so scale-only differences are no change. */
    @Test
    void bigDecimalScaleDifferenceIsNotAChange() {
        value.put('budget', new BigDecimal('1000.00'))                      // original holds 1000.0

        assertNull(MapDiffUtils.diff(value, original))
    }

    @Test
    void bigDecimalDifferentValueRecordsOldValue() {
        value.put('budget', new BigDecimal('1000.50'))

        MapExt patch = MapDiffUtils.diff(value, original)
        assertEquals([budget: 1000.0], patch)
    }

    /** Property set to null counts as removed. Reverse modes record the old value, forward modes REMOVE. */
    @Test
    void nulledScalarRecordsOldValueInPatchAndRemoveInForward() {
        value.put('budget', null)

        MapExt patch = MapDiffUtils.diff(value, original)
        assertEquals([budget: 1000.0], patch)

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(1, permission.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, permission['budget'])
    }

    /** Plain (non-ListExt) arrays are compared as one value: unchanged -> nothing, changed -> old array. */
    @Test
    void simpleScalarArrayIsComparedAsOneValue() {
        def meta = DslTestModels.simpleArrayModel()
        def v = new MapExt(meta); v.put('code', 'P1'); v.put('tags', ['a', 'b'])
        def o = new MapExt(meta); o.put('code', 'P1'); o.put('tags', ['a', 'b'])

        assertNull(MapDiffUtils.diff(v, o))

        v.put('tags', ['a', 'b', 'c'])
        MapExt patch = MapDiffUtils.diff(v, o)

        assertEquals([tags: ['a', 'b']], patch)
    }

    /**
     * QUIRK: a property that is null on BOTH sides still leaks into the diff. The backward
     * pass only asks "is the new value null/empty?" and records the original's entry anyway.
     * PATCH/HISTORY leak {budget: null}, PERMISSION/DATABASE leak the REMOVE marker.
     */
    @Test
    void nullScalarOnBothSidesLeaksIntoDiff() {
        def v = DslTestValues.of(projectMeta, [code: 'PRJ1', budget: null] as Map<String, Object>)
        def o = DslTestValues.of(projectMeta, [code: 'PRJ1', budget: null] as Map<String, Object>)

        MapExt patch = MapDiffUtils.diff(v, o)
        assertEquals([budget: null], patch)

        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(1, permission.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, permission['budget'])
    }

    // =====================================================================
    // Objects inside objects (non-array)
    // =====================================================================

    /** A change deep inside a nested object produces a shallow nested diff, per mode. */
    @Test
    void nestedObjectChangeIsShallowAndModeAware() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt v = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        MapExt o = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        ((MapExt) v.details).put('note', 'changed')

        MapExt patch = MapDiffUtils.diff(v, o)
        assertEquals([details: [note: 'n']], patch)                         // PATCH: old note

        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([details: [note: 'changed']], permission)              // FORWARD: new note

        MapExt database = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.DATABASE)
        assertEquals([details: [note: 'changed']], database)
    }

    /**
     * QUIRK: for a nested object whose NEW value is EMPTY (or missing) the backward pass wins:
     * "empty on the new side" is treated like a DELETED property. The finer nested diff computed
     * by the forward pass is overwritten - reverse modes store the whole OLD object INSTANCE
     * (aliased into the original tree), forward modes store a flat REMOVE marker. Nested REMOVE
     * markers are therefore never observable in the result.
     */
    @Test
    void emptiedObjectPropertyRecordsOldContentOrRemoveMarkers() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt o = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        MapExt oDetails = (MapExt) o.details
        MapExt v = withDetails(root, detailsMeta, [:] as Map<String, Object>)  // present but EMPTY

        MapExt patch = MapDiffUtils.diff(v, o)
        assertEquals(1, patch.size())
        assertSame(oDetails, patch['details'])                          // whole old object, aliased instance

        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(1, permission.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, permission['details'])
    }

    /** QUIRK: whole-object additions keep the SAME instance as the value tree (no clone). */
    @Test
    void addedObjectPropertyKeepsValueInstanceInPatch() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        MapExt v = new MapExt(root); v.put('code', 'PRJ1'); v.put('details', details)
        MapExt o = new MapExt(root); o.put('code', 'PRJ1')

        MapExt patch = MapDiffUtils.diff(v, o)

        assertEquals(1, patch.size())
        assertSame(details, patch['details'])
    }

    /** Array-level oneOf: whenever the item diff is non-empty the discriminator is re-injected. */
    @Test
    void changedOneOfArrayItemReinjectsDiscriminator() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt v = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'N1', 'Alice', 'Smith')])
        MapExt o = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'N1', 'Alice', 'Smith')])
        nodes(v).lookupId('N1').put('firstName', 'Alicia')

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> nodePatch = (ListExt<MapExt>) patch['nodes']
        assertEquals([firstName: 'Alice', kind: 'person', _keys: [id: 'N1']], nodePatch[0])
    }

    /** Removed oneOf array item keeps the discriminator taken from the ORIGINAL item. */
    @Test
    void removedOneOfArrayItemKeepsDiscriminator() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt v = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'N1', 'Alice', 'Smith')])
        MapExt o = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'N1', 'Alice', 'Smith'),
                                                     DslTestValues.orgNode(oneOf.org, 'N2', 'ACME')])

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> nodePatch = (ListExt<MapExt>) patch['nodes']
        assertEquals([kind: 'org', _delete: true, _keys: [id: 'N2']], nodePatch[0])
    }

    /** A changed ORG item is diffed against the ORG arm meta - changed numeric payload (rating)
     *  comes out as the OLD value, compared through diffExistingProperty/diffScalar. */
    @Test
    void changedOrgArrayItemDiffsWithOrgArm() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt orgV = DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')
        orgV.put('rating', 3.5)
        MapExt orgO = DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')
        orgO.put('rating', 3.5)
        MapExt v = DslTestValues.oneOfNodesRoot(oneOf, [orgV])
        MapExt o = DslTestValues.oneOfNodesRoot(oneOf, [orgO])
        nodes(v).lookupId('O1').put('rating', 4.5)

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> nodePatch = (ListExt<MapExt>) patch['nodes']
        assertEquals([rating: 3.5, kind: 'org', _keys: [id: 'O1']], nodePatch[0])
    }

    /** MIXED arms: person and org items in one array are each diffed against THEIR OWN arm -
     *  each patch record carries only the payload of its own arm (no property crossover). */
    @Test
    void mixedArmNodesEachDiffAgainstTheirOwnArm() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt v = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'P1', 'Alice', 'Smith'),
                                                     DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')])
        MapExt o = DslTestValues.oneOfNodesRoot(oneOf, [DslTestValues.personNode(oneOf.person, 'P1', 'Alice', 'Smith'),
                                                     DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')])
        nodes(v).lookupId('P1').put('lastName', 'Smithova')
        nodes(v).lookupId('O1').put('companyName', 'ACME2')

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> nodePatch = (ListExt<MapExt>) patch['nodes']
        assertEquals(2, nodePatch.size())
        assertEquals([lastName: 'Smith', kind: 'person', _keys: [id: 'P1']], nodePatch[0])
        assertEquals([companyName: 'ACME', kind: 'org', _keys: [id: 'O1']], nodePatch[1])
    }

    /** QUIRK: a changed nested object INSIDE the org arm ('address') is recursed into and recorded
     *  as a nested map on the item's patch record. */
    @Test
    void changedNestedAddressInsideOrgArmIsRecordedAsNestedMap() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt orgV = DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')
        orgV.put('address', DslTestValues.address(DslTestValues.orgAddressMeta(oneOf.org), 'Main', 'Bratislava'))
        MapExt orgO = DslTestValues.orgNode(oneOf.org, 'O1', 'ACME')
        orgO.put('address', DslTestValues.address(DslTestValues.orgAddressMeta(oneOf.org), 'Main', 'Bratislava'))
        MapExt v = DslTestValues.oneOfNodesRoot(oneOf, [orgV])
        MapExt o = DslTestValues.oneOfNodesRoot(oneOf, [orgO])

        ((MapExt) nodes(v).lookupId('O1').get('address')).put('city', 'Brno')

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> nodePatch = (ListExt<MapExt>) patch['nodes']
        assertEquals(1, nodePatch.size())
        MapExt record = nodePatch[0]
        assertEquals('org', record.get('kind'))
        assertEquals([id: 'O1'], record.get('_keys'))
        assertEquals([city: 'Bratislava'], record.get('address'))
    }

    // =====================================================================
    // Arrays of objects
    // =====================================================================

    /** REVERSE modes: changed item record carries the old value + _keys; no _action. */
    @Test
    void changedArrayItemRecordsOldValueAndKeysInReverseModes() {
        teams(value).lookupId('T1').put('name', 'Backend2')

        MapExt patch = MapDiffUtils.diff(value, original)
        ListExt<MapExt> patchTeams = teams(patch)
        assertEquals([name: 'Backend', _keys: [teamId: 'T1']], patchTeams[0])          // PATCH
        assertEquals(1, patch.size())                                       // root sparsity: only 'teams'

        MapExt history = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.HISTORY)
        ListExt<MapExt> historyTeams = teams(history)
        assertEquals([name: 'Backend', _keys: [teamId: 'T1']], historyTeams[0])        // HISTORY
        assertEquals(1, history.size())
    }

    /** FORWARD modes: changed item record carries new value + _keys + _action 'update'. */
    @Test
    void changedArrayItemForwardRecordsNewValueKeysAndAction() {
        teams(value).lookupId('T1').put('name', 'Backend2')

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([name: 'Backend2', _keys: [teamId: 'T1'], _action: 'update'], teams(permission)[0])

        MapExt database = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)
        assertEquals([name: 'Backend2', _keys: [teamId: 'T1'], _action: 'update'], teams(database)[0])
    }

    /** PATCH: an added item is stored as a full copy of the NEW item, without _keys/_action/_delete. */
    @Test
    void addedArrayItemIsWholeItemInReversePatch() {
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))

        MapExt patch = MapDiffUtils.diff(value, original)
        ListExt<MapExt> patchTeams = teams(patch)

        assertEquals(1, patchTeams.size())
        assertEquals([teamId: 'T3', name: 'QA', members: []], patchTeams[0])
    }

    /** FORWARD modes: added items carry _action 'create' and stay a full copy of the new item. */
    @Test
    void addedArrayItemForwardCarriesCreateAction() {
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([teamId: 'T3', name: 'QA', members: [], _action: 'create'], patchedTeam(permission, 'T3'))

        MapExt database = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)
        assertEquals([teamId: 'T3', name: 'QA', members: [], _action: 'create'], patchedTeam(database, 'T3'))
    }

    /** PATCH: removed item collapses into {_delete: true, _keys} - no payload at all. */
    @Test
    void removedArrayItemReverseCarriesDeleteMarkerAndKeys() {
        teams(value).remove(teams(value).lookupId('T1'))

        MapExt patch = MapDiffUtils.diff(value, original)

        assertEquals([_delete: true, _keys: [teamId: 'T1']], teams(patch)[0])
    }

    /** FORWARD modes: removed item collapses into {_action: 'delete', _keys}. */
    @Test
    void removedArrayItemForwardCarriesDeleteActionAndKeys() {
        teams(value).remove(teams(value).lookupId('T1'))

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([_action: 'delete', _keys: [teamId: 'T1']], teams(permission)[0])

        MapExt database = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)
        assertEquals([_action: 'delete', _keys: [teamId: 'T1']], teams(database)[0])
    }

    /**
     * Emptied array = the empty ListExt normalizes to a scalar null change, so reverse modes
     * hand back the whole OLD list INSTANCE (aliasing!) while forward modes emit REMOVE.
     * QUIRK: PERMISSION/DATABASE claim a property deletion although "only" emptied.
     */
    @Test
    void emptiedArrayHandsBackWholeOldListInReverseAndRemoveInForward() {
        teams(value).clear()

        MapExt patch = MapDiffUtils.diff(value, original)
        assertEquals(1, patch.size())
        assertSame(original.get('teams'), patch['teams'])                   // reference into the original tree

        MapExt history = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.HISTORY)
        assertSame(original.get('teams'), history['teams'])

        MapExt permission = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(1, permission.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, permission['teams'])
    }

    /** QUIRK: a list whose ORIGINAL property is absent is stored as the SAME ListExt instance (no clone). */
    @Test
    void missingOriginalListAliasesWholeNewList() {
        original.remove('teams')

        MapExt patch = MapDiffUtils.diff(value, original)

        assertEquals(1, patch.size())
        assertSame(value.get('teams'), patch['teams'])
    }

    /**
     * Removing the LAST item of a nested array empties it; the empty list normalizes to null
     * and the team record carries the whole OLD members list, not delete markers. This is the
     * pitfall behind the frequently rediscovered "last item" surprises.
     */
    @Test
    void removingLastNestedArrayItemHandsBackWholeOldList() {
        def valueT1 = teams(value).lookupId('T1')
        def oldMembers = members(teams(original).lookupId('T1'))
        members(valueT1).remove(members(valueT1).lookupId('U1'))

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        assertSame(oldMembers, teamPatch['members'])                        // whole old list, aliased
    }

    /** Item matching is by itemId, not by position: reordering identical items produces no diff. */
    @Test
    void reorderingIdenticalItemsProducesNoDiff() {
        def t1 = teams(value).lookupId('T1')
        def t2 = teams(value).lookupId('T2')
        teams(value).clear()
        teams(value).add(t2)
        teams(value).add(t1)

        assertNull(MapDiffUtils.diff(value, original))
    }

    /** Changing an item's itemId is detected as remove(old id) + add(new id, full content). */
    @Test
    void changingItemIdIsRemovePlusAdd() {
        members(teams(value).lookupId('T1')).lookupId('U1').put('userId', 'U9')

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        ListExt<MapExt> memberPatch = members(teamPatch)
        assertEquals(2, memberPatch.size())

        MapExt addedId = memberPatch.find { it['userId'] == 'U9' }
        assertNotNull(addedId)
        assertEquals('Alice', addedId['name'])                              // full copy under the new id
        assertFalse(addedId.containsKey('_keys'))

        MapExt removedId = memberPatch.find { it['_delete'] == true }
        assertEquals([_delete: true, _keys: [userId: 'U1']], removedId)
    }

    /** Composite itemIds (two itemId properties) match by key maps. */
    @Test
    void compositeItemIdsMatchByFullKey() {
        def meta = DslTestModels.multiIdModel()
        DslObject rowsMeta = DslTestModels.rowsMeta(meta)
        MapExt v = withRows(meta, rowsMeta, 'a', 'b')
        MapExt o = withRows(meta, rowsMeta, 'a', 'b')
        vRows(v).lookupId([code: 'C1', role: 'R2']).put('text', 'b2')

        MapExt patch = MapDiffUtils.diff(v, o)

        ListExt<MapExt> rowPatch = (ListExt<MapExt>) patch['rows']
        assertEquals([text: 'b', _keys: [code: 'C1', role: 'R2']], rowPatch[0])
    }

    /** Nested change two levels deep: both the team and the member records carry their _keys. */
    @Test
    void nestedMemberChangeCarriesKeysAtTwoLevels() {
        members(teams(value).lookupId('T1')).lookupId('U1').put('name', 'Alicia')

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        MapExt memberPatch = members(teamPatch).find { it['_keys'] == [userId: 'U1'] }
        assertNotNull(memberPatch)
        assertEquals([name: 'Alice', _keys: [userId: 'U1']], memberPatch)
    }

    /** Three levels: the change descends team -> member -> skill. */
    @Test
    void deepSkillChangeCarriesKeysAtThreeLevels() {
        def skillList = (ListExt<MapExt>) members(teams(value).lookupId('T1'))[0].get('skills')
        skillList.lookupId('S1').put('level', 5)

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        MapExt memberPatch = members(teamPatch).find { it['_keys'] == [userId: 'U1'] }
        assertNotNull(memberPatch)
        MapExt skillPatch = ((ListExt<MapExt>) memberPatch['skills']).find { it['_keys'] == [skillId: 'S1'] }
        assertNotNull(skillPatch)
        assertEquals(3, skillPatch['level'])                                // OLD value
    }

    /** Added nested member: the parent team record still carries _keys; the added member carries
     * none - it is identified by its own id field (full copy incl. id). */
    @Test
    void nestedMemberAddedCarriesKeysAtBothLevels() {
        MapExt addedMember = DslTestValues.member(memberMeta, 'U2', 'Bob', true, [])
        members(teams(value).lookupId('T1')).add(addedMember)

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        assertTrue(teamPatch.containsKey('_keys'))                          // parent level
        MapExt memberPatch = members(teamPatch).find { it['userId'] == 'U2' }
        assertNotNull(memberPatch)
        assertEquals('Bob', memberPatch['name'])
        assertFalse(memberPatch.containsKey('_keys'))                       // added -> no _keys
    }

    /** Removed nested member (the list STAYS non-empty): the member record collapses into
     * {_delete: true, _keys} and the team record carries its _keys. Removing the LAST member
     * instead hands back the whole old list - see removingLastNestedArrayItemHandsBackWholeOldList. */
    @Test
    void nestedMemberRemovedCarriesDeleteAndKeys() {
        // keep T1.members non-empty after the removal: an unchanged U3 exists in BOTH trees
        MapExt removedMember = DslTestValues.member(memberMeta, 'U3', 'Carol', true, [])
        members(teams(value).lookupId('T1')).add(removedMember)
        members(teams(original).lookupId('T1'))
                .add(DslTestValues.member(memberMeta, 'U3', 'Carol', true, []))
        members(teams(value).lookupId('T1')).remove(members(teams(value).lookupId('T1')).lookupId('U1'))

        MapExt patch = MapDiffUtils.diff(value, original)

        MapExt teamPatch = patchedTeam(patch, 'T1')
        MapExt memberPatch = members(teamPatch).find { it['_keys'] == [userId: 'U1'] }
        assertNotNull(memberPatch)
        assertEquals([_delete: true, _keys: [userId: 'U1']], memberPatch)
    }

    // =====================================================================
    // DATABASE mode without persistence contexts
    // =====================================================================

    /** B5 safety valve: mixed _action entries make DATABASE return the whole NEW list instead. */
    @Test
    void databaseMixedListActionsFallBackToWholeList() {
        teams(value).lookupId('T1').put('name', 'Backend2')                 // update
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))         // create
        teams(value).remove(teams(value).lookupId('T2'))                    // delete

        MapExt patch = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)

        assertEquals(1, patch.size())
        assertSame(value.get('teams'), patch['teams'])                      // whole new list, same reference
    }

    /** Uniform actions are listed normally: add-only -> two create records. */
    @Test
    void databaseUniformListActionsAreListedNormally() {
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))
        teams(value).add(DslTestValues.team(teamMeta, 'T4', 'Support', []))

        MapExt patch = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.DATABASE)

        ListExt<MapExt> patchTeams = teams(patch)
        assertEquals(2, patchTeams.size())
        patchTeams.each { assertEquals('create', it['_action']) }
    }

    /** Contrast for the B5 valve: PERMISSION has no such check, mixed actions stay itemized. */
    @Test
    void permissionMixedListActionsStayItemized() {
        teams(value).lookupId('T1').put('name', 'Backend2')
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))
        teams(value).remove(teams(value).lookupId('T2'))

        MapExt patch = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)

        ListExt<MapExt> patchTeams = teams(patch)
        assertEquals(3, patchTeams.size())
        assertEquals(['update', 'create', 'delete'] as Set,
                new HashSet(patchTeams.collect { it['_action'] }))
    }

    // =====================================================================
    // HISTORY specifics
    // =====================================================================

    /** Whole objects flagged skipHistory disappear from history records entirely. */
    @Test
    void historySkipsWholeObjectsWithSkipHistory() {
        def meta = DslTestModels.skipHistoryModel()
        DslObject detailsMeta = ((DslObject) meta.selectOne('details')).asObject()
        MapExt v = withDetailsNoTeams(meta, detailsMeta, true)
        MapExt o = withDetailsNoTeams(meta, detailsMeta, true)
        ((MapExt) v.details).put('note', 'changed')

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))
    }

    /** Properties flagged skipHistory do not contribute to history records. */
    @Test
    void historySkipsPropertiesWithSkipHistory() {
        def meta = DslTestModels.skipHistoryModel()
        DslObject detailsMeta = ((DslObject) meta.selectOne('details')).asObject()
        MapExt v = withDetailsNoTeams(meta, detailsMeta, false)
        MapExt o = withDetailsNoTeams(meta, detailsMeta, false)
        v.put('frozen', 'CHANGED')

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))
    }

    /** skipHistory excludes only itself; other changes of the same record still surface. */
    @Test
    void historySkipHistoryDoesNotHideOtherChanges() {
        def meta = DslTestModels.skipHistoryModel()
        DslObject detailsMeta = ((DslObject) meta.selectOne('details')).asObject()
        MapExt v = withDetailsNoTeams(meta, detailsMeta, false)
        MapExt o = withDetailsNoTeams(meta, detailsMeta, false)
        v.put('frozen', 'CHANGED')
        v.put('mutable', 'a1')

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)
        assertEquals([mutable: 'a'], history)                               // only the unskipped property
    }

    /** skipHistory is also respected on the backward pass (property removed in the new state). */
    @Test
    void historySkipsRemovedSkipHistoryProperties() {
        def meta = DslTestModels.skipHistoryModel()
        DslObject detailsMeta = ((DslObject) meta.selectOne('details')).asObject()
        MapExt o = withDetailsNoTeams(meta, detailsMeta, false)             // frozen present
        MapExt v = new MapExt(meta).tap {
            put('code', 'X1')
            put('mutable', 'a')                                             // frozen key ABSENT
        }

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))
    }

    /**
     * QUIRK: history record of a DELETED nested object carries _delete:true but ALL its scalar
     * properties - including the itemId - are nulled, so the record can not be identified by id.
     */
    @Test
    void historyDeletedObjectRecordNulledFields() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt v = withDetails(root, detailsMeta)                 // code + name only, NO details
        MapExt o = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)

        assertEquals([details: [id: null, note: null, _delete: true]], history)
    }

    /** Deleted scalar property is recorded with its old value. */
    @Test
    void historyDeletedScalarRecordsOldValue() {
        def v = DslTestValues.of(projectMeta, [code: 'PRJ1'] as Map<String, Object>)
        def o = DslTestValues.of(projectMeta, [code: 'PRJ1', budget: 1000.0] as Map<String, Object>)

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)
        assertEquals([budget: 1000.0], history)
    }

    /** Changed nested object records old values, same as PATCH. */
    @Test
    void historyChangedNestedObjectRecordsOldValues() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt v = withDetails(root, detailsMeta, [id: 'D1', note: 'changed'] as Map<String, Object>)
        MapExt o = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)
        assertEquals([details: [note: 'n']], history)
    }

    /**
     * QUIRK: HISTORY silently drops ADDED array items. An {_delete:true, _keys} record is
     * constructed in the source but never added to the result; with nothing else changed the
     * whole diff becomes null. (Verified intent: "nothing existed before -> nothing recorded".)
     */
    @Test
    void historyAddedArrayItemIsSilentlyDropped() {
        teams(value).add(DslTestValues.team(teamMeta, 'T3', 'QA', []))

        assertNull(MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.HISTORY))
    }

    /**
     * HISTORY: REMOVED array items are recorded as FULL OLD content with NO _keys and NO
     * _delete marker (identifiable via the itemId property itself). The nested lists inside
     * the record are shared instances of the original tree (aliasing).
     */
    @Test
    void historyRemovedArrayItemIsFullOldItemNoMarkers() {
        def originalT1 = teams(original).lookupId('T1')
        teams(value).remove(teams(value).lookupId('T1'))

        MapExt history = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.HISTORY)

        ListExt<MapExt> historyTeams = teams(history)
        assertEquals(1, historyTeams.size())
        MapExt record = historyTeams[0]
        assertEquals('T1', record['teamId'])
        assertEquals('Backend', record['name'])
        assertEquals(3, record.size())
        assertFalse(record.containsKey('_keys'))
        assertFalse(record.containsKey('_delete'))
        assertSame(members(originalT1), record['members'])
    }

    /** skipHistory on the item OBJECT of an array makes the whole list disappear from history. */
    @Test
    void historySkipsListWhenItemModelsAreSkipped() {
        DslObject root = DslTestModels.historySkippedItemsModel()
        DslObject itemMeta = DslTestModels.historySkippedItemMeta(root)
        MapExt v = withEntries(root, itemMeta, 'made by hand')
        MapExt o = withEntries(root, itemMeta, 'made by hand')
        entries(v)[0].put('text', 'changed')

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))

        // contrast: the flag is HISTORY-only, PERMISSION still sees the change (forward -> NEW value)
        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        MapExt listRecord = entries(permission)[0]
        assertEquals([text: 'changed', _keys: [entryId: 'E1'], _action: 'update'], listRecord)
    }

    /** skipHistory on the ARRAY PROPERTY makes the whole property disappear from history (both passes). */
    @Test
    void historySkipsArrayPropertiesWithSkipHistory() {
        DslObject root = DslTestModels.historySkippedArrayPropModel()
        DslObject teamMetaB = DslTestModels.historyArrayPropTeamMeta(root)
        MapExt v = withHistoryTeam(root, teamMetaB)
        MapExt o = withHistoryTeam(root, teamMetaB)
        teams(v).lookupId('T1').put('name', 'Backend2')

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))

        // contrast: PERMISSION records it normally
        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals([name: 'Backend2', _keys: [teamId: 'T1'], _action: 'update'], teams(permission)[0])
    }

    /**
     * skipHistory is also respected on the BACKWARD pass when the flagged array property
     * was REMOVED in the new state - no history record is created for it. The forward-mode twin
     * treats it like any other removed property (flat REMOVE marker).
     */
    @Test
    void historySkipsRemovedSkipHistoryArrayProperties() {
        DslObject root = DslTestModels.historySkippedArrayPropModel()
        DslObject teamMetaB = DslTestModels.historyArrayPropTeamMeta(root)
        MapExt v = new MapExt(root).tap { put('code', 'PRJ1') }             // teams property REMOVED
        MapExt o = withHistoryTeam(root, teamMetaB)                         // teams with T1 present

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))

        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(1, permission.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, permission['teams'])
    }

    /**
     * OBJECT-branch (MapExt) skipHistory check exercised AT THE TOP CALL: the root entity model
     * itself is flagged skipHistory, so HISTORY diff returns null no matter what changed.
     * (historySkipsWholeObjectsWithSkipHistory covers the same line indirectly, through a nested
     * object property reached by the recursion; this test pins the root-level shortcut.)
     */
    @Test
    void historySkipHistoryOnRootEntityReturnsNullRegardlessOfChanges() {
        def meta = DslTestModels.skipHistoryEntityModel()
        def v = DslTestValues.of(meta, [code: 'E1', name: 'Apollo'] as Map<String, Object>)
        def o = DslTestValues.of(meta, [code: 'E1', name: 'Original'] as Map<String, Object>)

        assertNull(MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY))

        // contrast: non-HISTORY modes diff the same change normally
        MapExt patch = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PATCH)
        assertEquals([name: 'Original'], patch)
    }

    // =====================================================================
    // DATABASE mode with persistence contexts
    // =====================================================================

    /** Changed sub-entity: patch collapses (null); the per-entity dbDiff lands in the context. */
    @Test
    void changedSubEntityIsRecordedOnlyInSubContext() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt valueT1 = dbTeam(teamMetaB, 'T1', 'Backend')
        MapExt v = dbTree(root, [valueT1, dbTeam(teamMetaB, 'T2', 'Frontend')])
        MapExt o = dbTree(root, [dbTeam(teamMetaB, 'T1', 'Backend'), dbTeam(teamMetaB, 'T2', 'Frontend')])
        valueT1.put('name', 'Backend2')
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertNull(patch)
        assertEquals(1, sub.size())
        PersistenceContext ctx = sub[0]
        assertSame(valueT1, ctx.entity)
        assertEquals([name: 'Backend2'], ctx.dbDiff)                        // forward values
        assertFalse(ctx.delete)
        assertFalse(ctx.cloned)
    }

    /** Added sub-entity: context records the insert, patch stays null. */
    @Test
    void addedSubEntityIsRecordedAsInsertContext() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt v = dbTree(root, [dbTeam(teamMetaB, 'T1', 'Backend')])
        MapExt o = dbTree(root, [dbTeam(teamMetaB, 'T1', 'Backend')])
        MapExt added = dbTeam(teamMetaB, 'T3', 'QA')
        teams(v).add(added)
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertNull(patch)
        assertEquals(1, sub.size())
        PersistenceContext ctx = sub[0]
        assertSame(added, ctx.entity)
        assertFalse(ctx.cloned)
        assertFalse(ctx.delete)
        assertNull(ctx.dbDiff)
    }

    /** Removed sub-entity: context records the delete, patch stays null. */
    @Test
    void removedSubEntityIsRecordedAsDeleteContext() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt originalT1 = dbTeam(teamMetaB, 'T1', 'Backend')
        MapExt v = dbTree(root, [dbTeam(teamMetaB, 'T2', 'Frontend')])
        MapExt o = dbTree(root, [originalT1, dbTeam(teamMetaB, 'T2', 'Frontend')])
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertNull(patch)
        assertEquals(1, sub.size())
        PersistenceContext ctx = sub[0]
        assertSame(originalT1, ctx.entity)
        assertTrue(ctx.delete)
        assertFalse(ctx.cloned)
        assertNull(ctx.dbDiff)
    }

    /**
     * QUIRK: a removed plain (non-sub-collection) object property under DATABASE+sub becomes a
     * single REMOVE marker at the property key. The computed recursiveRemoveValue template is
     * overwritten by the marker and is dead code; non-sub-collection objects create no contexts.
     */
    @Test
    void removedPlainObjectPropertyProducesRemoveMarkerOnly() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt v = withDetails(root, detailsMeta)
        MapExt o = withDetails(root, detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertEquals(1, patch.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, patch['details'])
        assertTrue(sub.isEmpty())
    }

    /** Added plain object property under DATABASE+sub keeps the same instance and creates no contexts. */
    @Test
    void addedPlainObjectPropertyKeepsInstanceAndSkipsContexts() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'newNote'] as Map<String, Object>)
        MapExt v = withDetails(root, detailsMeta)
        v.put('details', details)
        MapExt o = withDetails(root, detailsMeta)
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertEquals(1, patch.size())
        assertSame(details, patch['details'])
        assertTrue(sub.isEmpty())
    }

    // =====================================================================
    // DATABASE mode: recursive sub-collections
    // =====================================================================

    /**
     * An ADDED 'teams' property (list on the value side, absent in the original) under
     * DATABASE+sub goes through recursiveInsertList (its item meta carries a
     * subCollectionRecursiveName). Every sub-entity becomes a plain insert context and the parent
     * FK is applied - falling back to the OWNER's itemId - while the whole property is dropped
     * from the patch.
     */
    @Test
    void addedSubEntityListPropertyBecomesInsertContextsWithParentFk() {
        DslObject root = DslTestModels.dbRecursiveModel()
        DslObject teamMetaB = DslTestModels.dbRecursiveTeamMeta(root)
        MapExt t1 = DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>)
        MapExt t2 = DslTestValues.of(teamMetaB, [teamId: 'T2', name: 'Frontend'] as Map<String, Object>)
        MapExt v = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('teams', new ListExt<MapExt>(teamMetaB).tap {
                add(t1)
                add(t2)
            })
        }
        MapExt o = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
        }
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertNull(patch)                                                   // property fully extracted into 'sub'
        assertEquals(2, sub.size())

        PersistenceContext t1Context = sub[0]
        assertSame(t1, t1Context.entity)
        assertFalse(t1Context.cloned)
        assertFalse(t1Context.delete)
        assertNull(t1Context.dbDiff)
        assertEquals('PRJ1', t1Context.entity['projectRef'])                // FK applied from the owner's itemId

        PersistenceContext t2Context = sub[1]
        assertSame(t2, t2Context.entity)
        assertEquals('PRJ1', t2Context.entity['projectRef'])
    }

    /**
     * A sub-collection entity that itself CONTAINS a sub-collection flips
     * hasRecursiveSubCollection() to true (build() propagates the innermost sub-collection name).
     * The added team is then extracted recursively: nested checkpoints become their own insert
     * contexts (with the team FK applied), the team itself is recorded as a cloned:true context
     * WITHOUT the 'checkpoints' key, and the patch stays null.
     */
    @Test
    void addedSubEntityWithNestedSubCollectionIsRecursiveInsertContext() {
        DslObject root = DslTestModels.dbRecursiveModel()
        DslObject teamMetaB = DslTestModels.dbRecursiveTeamMeta(root)
        DslObject checkpointMetaB = DslTestModels.dbRecursiveCheckpointMeta(teamMetaB)
        MapExt v = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('teams', new ListExt<MapExt>(teamMetaB).tap {
                add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>))
            })
        }
        MapExt o = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('teams', new ListExt<MapExt>(teamMetaB).tap {
                add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>))
            })
        }
        MapExt cp1 = DslTestValues.of(checkpointMetaB, [checkpointId: 'C1', note: 'n1'] as Map<String, Object>)
        MapExt cp2 = DslTestValues.of(checkpointMetaB, [checkpointId: 'C2', note: 'n2'] as Map<String, Object>)
        MapExt addedTeam = new MapExt(teamMetaB).tap {
            put('teamId', 'T3')
            put('name', 'QA')
            put('checkpoints', new ListExt<MapExt>(checkpointMetaB).tap {
                add(cp1)
                add(cp2)
            })
        }
        teams(v).add(addedTeam)

        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertNull(patch)
        assertEquals(3, sub.size())                                         // encounter order: cp1, cp2, team

        PersistenceContext c1Context = sub[0]
        assertSame(cp1, c1Context.entity)
        assertFalse(c1Context.cloned)
        assertFalse(c1Context.delete)
        assertNull(c1Context.dbDiff)
        assertEquals('T3', c1Context.entity['teamId'])                      // team FK applied by applyParentFk

        PersistenceContext c2Context = sub[1]
        assertSame(cp2, c2Context.entity)
        assertEquals('T3', c2Context.entity['teamId'])

        PersistenceContext teamContext = sub[2]
        assertTrue(teamContext.cloned)                                      // team recorded as CLONED entity
        assertFalse(teamContext.delete)
        assertNull(teamContext.dbDiff)
        assertNotSame(addedTeam, teamContext.entity)                        // the clone without 'checkpoints'
        assertEquals('T3', teamContext.entity['teamId'])
        assertEquals('QA', teamContext.entity['name'])
        assertFalse(teamContext.entity.containsKey('checkpoints'))          // nested collection extracted away
    }

    // =====================================================================
    // Type-replaced properties (degenerate input - data contradicts the model)
    // =====================================================================

    /**
     * Degenerate input, direction A: the original side holds a LIST where the new value holds an OBJECT.
     * Branch A immediately casts the original with "(MapExt) ctx.original" and blows up. Groovy
     * throws GroovyCastException (a ClassCastException subclass), the planned Java rewrite a
     * plain ClassCastException - the assert is compatible with both, so the rewrite must keep
     * throwing there and must NOT silently substitute a value.
     */
    @Test
    void typeReplacedListBackingObjectPropertyThrowsInDiff() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(root)
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt v = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('details', DslTestValues.of(detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>))
        }
        MapExt o = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('details', new ListExt<MapExt>(teamMetaB).tap {
                add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'X'] as Map<String, Object>))
            })
        }

        assertThrows(ClassCastException) { MapDiffUtils.diff(v, o) }
    }

    /** Degenerate input, direction B: the new value is a LIST, the original side an OBJECT. The list
     * branch detects a non-list original and returns the whole NEW list - no cast, no throw. */
    @Test
    void typeReplacedObjectBackingListPropertyReturnsWholeNewList() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        ListExt<MapExt> newList = new ListExt<MapExt>(teamMetaB).tap {
            add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'X'] as Map<String, Object>))
        }
        MapExt v = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('details', newList)
        }
        MapExt o = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('details', DslTestValues.of(DslTestModels.dbDetailsMeta(root), [id: 'D1', note: 'n'] as Map<String, Object>))
        }

        MapExt patch = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)

        assertEquals(1, patch.size())
        assertSame(newList, patch['details'])                               // whole new list, same instance
    }

    // =====================================================================
    // Object arrays without itemId (degenerate array model)
    // =====================================================================

    /**
     * With NO itemId on the item model, lookupId(null) never matches, so fully identical
     * content is still processed as all-added + all-removed: the forward pass emits FULL copies of
     * the new items and the backward pass emits {_delete: true, _keys: [:]} (EMPTY key map!) per
     * original item. HISTORY instead drops the adds (finding F1) and records each original item
     * as its full old content without markers.
     */
    @Test
    void noItemIdArraysProduceFullAddAndDeleteMarkersInPatch() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(root)
        MapExt v = withPlainRows(root, rowMeta, 'a', 'b')
        MapExt o = withPlainRows(root, rowMeta, 'a', 'b')

        MapExt patch = MapDiffUtils.diff(v, o)
        ListExt<MapExt> patchRows = (ListExt<MapExt>) patch['rows']
        assertEquals(4, patchRows.size())                                   // 2 full adds + 2 delete markers
        assertEquals([text: 'a'], patchRows[0])
        assertEquals([text: 'b'], patchRows[1])
        assertEquals([_delete: true, _keys: [:]], patchRows[2])
        assertEquals([_delete: true, _keys: [:]], patchRows[3])

        MapExt history = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.HISTORY)
        ListExt<MapExt> historyRows = (ListExt<MapExt>) history['rows']
        assertEquals(2, historyRows.size())                                 // adds dropped, deletes full old items
        assertEquals([text: 'a'], historyRows[0])
        assertEquals([text: 'b'], historyRows[1])
        assertFalse(historyRows[0].containsKey('_keys'))
        assertFalse(historyRows[1].containsKey('_delete'))
    }

    /** DATABASE without contexts: mixed create+delete triggers the B5 valve -> whole new list.
     * Contrast proves the valve: PERMISSION keeps the itemized noise. */
    @Test
    void noItemIdArraysWithMixedActionsFallBackToWholeListInDatabase() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(root)
        MapExt v = withPlainRows(root, rowMeta, 'a', 'b')
        MapExt o = withPlainRows(root, rowMeta, 'a', 'b')

        MapExt database = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.DATABASE)
        assertSame(v.get('rows'), database['rows'])

        MapExt permission = MapDiffUtils.diff(v, o, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(4, ((ListExt<MapExt>) permission['rows']).size())
    }

    /**
     * CALL-SITE coverage: recursiveDeleteList fires on the backward (DATABASE+sub) pass when a
     * property whose OLD value is a ListExt is removed in the new value. Every original sub-entity
     * becomes a delete context, and entities containing nested sub-collections expand into the
     * children too (T1 with checkpoints -> [T1, cp1, cp2, T2] in encounter order). The patch
     * keeps only the flat REMOVE marker for the property.
     */
    @Test
    void removedTeamsPropertyRecordsDeleteContextsForAllSubEntities() {
        DslObject root = DslTestModels.dbRecursiveModel()
        DslObject teamMetaB = DslTestModels.dbRecursiveTeamMeta(root)
        DslObject checkpointMetaB = DslTestModels.dbRecursiveCheckpointMeta(teamMetaB)
        MapExt cp1 = DslTestValues.of(checkpointMetaB, [checkpointId: 'C1', note: 'n1'] as Map<String, Object>)
        MapExt cp2 = DslTestValues.of(checkpointMetaB, [checkpointId: 'C2', note: 'n2'] as Map<String, Object>)
        MapExt oT1 = new MapExt(teamMetaB).tap {
            put('teamId', 'T1')
            put('name', 'Backend')
            put('checkpoints', new ListExt<MapExt>(checkpointMetaB).tap {
                add(cp1)
                add(cp2)
            })
        }
        MapExt oT2 = DslTestValues.of(teamMetaB, [teamId: 'T2', name: 'Frontend'] as Map<String, Object>)
        MapExt v = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
        }                                                                   // teams property REMOVED entirely
        MapExt o = new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('teams', new ListExt<MapExt>(teamMetaB).tap {
                add(oT1)
                add(oT2)
            })
        }
        List<PersistenceContext> sub = []

        MapExt patch = MapDiffUtils.diff(v, o, sub, MapDiffUtils.DiffMode.DATABASE)

        assertEquals(1, patch.size())
        assertSame(ObjectTraverse.ReturnValue.REMOVE, patch['teams'])

        assertEquals(4, sub.size())                                         // T1, cp1, cp2, T2

        PersistenceContext t1Context = sub[0]
        assertSame(oT1, t1Context.entity)                                   // original-side instances
        assertTrue(t1Context.delete)
        assertFalse(t1Context.cloned)
        assertNull(t1Context.dbDiff)

        PersistenceContext c1Context = sub[1]
        assertSame(cp1, c1Context.entity)
        assertTrue(c1Context.delete)

        PersistenceContext c2Context = sub[2]
        assertSame(cp2, c2Context.entity)
        assertTrue(c2Context.delete)

        PersistenceContext t2Context = sub[3]
        assertSame(oT2, t2Context.entity)
        assertTrue(t2Context.delete)
    }

    // =====================================================================
    // Root and round trip
    // =====================================================================

    /** Missing original: every property counts as added; values keep the reference to the value tree. */
    @Test
    void missingOriginalTreatsEverythingAsAdded() {
        MapExt patch = MapDiffUtils.diff(value, null)
        assertEquals(value, patch)
        assertSame(value.get('teams'), patch['teams'])

        MapExt permission = MapDiffUtils.diff(value, null, MapDiffUtils.DiffMode.PERMISSION)
        assertEquals(value, permission)
    }

    /** Forward merge oracle for PERMISSION: merge(original, patch) reproduces the new value. */
    @Test
    void permissionPatchReconstructsNewValueThroughMerge() {
        value.put('budget', 2000.0)
        MapExt patch = MapDiffUtils.diff(value, original, MapDiffUtils.DiffMode.PERMISSION)

        // Scope: property-level changes only. Array deletes carry only _action (which merge
        // ignores), so the oracle intentionally does not span list add/remove flows.
        MapExt merged = MergeObjectTraverse.merge(original, patch, projectMeta)
        assertEquals(value, merged)
    }

    // =====================================================================
    // helpers
    // =====================================================================

    /** Standard tree: project PRJ1 -> teams T1/T2 -> members U1/U2 -> skills S1/S2. */
    private MapExt standardTree() {
        def u1 = DslTestValues.member(memberMeta, 'U1', 'Alice', true, [DslTestValues.skill(skillMeta, 'S1', 3, 4.5)])
        def u2 = DslTestValues.member(memberMeta, 'U2', 'Bob', false, [DslTestValues.skill(skillMeta, 'S2', 2, 3.0)])

        def t1 = DslTestValues.team(teamMeta, 'T1', 'Backend', [u1])
        def t2 = DslTestValues.team(teamMeta, 'T2', 'Frontend', [u2])

        DslTestValues.project(projectMeta, 'PRJ1', 'Apollo', 1000.0, [t1, t2])
    }

    private static ListExt<MapExt> teams(MapExt m) {
        (ListExt<MapExt>) m.get('teams')
    }

    private static ListExt<MapExt> members(MapExt team) {
        (ListExt<MapExt>) team.get('members')
    }

    private static ListExt<MapExt> nodes(MapExt root) {
        (ListExt<MapExt>) root.get('nodes')
    }

    private static ListExt<MapExt> entries(MapExt root) {
        (ListExt<MapExt>) root.get('entries')
    }

    private static ListExt<MapExt> vRows(MapExt root) {
        (ListExt<MapExt>) root.get('rows')
    }

    private static MapExt withPlainRows(DslObject root, DslObject rowMeta, String text1, String text2) {
        new MapExt(root).tap {
            put('code', 'P1')
            put('rows', new ListExt<MapExt>(rowMeta).tap {
                add(DslTestValues.of(rowMeta, [text: text1] as Map<String, Object>))
                add(DslTestValues.of(rowMeta, [text: text2] as Map<String, Object>))
            })
        }
    }

    private static MapExt withRows(DslObject root, DslObject rowsMeta, String text1, String text2) {
        new MapExt(root).tap {
            put('code', 'P1')
            put('rows', new ListExt<MapExt>(rowsMeta).tap {
                add(DslTestValues.of(rowsMeta, [code: 'C1', role: 'R1', text: text1] as Map<String, Object>))
                add(DslTestValues.of(rowsMeta, [code: 'C1', role: 'R2', text: text2] as Map<String, Object>))
            })
        }
    }

    /** Root built from skipHistoryModel: optional 'frozen' key, optional details object with note 'n'. */
    private static MapExt withDetailsNoTeams(DslObject root, DslObject detailsMeta, boolean withDetails) {
        MapExt details = DslTestValues.of(detailsMeta, [id: 'D1', note: 'n'] as Map<String, Object>)
        new MapExt(root).tap {
            put('code', 'X1')
            put('mutable', 'a')
            put('frozen', 'f')
            if (withDetails)
                put('details', details)
        }
    }

    /** Root built from dbProjectModel. detail map null -> no details; empty map -> present-but-empty object. */
    private static MapExt withDetails(DslObject root, DslObject detailsMeta, Map<String, Object> details = null) {
        new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            if (details != null)
                put('details', DslTestValues.of(detailsMeta, details))
        }
    }

    private static MapExt withEntries(DslObject root, DslObject itemMeta, String text) {
        new MapExt(root).tap {
            put('code', 'L1')
            put('entries', new ListExt<MapExt>(itemMeta).tap {
                add(DslTestValues.of(itemMeta, [entryId: 'E1', text: text] as Map<String, Object>))
            })
        }
    }

    private static MapExt withHistoryTeam(DslObject root, DslObject teamMetaB) {
        new MapExt(root).tap {
            put('code', 'PRJ1')
            put('teams', new ListExt<MapExt>(teamMetaB).tap {
                add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>))
            })
        }
    }

    /**
     * Locates a team record in the patch by its new itemId or - for CHANGED items in reverse
     * modes - by the _keys locator, because changed-item records carry only the changed
     * properties + _keys and do NOT repeat the raw id property (that is the added-item shape).
     */
    private static MapExt patchedTeam(MapExt patch, String teamId) {
        MapExt found = teams(patch).find { it['teamId'] == teamId || it['_keys'] == [teamId: teamId] }
        assertNotNull(found, "no team record with teamId $teamId in patch")
        found
    }

    private static MapExt dbTeam(DslObject teamMeta, String id, String name) {
        DslTestValues.of(teamMeta, [teamId: id, name: name] as Map<String, Object>)
    }

    private static MapExt dbTree(DslObject root, List<MapExt> teamItems) {
        new MapExt(root).tap {
            put('code', 'PRJ1')
            put('name', 'Apollo')
            put('teams', new ListExt<MapExt>(DslTestModels.dbTeamMeta(root)).tap {
                teamItems.each { add(it) }
            })
        }
    }
}
