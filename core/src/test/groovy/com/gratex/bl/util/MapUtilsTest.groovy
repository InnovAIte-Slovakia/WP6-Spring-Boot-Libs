// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.interfaces.persistence.PersistenceContext
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

/**
 * Unit tests for the non-diff helpers of {@link MapUtils}.
 *
 * QUIRK-marked tests pin non-obvious but established behaviors, verified at runtime - they are
 * not bug claims and must be reproduced identically by the Java rewrite.
 */
@CompileStatic
class MapUtilsTest {

    // =====================================================================
    // isValueType
    // =====================================================================

    @Test
    void isValueTypeAcceptsScalarsAndEmptyCollections() {
        assertTrue(MapUtils.isValueType('text'))
        assertTrue(MapUtils.isValueType(42))
        assertTrue(MapUtils.isValueType(null))
        assertTrue(MapUtils.isValueType([] as List))                    // empty collection counts as a value
    }

    @Test
    void isValueTypeRejectsMapsAndCollectionsOfObjects() {
        assertFalse(MapUtils.isValueType([a: 1]))                       // any Map
        assertFalse(MapUtils.isValueType([[a: 1]] as List))             // collection whose first element is a Map
        assertFalse(MapUtils.isValueType([[a: 1], 'x']))                // first Map decides, rest is irrelevant
    }

    /** QUIRK: for collections only the FIRST element decides - mixed collection still counts as a value type. */
    @Test
    void isValueTypeChecksOnlyTheFirstElementOfACollection() {
        assertTrue(MapUtils.isValueType(['x', [a: 1]] as List))
    }

    // =====================================================================
    // isNullOrEmpty
    // =====================================================================

    @Test
    void isNullOrEmptyAcceptsNullAndEmptyContainers() {
        assertTrue(MapUtils.isNullOrEmpty(null))
        assertTrue(MapUtils.isNullOrEmpty([:]))
        assertTrue(MapUtils.isNullOrEmpty([] as List))
        assertTrue(MapUtils.isNullOrEmpty(new MapExt(DslTestModels.plainRowsModel())))  // empty MapExt
    }

    @Test
    void isNullOrEmptyRejectsNonEmptyContainersAndScalars() {
        assertFalse(MapUtils.isNullOrEmpty([a: 1]))
        assertFalse(MapUtils.isNullOrEmpty(['a']))
        assertFalse(MapUtils.isNullOrEmpty(''))                         // even the empty STRING is not "empty" here
        assertFalse(MapUtils.isNullOrEmpty(ObjectTraverse.ReturnValue.REMOVE))  // marker is opaque to this check
    }

    // =====================================================================
    // traversable
    // =====================================================================

    /** Traversable is a thin adapter: forEach must stream the iterable's elements in order. */
    @Test
    void traversableStreamsTheIterableElementsInOrder() {
        MapExt e1 = DslTestValues.of(DslTestModels.plainRowsModel(), [code: 'E1'] as Map<String, Object>)
        MapExt e2 = DslTestValues.of(DslTestModels.plainRowsModel(), [code: 'E2'] as Map<String, Object>)
        List<MapExt> captured = []

        MapUtils.traversable([e1, e2]).forEach { captured.add(it) }

        assertEquals(2, captured.size())
        assertSame(e1, captured[0])                                     // same instances, iteration order
        assertSame(e2, captured[1])
    }

    @Test
    void traversableOnEmptyIterableNeverCallsTheBlock() {
        MapUtils.traversable([] as List<MapExt>).forEach { fail('block must not be called') }
    }

    // =====================================================================
    // put / add / getId (dot-path API over MapExt.preparePath / getAt)
    // =====================================================================

    @Test
    void putSetsValueAtPath() {
        MapExt entity = DslTestValues.of(DslTestModels.dbProjectModel(), [code: 'PRJ1', name: 'Apollo'] as Map<String, Object>)

        MapUtils.put(entity, 'name', 'Changed')
        assertEquals('Changed', entity['name'])
    }

    @Test
    void putNavigatesExistingNestedObject() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt entity = DslTestValues.of(root, [
                code   : 'PRJ1',
                details: DslTestValues.of(DslTestModels.dbDetailsMeta(root), [id: 'D1', note: 'first'] as Map<String, Object>),
        ] as Map<String, Object>)

        MapUtils.put(entity, 'details.note', 'changed')

        assertEquals('changed', ((MapExt) entity.details)['note'])
    }

    /** Missing intermediate objects are created on the way down (with their model attached). */
    @Test
    void putCreatesMissingIntermediateObjects() {
        MapExt entity = new MapExt(DslTestModels.dbProjectModel()); entity.put('code', 'PRJ1')

        MapUtils.put(entity, 'details.note', 'fresh')

        MapExt details = (MapExt) entity.get('details')
        assertNotNull(details)                                          // intermediate object was created
        assertEquals('fresh', details['note'])
    }

    @Test
    void addAppendsToExistingNonEmptyList() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt entity = teamsTree(root, teamMetaB)
        MapExt addedTeam = DslTestValues.of(teamMetaB, [teamId: 'T3', name: 'QA'] as Map<String, Object>)

        MapUtils.add(entity, 'teams', addedTeam)

        ListExt<MapExt> teams = (ListExt<MapExt>) entity.get('teams')
        assertEquals(3, teams.size())
        assertSame(addedTeam, teams[2])                                 // same instance appended at the end
    }

    @Test
    void addCreatesFreshListForMissingProperty() {
        MapExt entity = new MapExt(DslTestModels.plainRowsModel()); entity.put('code', 'P1')

        MapUtils.add(entity, 'rows', [text: 'a'] as Map<String, Object>)

        Object rows = entity.get('rows')
        assertEquals([[text: 'a']], rows)
        assertFalse(rows instanceof ListExt)                            // a plain list, no ListExt metadata
    }

    /** QUIRK: 'add' tests truthiness (if (list)), so an EXISTING EMPTY list is REPLACED by a new
     * plain [value] list - the ListExt (and its model metadata) are silently dropped. */
    @Test
    void addReplacesExistingEmptyListLosingListExtMetadata() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt entity = new MapExt(root); entity.put('code', 'PRJ1')
        entity.put('teams', new ListExt<MapExt>(DslTestModels.dbTeamMeta(root)))     // present but EMPTY

        MapUtils.add(entity, 'teams', [teamId: 'T3'] as Map<String, Object>)

        Object teams = entity.get('teams')
        assertFalse(teams instanceof ListExt)                           // metadata lost
        assertEquals([[teamId: 'T3']], teams)
    }

    @Test
    void getIdFindsItemsByItemId() {
        DslObject root = DslTestModels.dbProjectModel()
        def entity = teamsTree(root, DslTestModels.dbTeamMeta(root))

        MapExt found = MapUtils.getId(entity, 'teams', 'T1')
        assertNotNull(found)
        assertEquals('Backend', found['name'])

        assertNull(MapUtils.getId(entity, 'teams', 'NOPE'))
    }

    /** QUIRK: getId has no null-safe fallback - a missing list property ends in a NullPointerException. */
    @Test
    void getIdOnMissingListPropertyThrowsNullPointer() {
        MapExt entity = new MapExt(DslTestModels.dbProjectModel()); entity.put('code', 'PRJ1'); entity.put('name', 'x')

        assertThrows(NullPointerException) { MapUtils.getId(entity, 'teams', 'T1') }
    }

    // =====================================================================
    // deepMerge
    // =====================================================================

    @Test
    void deepMergeOverridesScalarsAndAddsNewSourceKeys() {
        Map target = [a: 1, existing: 'x']
        Map source = [a: 2, added: 'y']

        MapUtils.deepMerge(target, source)

        assertEquals([a: 2, existing: 'x', added: 'y'], target)
    }

    @Test
    void deepMergeRecursesIntoMapsOnBothSides() {
        Map target = [o: [a: 1, keep: 'k']]
        Map source = [o: [b: 2]]
        Object innerTarget = target['o']

        MapUtils.deepMerge(target, source)

        assertSame(innerTarget, target['o'])                                // target's inner map instance reused
        assertEquals([a: 1, keep: 'k', b: 2], innerTarget)                  // merged, not replaced
    }

    /** QUIRK for this merge flavor: lists are CONCATENATED (source appended), never replaced. */
    @Test
    void deepMergeConcatenatesListsInsteadOfReplacing() {
        Map target = [tags: ['a']]
        Map source = [tags: ['b', 'c']]
        Object targetList = target['tags']

        MapUtils.deepMerge(target, source)

        assertSame(targetList, target['tags'])                              // target's list mutated in place
        assertEquals(['a', 'b', 'c'], targetList)
        assertEquals(['b', 'c'], source['tags'])                            // source untouched (cloned on append)
    }

    /** Type mismatches REPLACE the target value with a clone of the source value. */
    @Test
    void deepMergeTypeMismatchReplacesWithSourceClone() {
        Map target = [o: [a: 1], l: ['x'], s: 'keep', m: 'x', n: [b: 2]]
        Map source = [o: 5, l: 6, s: 'new', m: [a: 1], n: ['y']]            // scalar/map over each shape

        MapUtils.deepMerge(target, source)

        assertEquals([o: 5, l: 6, s: 'new', m: [a: 1], n: ['y']], target)
        assertNotSame(source['m'], target['m'])                             // cloned, not aliased
    }

    @Test
    void deepMergeEmptySourceIsNoOp() {
        Map target = [a: 1, o: [b: 2]]

        MapUtils.deepMerge(target, [:])

        assertEquals([a: 1, o: [b: 2]], target)
    }

    // =====================================================================
    // isEmptyPatchExcept / isEmptyPatch
    // =====================================================================

    @Test
    void isEmptyPatchExceptCountsOnlyUnlistedKeys() {
        assertTrue(MapUtils.isEmptyPatchExcept(null))           // null patch -> empty
        assertTrue(MapUtils.isEmptyPatchExcept([:]))
        assertTrue(MapUtils.isEmptyPatchExcept([_revision: 'r', workflow: 'w', _history: 'h'],
                '_revision', 'workflow', '_history'))
        assertFalse(MapUtils.isEmptyPatchExcept([_revision: 'r', budget: 2000.0], '_revision'))
    }

    /** isEmptyPatch ignores the system keys (_revision, workflow, _history) at the ROOT and any
     * content under workflow['history']; any other key (root or nested workflow content) counts. */
    @Test
    void isEmptyPatchIgnoresSystemPropertiesAndWorkflowHistory() {
        assertTrue(MapUtils.isEmptyPatch(null))
        assertTrue(MapUtils.isEmptyPatch([:]))
        assertTrue(MapUtils.isEmptyPatch([_revision: 'r', _history: ['h'] as List]))
        assertTrue(MapUtils.isEmptyPatch([workflow: [history: ['h'] as List]]))
        assertFalse(MapUtils.isEmptyPatch([budget: 2000.0]))
        assertFalse(MapUtils.isEmptyPatch([workflow: [state: 'inProgress']]))
        // workflow.state counts
        assertFalse(MapUtils.isEmptyPatch([workflow: [history: ['h'] as List], customer: 'C']))
        // other root keys count
    }

    // =====================================================================
    // mergeCache: refresh the CACHED entity from a fresh read
    // =====================================================================

    /** Contract: mergeCache mutates the cached entity IN PLACE and returns the same instance. */
    @Test
    void mergeCacheReturnsTheSameCachedInstance() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt cached = teamsTree(root, DslTestModels.dbTeamMeta(root))
        Map read = [code: 'PRJ1', name: 'Apollo', teams: [[teamId: 'T1', name: 'Backend'], [teamId: 'T2', name: 'Frontend']]]

        MapExt result = MapUtils.mergeCache(cached, read, root, [])

        assertSame(cached, result)
        assertEquals(3, cached.size())                                  // nothing new to add
    }

    /** Only MISSING properties are filled: scalar -> copied; object/list -> copied as a RAW
     * structure (no MapExt/ListExt wrapping for newly added subtrees). */
    @Test
    void mergeCacheFillsMissingPropertiesFromRead() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt cached = new MapExt(root); cached.put('code', 'PRJ1')
        Map read = [name: 'Apollo', details: [id: 'D1', note: 'n']]

        MapUtils.mergeCache(cached, read, root, [])

        assertEquals('Apollo', cached.get('name'))
        Map rawDetails = (Map) cached.get('details')
        assertEquals([id: 'D1', note: 'n'], rawDetails)
        assertFalse(rawDetails instanceof MapExt)                       // raw copy, not converted
    }

    /** QUIRK: differing scalars are NOT taken from the read - only missing (null) target
     * values get filled. Cache invalidations of changed values happen elsewhere. */
    @Test
    void mergeCacheDoesNotOverwriteDifferingScalars() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt cached = new MapExt(root); cached.put('code', 'PRJ1'); cached.put('name', 'Cached')
        Map read = [name: 'Fresh']

        MapUtils.mergeCache(cached, read, root, [])

        assertEquals('Cached', cached.get('name'))
    }

    /** Existing nested objects are merged recursively and in place; paths covered by the
     * projection are left untouched even when missing in the cache. */
    @Test
    void mergeCacheMergesNestedObjectsInPlaceAndRespectsProjection() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt cached = new MapExt(root); cached.put('code', 'PRJ1')
        cached.put('details', DslTestValues.of(DslTestModels.dbDetailsMeta(root), [id: 'D1', note: 'keep'] as Map<String, Object>))
        Map read = [details: [extra: 'fresh']]                          // 'extra' is missing in the cache

        MapUtils.mergeCache(cached, read, root, [])

        MapExt details = (MapExt) cached.get('details')
        assertEquals('fresh', details['extra'])                         // missing property filled
        assertEquals('keep', details['note'])                           // differing/kept scalars are NOT overwritten
        assertEquals('D1', details['id'])                               // target values kept

        // projection-covered path stays untouched
        MapExt cached2 = new MapExt(root); cached2.put('code', 'PRJ1')
        Map read2 = [details: [id: 'D1', note: 'fresh']]

        MapUtils.mergeCache(cached2, read2, root, ['details'])

        assertFalse(cached2.containsKey('details'))                     // covered -> not filled at all
    }

    /** List merge works per ITEM ID: matched items are merged in place (only MISSING modelled
     * sub properties filled), unmatched read items are NOT added, deleted items are NOT removed. */
    @Test
    void mergeCacheMergesListItemsByIdOnlyFillingMissingSubProperties() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt cached = teamsTree(root, teamMetaB)                      // T1 Backend, T2 Frontend, no 'status'
        Map read = [
                teams: [[teamId: 'T1', status: 'new'],
                        [teamId: 'T99', name: 'unknown']],      // T99 exists only in the read
        ]

        MapUtils.mergeCache(cached, read, root, [])

        ListExt<MapExt> teams = (ListExt<MapExt>) cached.get('teams')
        assertEquals(2, teams.size())                                   // no T99 added
        assertNull(teams.lookupId('T99'))

        MapExt t1 = teams.lookupId('T1')
        assertEquals('new', t1['status'])                               // modelled missing sub-property filled
        assertEquals('Backend', t1['name'])                             // existing scalar untouched
    }

    /** QUIRK (asymmetry): the unknown-property VALIDATION itself is normal model behavior -
     * what is non-obvious is WHERE it applies. List items of the read side are converted through
     * MapExt.create(model, map) and a property unknown to the model rejects the WHOLE merge
     * (MODEL_UNWANTED_PROPERTY_ERROR / FrameworkException). The identical unknown property at the
     * top level of the read is silently copied into the cache as an unmodelled value - no
     * conversion, no validation happens on the fill path. */
    @Test
    void mergeCacheListItemsAreValidatedButTopLevelFillsAreRawCopies() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt cached = teamsTree(root, teamMetaB)

        // top level: unknown key is silently filled into the cache
        MapUtils.mergeCache(cached, [newField: 'top'], root, [])
        assertEquals('top', cached['newField'])

        // inside a list item: the same unknown key aborts with FRAMEWORK exception
        Map read = [teams: [[teamId: 'T1', newField: 'fresh']]]
        assertThrows(FrameworkException) { MapUtils.mergeCache(cached, read, root, []) }
    }

    // =====================================================================
    // removeModelRecursive / resetModelRecursive
    // =====================================================================

    @Test
    void removeModelRecursiveStripsModelsAtEveryLevel() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt entity = teamsTree(root, teamMetaB)
        entity.put('details', DslTestValues.of(DslTestModels.dbDetailsMeta(root), [id: 'D1', note: 'n'] as Map<String, Object>))

        MapUtils.removeModelRecursive(entity)

        assertNull(entity.getModel())                                           // root
        assertNull(((MapExt) entity.get('details')).getModel())                 // nested object
        ListExt<MapExt> teams = (ListExt<MapExt>) entity.get('teams')
        assertNull(teams.getModel())                                            // list
        assertNull(teams[0].getModel())                                         // list item
    }

    @Test
    void resetModelRecursiveReattachesModelsFromTheRootMeta() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMetaB = DslTestModels.dbDetailsMeta(root)
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt entity = teamsTree(root, teamMetaB)
        entity.put('details', DslTestValues.of(detailsMetaB, [id: 'D1', note: 'n'] as Map<String, Object>))
        MapUtils.removeModelRecursive(entity)

        MapUtils.resetModelRecursive(entity, root)

        assertSame(root, entity.getModel())                                     // root model attached
        assertSame(detailsMetaB, ((MapExt) entity.get('details')).getModel())   // nested object re-modelled
        ListExt<MapExt> teams = (ListExt<MapExt>) entity.get('teams')
        assertSame(teamMetaB, teams.getModel())                                 // list re-modelled with the ITEM model
        assertSame(teamMetaB, teams[0].getModel())
    }

    /** QUIRK: resetModelRecursive works in remove-mode, so it PRUNES keys unknown to the model
     * at every level - but the reserved '_delete' key is never pruned even though unmodelled, and
     * null-valued modelled properties are not removed either. */
    @Test
    void resetModelRecursivePrunesUnmodelledKeysButKeepsDelete() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt entity = teamsTree(root, teamMetaB)
        entity.put('rootExtra', 'x')
        entity.put('_delete', true)
        entity.put('details', null)
        MapExt t1 = ((ListExt<MapExt>) entity.get('teams'))[0]
        t1.put('teamExtra', 'y')

        MapUtils.resetModelRecursive(entity, root)

        assertFalse(entity.containsKey('rootExtra'))                    // unmodelled key pruned at the root
        assertTrue(entity.containsKey('_delete'))                       // reserved key survives
        assertTrue(entity.containsKey('details'))                       // null-valued modelled prop NOT removed
        assertNull(entity.get('details'))
        MapExt t1After = ((ListExt<MapExt>) entity.get('teams'))[0]
        assertFalse(t1After.containsKey('teamExtra'))                   // unmodelled key pruned inside list items
        assertEquals('Backend', t1After['name'])                        // modelled content kept
    }

    // =====================================================================
    // applyParentFk (direct unit tests)
    // =====================================================================

    /** FK resolution chain: parent[parentFkName] -> parent[propId] -> parent.getItemId().
     * A missing parentFk does NOT overwrite the item and a null parent is a no-op. */
    @Test
    void applyParentFkResolvesChainNamedKeyThenPropertyThenEntityId() {
        DslObject root = DslTestModels.namedFkModel()
        DslObject itemMetaB = DslTestModels.namedFkItemMeta(root)
        MapExt parent = DslTestValues.of(root, [customName: 'CN', id: 'P1'] as Map<String, Object>)
        MapExt item = DslTestValues.of(itemMetaB, [note: 'n'] as Map<String, Object>)

        MapUtils.applyParentFk(item, parent)
        assertEquals('CN', item['fk'])                                  // 1st: parentIdName hit

        MapExt parentNoName = DslTestValues.of(root, [id: 'P2'] as Map<String, Object>)
        MapExt item2 = DslTestValues.of(itemMetaB, [note: 'n2'] as Map<String, Object>)
        MapUtils.applyParentFk(item2, parentNoName)
        assertEquals('P2', item2['fk'])                                 // 3rd: entityId fallback

        MapUtils.applyParentFk(item2, null)                             // null parent: no-op
        assertEquals('P2', item2['fk'])
    }

    @Test
    void applyParentFkWritesNothingWhenEveryFallbackFails() {
        DslObject root = DslTestModels.namedFkModel()
        DslObject itemMetaB = DslTestModels.namedFkItemMeta(root)
        MapExt parent = DslTestValues.of(root, [:] as Map<String, Object>)  // no customName, no entityId
        MapExt item = DslTestValues.of(itemMetaB, [note: 'n'] as Map<String, Object>)

        MapUtils.applyParentFk(item, parent)

        assertFalse(item.containsKey('fk'))                             // all fallbacks failed -> no write
    }

    @Test
    void applyParentFkRejectsModelsWithoutParentIdProperties() {
        DslObject root = DslTestModels.dbProjectModel()
        MapExt details = DslTestValues.of(DslTestModels.dbDetailsMeta(root), [id: 'D1', note: 'n'] as Map<String, Object>)
        MapExt parent = new MapExt(root)

        def ex = assertThrows(IllegalArgumentException) { MapUtils.applyParentFk(details, parent) }
        assertEquals('Parent id property not defined', ex.getMessage())
    }

    // =====================================================================
    // recursiveInsertMap / recursiveInsertList (direct unit tests)
    // =====================================================================

    @Test
    void recursiveInsertMapReturnsNullForModellessMaps() {
        MapExt mapless = new MapExt(DslTestModels.plainRowsModel())
        mapless.resetModel()
        List<PersistenceContext> sub = []

        assertNull(MapUtils.recursiveInsertMap(mapless, null, null, sub))
        assertTrue(sub.isEmpty())                                       // warn logged, no state change
    }

    /** Plain nested Object children are TRAVERSED (their own children insert-checked) but an
     * unmodified sub-entity stays the SAME instance: context cloned=false, entity identity. */
    @Test
    void recursiveInsertMapTraversesPlainObjectChildrenWithoutCloning() {
        DslObject root = DslTestModels.dbNestedSubModel()
        DslObject teamMetaB = DslTestModels.dbNestedTeamMeta(root)
        DslObject settingsMetaB = DslTestModels.dbNestedSettingsMeta(teamMetaB)
        MapExt team = new MapExt(teamMetaB).tap {
            put('teamId', 'T1')
            put('name', 'X')
            put('settings', DslTestValues.of(settingsMetaB, [detail: 'x'] as Map<String, Object>))
        }
        List<PersistenceContext> sub = []

        assertNull(MapUtils.recursiveInsertMap(team, null, null, sub))

        assertEquals(1, sub.size())                                     // the team itself, nothing nested
        PersistenceContext teamContext = sub[0]
        assertSame(team, teamContext.entity)                            // unmodified -> same instance
        assertFalse(teamContext.cloned)
        assertFalse(teamContext.delete)
    }

    /** Sub-collection inside a plain OBJECT child: seats become their own insert contexts, the
     * child is cloned without the 'seats' key (modified branch), the team is recorded cloned=true. */
    @Test
    void recursiveInsertMapExtractsNestedSubCollectionsFromObjectChildren() {
        DslObject root = DslTestModels.dbNestedSubModel()
        DslObject teamMetaB = DslTestModels.dbNestedTeamMeta(root)
        DslObject settingsMetaB = DslTestModels.dbNestedSettingsMeta(teamMetaB)
        DslObject seatMetaB = DslTestModels.dbNestedSeatMeta(settingsMetaB)
        MapExt seatA = DslTestValues.of(seatMetaB, [seatId: 'S1', label: 'r1'] as Map<String, Object>)
        MapExt seatB = DslTestValues.of(seatMetaB, [seatId: 'S2', label: 'r2'] as Map<String, Object>)
        MapExt team = new MapExt(teamMetaB).tap {
            put('teamId', 'T1')
            put('name', 'X')
            put('settings', new MapExt(settingsMetaB).tap {
                put('detail', 'x')
                put('seats', new ListExt<MapExt>(seatMetaB).tap {
                    add(seatA)
                    add(seatB)
                })
            })
        }
        List<PersistenceContext> sub = []

        assertNull(MapUtils.recursiveInsertMap(team, null, null, sub))

        assertEquals(3, sub.size())                                     // encounter order: seatA, seatB, team

        PersistenceContext seatContextA = sub[0]
        assertSame(seatA, seatContextA.entity)
        assertFalse(seatContextA.cloned)
        assertFalse(seatContextA.delete)
        assertEquals('T1', seatContextA.entity['row'])                  // FK filled from the team's itemId

        PersistenceContext seatContextB = sub[1]
        assertSame(seatB, seatContextB.entity)
        assertEquals('T1', seatContextB.entity['row'])

        PersistenceContext teamContext = sub[2]
        assertTrue(teamContext.cloned)
        assertFalse(teamContext.delete)
        assertNull(teamContext.dbDiff)
        MapExt clonedTeam = (MapExt) teamContext.entity
        assertNotSame(team, clonedTeam)
        MapExt clonedSettings = (MapExt) clonedTeam.get('settings')
        assertFalse(clonedSettings.containsKey('seats'))                // sub-collection extracted away
        assertEquals('x', clonedSettings['detail'])                     // plain content kept
    }

    @Test
    void recursiveInsertListSkipsListsWhoseItemsHaveNoRecursiveName() {
        DslObject root = DslTestModels.numSingleModel()
        DslObject numMetaB = DslTestModels.numRowsItemMeta(root)
        ListExt<MapExt> list = new ListExt<MapExt>(numMetaB).tap {
            add(DslTestValues.of(numMetaB, [numId: 7, label: 'L7'] as Map<String, Object>))
        }
        List<PersistenceContext> sub = []

        assertSame(list, MapUtils.recursiveInsertList(list, null, null, sub))
        assertTrue(sub.isEmpty())
    }

    /** A list whose ITEM meta inherits a recursive name (the settings-like objects): items that
     * extract sub-collections come back as clones in a NEW list; plain items are kept as-is. */
    @Test
    void recursiveInsertListClonesExtractedItemsAndKeepsPlainOnes() {
        DslObject root = DslTestModels.dbNestedSubModel()
        DslObject teamMetaB = DslTestModels.dbNestedTeamMeta(root)
        DslObject settingsMetaB = DslTestModels.dbNestedSettingsMeta(teamMetaB)
        DslObject seatMetaB = DslTestModels.dbNestedSeatMeta(settingsMetaB)
        MapExt settingsWithSeats = new MapExt(settingsMetaB).tap {
            put('detail', 'x')
            put('seats', new ListExt<MapExt>(seatMetaB).tap {
                add(DslTestValues.of(seatMetaB, [seatId: 'S1', label: 'r1'] as Map<String, Object>))
            })
        }
        MapExt plainSettings = DslTestValues.of(settingsMetaB, [detail: 'y'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(settingsMetaB).tap {
            add(settingsWithSeats)
            add(plainSettings)
        }
        List<PersistenceContext> sub = []

        ListExt<MapExt> result = MapUtils.recursiveInsertList(list, null, null, sub)

        assertNotSame(list, result)                                     // mixed content -> cloned list
        assertEquals(2, result.size())
        assertNotSame(settingsWithSeats, result[0])                     // extracting item -> clone
        assertFalse(((MapExt) result[0]).containsKey('seats'))
        assertEquals('x', ((MapExt) result[0])['detail'])
        assertSame(plainSettings, result[1])                            // plain item kept (same instance)
        assertEquals(1, sub.size())                                     // one seat context
        assertFalse(((PersistenceContext) sub[0]).delete)
    }

    // =====================================================================
    // recursiveDeleteMap (direct unit tests)
    // =====================================================================

    @Test
    void recursiveDeleteMapRecordsDeleteContextForSubEntity() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt team = DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>)
        List<PersistenceContext> sub = []

        MapUtils.recursiveDeleteMap(team, sub)

        assertEquals(1, sub.size())                                     // sub-entity with scalar children only
        PersistenceContext teamContext = sub[0]
        assertSame(team, teamContext.entity)
        assertTrue(teamContext.delete)
        assertFalse(teamContext.cloned)
    }

    /** A sub-entity with a nested OBJECT child keeps descending (no early return when
     * hasRecursiveSubCollection) and nested sub-collections become their own delete contexts. */
    @Test
    void recursiveDeleteMapTraversesObjectChildrenAndNestedSubCollections() {
        DslObject root = DslTestModels.dbNestedSubModel()
        DslObject teamMetaB = DslTestModels.dbNestedTeamMeta(root)
        DslObject settingsMetaB = DslTestModels.dbNestedSettingsMeta(teamMetaB)
        DslObject seatMetaB = DslTestModels.dbNestedSeatMeta(settingsMetaB)
        MapExt team = new MapExt(teamMetaB).tap {
            put('teamId', 'T1')
            put('name', 'X')
            put('settings', new MapExt(settingsMetaB).tap {
                put('detail', 'x')
                put('seats', new ListExt<MapExt>(seatMetaB).tap {
                    add(DslTestValues.of(seatMetaB, [seatId: 'S1', label: 'r1'] as Map<String, Object>))
                    add(DslTestValues.of(seatMetaB, [seatId: 'S2', label: 'r2'] as Map<String, Object>))
                })
            })
        }
        List<PersistenceContext> sub = []

        MapUtils.recursiveDeleteMap(team, sub)

        assertEquals(3, sub.size())                                     // team, seat1, seat2 in encounter order
        PersistenceContext teamContext = sub[0]
        assertSame(team, teamContext.entity)
        assertTrue(teamContext.delete)
        assertTrue(((PersistenceContext) sub[1]).delete)                // both seats deleted too
        assertSame(((ListExt<MapExt>) ((MapExt) team.get('settings')).get('seats'))[1],
                ((PersistenceContext) sub[2]).entity)
    }

    /** QUIRK/hazard: unlike recursiveInsertMap (warn + null), recursiveDeleteMap has NO guard
     * for a modelless map - a model->null dereference throws NullPointerException. */
    @Test
    void recursiveDeleteMapThrowsNpeForModellessMaps() {
        MapExt mapless = new MapExt(DslTestModels.plainRowsModel())
        mapless.resetModel()
        List<PersistenceContext> sub = []

        assertThrows(NullPointerException) { MapUtils.recursiveDeleteMap(mapless, sub) }
    }

    /**
     * QUIRK + partial dead code: recursiveRemoveValue builds the removal template, but its only
     * production call site is overwritten by the flat REMOVE marker (see
     * removedPlainObjectPropertyProducesRemoveMarkerOnly).
     * Rules: scalars -> REMOVE (even a PLAIN list - only ListExt is excluded!), ListExt children
     * are omitted, inner object children recurse ONLY when the current object is NOT itself a
     * sub-collection - a sub-collection root omits its object children entirely.
     */
    @Test
    void recursiveRemoveValueTemplateRules() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject detailsMetaB = DslTestModels.dbDetailsMeta(root)
        MapExt val = DslTestValues.of(detailsMetaB, [id: 'D1', note: 'n'] as Map<String, Object>)
        val.put('innerObj', DslTestValues.of(detailsMetaB, [id: 'I1', note: 'i'] as Map<String, Object>))
        val.put('innerList', new ListExt<MapExt>(DslTestModels.dbTeamMeta(root)))
        val.put('plainList', [5, 6] as List)

        MapExt template = (MapExt) MapUtils.recursiveRemoveValue(val)

        assertSame(ObjectTraverse.ReturnValue.REMOVE, template['id'])
        assertSame(ObjectTraverse.ReturnValue.REMOVE, template['note'])
        assertSame(ObjectTraverse.ReturnValue.REMOVE, template['plainList'])    // plain List = scalar here
        MapExt innerTemplate = (MapExt) template['innerObj']
        assertSame(ObjectTraverse.ReturnValue.REMOVE, innerTemplate['id'])
        assertSame(ObjectTraverse.ReturnValue.REMOVE, innerTemplate['note'])
        assertFalse(template.containsKey('innerList'))                          // ListExt child omitted

        // sub-collection root: object children are omitted entirely
        DslObject nestedRoot = DslTestModels.dbNestedSubModel()
        DslObject nestedTeamMetaB = DslTestModels.dbNestedTeamMeta(nestedRoot)
        DslObject nestedSettingsMetaB = DslTestModels.dbNestedSettingsMeta(nestedTeamMetaB)
        MapExt teamVal = new MapExt(nestedTeamMetaB).tap {
            put('teamId', 'T1')
            put('name', 'X')
            put('settings', DslTestValues.of(nestedSettingsMetaB, [detail: 'x'] as Map<String, Object>))
        }

        MapExt teamTemplate = (MapExt) MapUtils.recursiveRemoveValue(teamVal)

        assertSame(ObjectTraverse.ReturnValue.REMOVE, teamTemplate['teamId'])
        assertSame(ObjectTraverse.ReturnValue.REMOVE, teamTemplate['name'])
        assertFalse(teamTemplate.containsKey('settings'))                       // object child omitted under sub root
    }

    /** Teams T1 Backend / T2 Frontend on dbProjectModel. */
    private static MapExt teamsTree(DslObject root, DslObject teamMetaB) {
        DslTestValues.of(root, [
                code : 'PRJ1',
                name : 'Apollo',
                teams: new ListExt<MapExt>(teamMetaB).tap {
                    add(DslTestValues.of(teamMetaB, [teamId: 'T1', name: 'Backend'] as Map<String, Object>))
                    add(DslTestValues.of(teamMetaB, [teamId: 'T2', name: 'Frontend'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
    }
}
