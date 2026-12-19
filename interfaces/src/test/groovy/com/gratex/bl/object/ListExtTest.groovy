// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.object

import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.meta.MapObject
import com.gratex.bl.util.DslTestModels
import com.gratex.bl.util.DslTestValues
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Predicate

import static org.junit.jupiter.api.Assertions.*

/**
 * Characterization (pinning) tests for {@link ListExt}, written as the safety net for the
 * planned rewrite of the class into Java.
 *
 * Every test pins the OBSERVED contract of the current implementation. QUIRK-marked tests
 * document non-obvious but established behaviors that must survive the rewrite unchanged; they
 * are not bug claims and may only change together with a deliberate production behavior change.
 *
 * The suite is organized method by method, in the order the members appear in the class.
 * Shared fixtures come from the test-support module ({@link DslTestModels}, {@link DslTestValues}).
 * ListExt-only fixtures stay local at the bottom of this class.
 */
@CompileStatic
class ListExtTest {

    // =====================================================================
    // construction and model wiring
    // =====================================================================

    @Test
    void dslObjectConstructorStoresTheItemModel() {
        DslObject itemMeta = teamMeta()

        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        assertSame(itemMeta, list.getModel())
        assertTrue(list.isEmpty())
        assertNull(list.getRootClass())
    }

    @Test
    void dslOneOfConstructorStoresTheOneOfModel() {
        DslOneOf items = DslTestModels.oneOfNodesModel().nodesItems

        ListExt<MapExt> list = new ListExt<MapExt>(items)

        assertSame(items, list.getModel())
        assertTrue(list.isEmpty())
    }

    @Test
    void dslArrayConstructorUsesTheArrayItemModel() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        ListExt<MapExt> list = new ListExt<MapExt>(teamsArray)

        assertSame(teamsArray.getItems(), list.getModel())
        assertSame(DslTestModels.teamMeta(project), list.getModel())
    }

    @Test
    void dslArrayConstructorWithNullModelThrows() {
        assertThrows(NullPointerException) {
            new ListExt<MapExt>((DslArray) null)
        }
    }

    @Test
    void dslArrayConstructorWithRootClassStoresBoth() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        ListExt<MapExt> list = new ListExt<MapExt>(teamsArray, MapObject)

        assertSame(teamsArray.getItems(), list.getModel())
        assertSame(MapObject, list.getRootClass())
    }

    /**
     * QUIRK: the default collection constructors run in {@code validate} mode - known null values
     * are kept in the created item (unlike {@code create} mode which drops them).
     */
    @Test
    void collectionConstructorKeepsNullValuesInValidateMode() {
        DslObject itemMeta = teamMeta()

        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta, [[teamId: 'T1', name: null] as Map] as List<Map>)

        assertEquals(1, list.size())
        MapExt item = list.get(0)
        assertSame(itemMeta, item.getModel())
        assertEquals([teamId: 'T1', name: null] as Map, item)
    }

    @Test
    void collectionConstructorConvertsRawMapsThroughMapExtCreate() {
        DslObject itemMeta = teamMeta()

        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta, [[teamId: 'T1', name: 'Red'] as Map] as List<Map>)

        MapExt item = list.get(0)
        assertSame(itemMeta, item.getModel())
        assertEquals('T1', item.get('teamId'))
        assertEquals('Red', item.get('name'))
    }

    @Test
    void collectionConstructorRejectsUnknownPropertiesInValidateMode() {
        assertThrows(FrameworkException) {
            new ListExt<MapExt>(teamMeta(), [[teamId: 'T1', bogus: 'x'] as Map] as List<Map>)
        }
    }

    @Test
    void collectionConstructorInCreateModeDropsNullValues() {
        ListExt<MapExt> list = new ListExt<MapExt>(
                teamMeta(), [[teamId: 'T1', name: null] as Map] as List<Map>, SetModelMode.create)

        assertEquals([teamId: 'T1'] as Map, list.get(0))
    }

    @Test
    void collectionConstructorAcceptsNonListCollections() {
        DslObject itemMeta = teamMeta()
        Set<Map> source = new LinkedHashSet<Map>()
        source.add([teamId: 'T1', name: 'Red'] as Map)
        source.add([teamId: 'T2', name: 'Blue'] as Map)

        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta, source)

        assertEquals(2, list.size())
        assertEquals(['T1', 'T2'], [list.get(0).get('teamId'), list.get(1).get('teamId')])
    }

    @Test
    void dslArrayCollectionConstructorUsesTheArrayItemModel() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        ListExt<MapExt> list = new ListExt<MapExt>(teamsArray, [[teamId: 'T1', name: 'Red'] as Map] as List<Map>)

        assertSame(teamsArray.getItems(), list.getModel())
        assertSame(DslTestModels.teamMeta(project), list.get(0).getModel())
    }

    @Test
    void collectionConstructorRebindsMapExtItemsToTheListModel() {
        DslObject itemMetaA = teamMeta()
        DslObject itemMetaB = teamMeta()
        MapExt item = DslTestValues.of(itemMetaA, [teamId: 'T1', name: 'Red'] as Map<String, Object>)

        ListExt<MapExt> list = new ListExt<MapExt>(itemMetaB, [item] as List<Map>)

        assertEquals(1, list.size())
        assertSame(item, list.get(0))
        // same instance, rebound from model A to model B
        assertSame(itemMetaB, item.getModel())
    }

    @Test
    void dslOneOfCollectionConstructorResolvesTheArmPerItem() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        List<Map> raw = [
                [kind: 'person', id: 'P1', firstName: 'Ada'] as Map,
                [kind: 'org', id: 'O1', companyName: 'ACME'] as Map,
        ]

        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems, raw)

        assertEquals(2, list.size())
        assertSame(oneOf.person, list.get(0).getModel())
        assertSame(oneOf.org, list.get(1).getModel())
        assertEquals('Ada', list.get(0).get('firstName'))
        assertEquals('ACME', list.get(1).get('companyName'))
    }

    @Test
    void dslOneOfCollectionConstructorThrowsForUnknownDiscriminator() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()

        assertThrows(IllegalArgumentException) {
            new ListExt<MapExt>(oneOf.nodesItems, [[kind: 'nope', id: 'X'] as Map] as List<Map>)
        }
    }

    @Test
    void dslOneOfCollectionConstructorKeepsMapExtItemsOfTheMatchingArm() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt item = DslTestValues.of(oneOf.person,
                [kind: 'person', id: 'P1', firstName: 'Ada'] as Map<String, Object>)

        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems, [item] as List<Map>)

        assertEquals(1, list.size())
        assertSame(item, list.get(0))
        assertSame(oneOf.person, item.getModel())
    }

    // =====================================================================
    // static create
    // =====================================================================

    @Test
    void staticCreateBuildsTheListFromRawMaps() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        ListExt<MapExt> list = ListExt.create(
                teamsArray, [[teamId: 'T1', name: 'Red'] as Map] as List<Map>, SetModelMode.create, null, null)

        assertEquals(1, list.size())
        assertSame(teamsArray.getItems(), list.getModel())
        assertSame(DslTestModels.teamMeta(project), list.get(0).getModel())
        assertNull(list.getRootClass())
    }

    @Test
    void staticCreateForwardsRootClass() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        ListExt<MapExt> list = ListExt.create(
                teamsArray, [] as List<Map>, SetModelMode.create, MapObject, null)

        assertSame(MapObject, list.getRootClass())
        assertTrue(list.isEmpty())
    }

    @Test
    void staticCreateForwardsThePathToItemCreation() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')

        FrameworkException ex = assertThrows(FrameworkException) {
            ListExt.create(teamsArray, [[teamId: 'T1', bogus: 'x'] as Map] as List<Map>,
                    SetModelMode.validate, null, ['teams'])
        }

        List<String> errorPath = (List<String>) ex.params[1]
        assertTrue(errorPath.contains('bogus'))
        assertTrue(errorPath.contains('teams'))
    }

    @Test
    void staticCreateKeepsExistingMapExtItemInstances() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')
        MapExt item = DslTestValues.of(DslTestModels.teamMeta(project), [teamId: 'T1', name: 'Red'] as Map<String, Object>)

        ListExt<MapExt> list = ListExt.create(
                teamsArray, [item] as List<Map>, SetModelMode.validate, null, null)

        assertEquals(1, list.size())
        assertSame(item, list.get(0))
        assertSame(DslTestModels.teamMeta(project), item.getModel())
    }

    // =====================================================================
    // resetModel / init / setModel
    // =====================================================================

    @Test
    void resetModelClearsTheModel() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())

        list.resetModel()

        assertNull(list.getModel())
    }

    @Test
    void initTreatsNullPathAsAnEmptyPath() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.resetModel()

        list.init(itemMeta, [[teamId: 'T1', name: 'Red'] as Map] as List<Map>, SetModelMode.validate, null)

        assertEquals(1, list.size())
        assertSame(itemMeta, list.getModel())
        assertSame(itemMeta, list.get(0).getModel())
    }

    /**
     * QUIRK: re-binding to the SAME model instance is an identity check and returns before any
     * walk - an item bound to a different model is left untouched.
     */
    @Test
    void setModelWithTheSameInstanceIsANoOp() {
        DslObject itemMeta = teamMeta()
        DslObject otherMeta = teamMeta()
        MapExt item = DslTestValues.of(otherMeta, [teamId: 'T1', name: 'Red'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.add(item)
        assertSame(otherMeta, item.getModel())

        list.setModel((List) list, itemMeta, SetModelMode.validate, [])

        assertSame(itemMeta, list.getModel())
        // the early identity return means the item was NOT rebound
        assertSame(otherMeta, item.getModel())
    }

    @Test
    void setModelWithAPropertyModelOnlyRebinds() {
        DslArray tagsArray = (DslArray) DslTestModels.simpleArrayModel().selectOne('tags')
        DslProperty tagsItem = (DslProperty) tagsArray.getItems()
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())

        list.setModel([] as List<Map>, tagsItem, SetModelMode.validate, [])

        assertSame(tagsItem, list.getModel())
        assertTrue(list.isEmpty())
    }

    /**
     * QUIRK: when {@code setModel} walks the list itself and an element is a raw Map, the element
     * is replaced IN PLACE by a freshly created MapExt; MapExt elements are only rebound.
     */
    @Test
    void setModelRebindsMapExtElementsInPlaceWhenTheListIsSelf() {
        DslObject itemMetaA = teamMeta()
        DslObject itemMetaB = teamMeta()
        MapExt item = DslTestValues.of(itemMetaA, [teamId: 'T1', name: 'Red'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMetaA)
        list.add(item)

        list.setModel((List) list, itemMetaB, SetModelMode.validate, [])

        assertEquals(1, list.size())
        assertSame(item, list.get(0))
        assertSame(itemMetaB, item.getModel())
        assertSame(itemMetaB, list.getModel())
    }

    @Test
    void setModelReplacesRawMapElementsInPlaceWhenTheListIsSelf() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.add(DslTestValues.of(itemMeta, [teamId: 'T1', name: 'Red'] as Map<String, Object>))
        Map raw = [teamId: 'T2', name: 'Blue'] as Map
        ((List) list).set(0, raw)
        list.resetModel()

        list.setModel((List) list, itemMeta, SetModelMode.validate, [])

        assertEquals(1, list.size())
        assertTrue(list.get(0) instanceof MapExt)
        assertSame(itemMeta, list.get(0).getModel())
        assertEquals('T2', list.get(0).get('teamId'))
    }

    // =====================================================================
    // lookup bookkeeping (lookupItemId index)
    // =====================================================================

    @Test
    void lookupIdReturnsNullForKeylessCalls() {
        DslObject itemMeta = teamMeta()

        assertNull(new ListExt<MapExt>(itemMeta).lookupId('T1'))          // empty list
        assertNull(listWithTeamIds(itemMeta, 1).lookupId(null))           // null key
    }

    @Test
    void lookupIdScansSequentiallyAtOrBelowTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 5)

        // no index exists at 5 items - lookup falls back to the linear scan
        assertNull(list.getLookupItemId())
        MapExt found = list.lookupId('T3')
        assertEquals('T3', found.get('teamId'))
        assertNull(list.lookupId('T99'))
        // the scan does not build the index as a side effect
        assertNull(list.getLookupItemId())
    }

    @Test
    void lookupIdBuildsTheIndexAboveTheThreshold() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)

        assertNotNull(list.getLookupItemId())
        assertEquals(6, list.getLookupItemId().size())
        assertEquals('T6', list.lookupId('T6').get('teamId'))
        assertNull(list.lookupId('T99'))
    }

    @Test
    void lookupIdWithIndexSetOnAnEmptyListStillReturnsNull() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.setLookupItemId(['T1': teamItem(itemMeta, 'T1')] as Map<Object, MapExt>)

        assertNull(list.lookupId('T1'))
    }

    /**
     * QUIRK: once the index exists, lookupId trusts it and does not fall back to a scan. Mutating
     * an item's itemId leaves the index stale: the old key still resolves and the new key does not.
     */
    @Test
    void lookupIdTrustsAStaleIndexWithoutRescanning() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        MapExt first = list.get(0)

        first.put('teamId', 'TX')

        assertSame(first, list.lookupId('T1'))
        assertNull(list.lookupId('TX'))
    }

    @Test
    void addLookupIdDoesNothingBelowTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        list.addLookupId(teamItem(itemMeta, 'T1'))

        assertNull(list.getLookupItemId())
        assertTrue(list.isEmpty())
    }

    @Test
    void addLookupIdAtTheThresholdIndexesExistingAndNewItems() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 5)
        assertNull(list.getLookupItemId())

        list.addLookupId(teamItem(itemMeta, 'T6'))

        assertNotNull(list.getLookupItemId())
        assertEquals(6, list.getLookupItemId().size())
        assertSame(list.get(4), list.lookupId('T5'))
    }

    @Test
    void addLookupIdAddsToAnExistingIndexWithoutTouchingTheList() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 6)

        list.addLookupId(teamItem(itemMeta, 'T7'))

        assertEquals(7, list.getLookupItemId().size())
        assertEquals(6, list.size())
        assertNotNull(list.lookupId('T7'))
    }

    @Test
    void addLookupIdSkipsNullItemIds() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(root)
        ListExt<MapExt> list = listWithPlainRows(itemMeta, 5)
        assertNull(list.getLookupItemId())

        list.addLookupId(plainRow(itemMeta, 'ignored'))

        // the index was built but the keyless item yields no entry
        assertNotNull(list.getLookupItemId())
        assertTrue(list.getLookupItemId().isEmpty())
    }

    @Test
    void addAllLookupIdDoesNothingWhenTheResultingSizeStaysAtTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)
        List<MapExt> added = [
                teamItem(itemMeta, 'T3'),
                teamItem(itemMeta, 'T4'),
                teamItem(itemMeta, 'T5'),
        ]

        list.addAllLookupId(added)

        // 2 + 3 == 5 -> no index
        assertNull(list.getLookupItemId())
        assertEquals(2, list.size())
    }

    @Test
    void addAllLookupIdBuildsTheIndexAboveTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)
        List<MapExt> added = [
                teamItem(itemMeta, 'T3'),
                teamItem(itemMeta, 'T4'),
                teamItem(itemMeta, 'T5'),
                teamItem(itemMeta, 'T6'),
        ]

        list.addAllLookupId(added)

        assertNotNull(list.getLookupItemId())
        assertEquals(6, list.getLookupItemId().size())
        assertEquals(2, list.size())
        assertNotNull(list.lookupId('T6'))
    }

    @Test
    void addAllLookupIdSkipsNullItemIds() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(root)
        ListExt<MapExt> list = listWithPlainRows(itemMeta, 2)

        list.addAllLookupId([
                plainRow(itemMeta, 'a'),
                plainRow(itemMeta, 'b'),
                plainRow(itemMeta, 'c'),
                plainRow(itemMeta, 'd'),
        ])

        assertNotNull(list.getLookupItemId())
        assertTrue(list.getLookupItemId().isEmpty())
    }

    @Test
    void initLookupIdBuildsFromCurrentItemsAndSkipsNullIds() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(root)
        ListExt<MapExt> list = listWithPlainRows(itemMeta, 3)

        list.initLookupId()

        assertNotNull(list.getLookupItemId())
        assertTrue(list.getLookupItemId().isEmpty())
    }

    @Test
    void initLookupIdKeepsAnAlreadyBuiltIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        Map<Object, MapExt> first = list.getLookupItemId()
        assertNotNull(first)

        list.initLookupId()

        assertSame(first, list.getLookupItemId())
    }

    @Test
    void removeLookupIdsClearsTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        assertNotNull(list.getLookupItemId())

        list.removeLookupIds()

        assertNull(list.getLookupItemId())
    }

    @Test
    void removeLookupIdByIndexIsIgnoredWithoutAnIndex() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 5)

        list.removeLookupId(2)

        assertNull(list.getLookupItemId())
        assertEquals(5, list.size())
    }

    @Test
    void removeLookupIdByIndexRemovesTheIdAtThatPosition() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 7)
        assertNotNull(list.getLookupItemId().get('T3'))

        list.removeLookupId(2)

        assertNull(list.getLookupItemId().get('T3'))
        assertEquals(6, list.getLookupItemId().size())
        // removeLookupId only touches the index, not the list
        assertEquals(7, list.size())
    }

    @Test
    void removeLookupIdByIndexThrowsForAnOutOfRangeIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 5)

        assertThrows(IndexOutOfBoundsException) {
            list.removeLookupId(10)
        }
        assertThrows(IndexOutOfBoundsException) {
            new ListExt<MapExt>(teamMeta()).removeLookupId(0)
        }
    }

    /**
     * QUIRK: at six items or fewer the whole index is dropped instead of removing the single id;
     * above six only the item's key is removed.
     */
    @Test
    void removeLookupIdByItemDropsTheWholeIndexAtOrBelowSixItems() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 6)
        assertNotNull(list.getLookupItemId())

        list.removeLookupId(list.get(0))

        assertNull(list.getLookupItemId())
    }

    @Test
    void removeLookupIdByItemRemovesOnlyThatKeyAboveSixItems() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 7)
        assertNotNull(list.getLookupItemId().get('T3'))

        list.removeLookupId(list.get(2))

        assertNotNull(list.getLookupItemId())
        assertNull(list.getLookupItemId().get('T3'))
        assertEquals(6, list.getLookupItemId().size())
    }

    @Test
    void removeLookupIdByItemIsIgnoredWithoutAnIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 5)

        list.removeLookupId(list.get(0))

        assertNull(list.getLookupItemId())
        assertEquals(5, list.size())
    }

    @Test
    void removeLookupIdByKeylessItemIsANoOpAboveTheThreshold() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(root)
        ListExt<MapExt> list = listWithPlainRows(itemMeta, 7)
        assertNotNull(list.getLookupItemId())

        list.removeLookupId(list.get(0))

        assertNotNull(list.getLookupItemId())
        assertTrue(list.getLookupItemId().isEmpty())
    }

    /**
     * QUIRK: the lookups cache is never initialised by the class itself, so the legacy refresh
     * entry point throws until somebody injects the map.
     */
    @Test
    void refreshThrowsWhenTheLookupsMapWasNeverInitialised() {
        assertThrows(NullPointerException) {
            new ListExt<MapExt>(teamMeta()).refresh('anything')
        }
    }

    @Test
    void refreshRemovesTheNamedLookupWhenTheMapIsInitialised() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())
        Map<String, Map<Object, MapExt>> lookups = new LinkedHashMap<String, Map<Object, MapExt>>()
        lookups.put('a', new LinkedHashMap<Object, MapExt>())
        lookups.put('b', new LinkedHashMap<Object, MapExt>())
        list.setLookups(lookups)

        list.refresh('a')

        assertFalse(list.getLookups().containsKey('a'))
        assertTrue(list.getLookups().containsKey('b'))
        // removing a missing name is a no-op
        list.refresh('missing')
        assertTrue(list.getLookups().containsKey('b'))
    }

    // =====================================================================
    // mutation overrides - additions
    // =====================================================================

    @Test
    void addPopulatesTheIndexAtTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 5)
        assertNull(list.getLookupItemId())

        list.add(teamItem(itemMeta, 'T6'))

        assertEquals(6, list.size())
        assertNotNull(list.getLookupItemId())
        assertEquals(6, list.getLookupItemId().size())
    }

    @Test
    void addAtIndexUsesTheSameLookupBookkeeping() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 5)
        MapExt inserted = teamItem(itemMeta, 'T6')

        list.add(0, inserted)

        assertEquals(6, list.size())
        assertSame(inserted, list.get(0))
        assertSame(inserted, list.lookupId('T6'))
        assertEquals(6, list.getLookupItemId().size())
    }

    @Test
    void addFirstAndAddLastTrackTheIndex() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 6)

        list.addFirst(teamItem(itemMeta, 'T0'))
        list.addLast(teamItem(itemMeta, 'T7'))

        assertEquals(8, list.size())
        assertEquals('T0', list.get(0).get('teamId'))
        assertEquals('T7', list.get(7).get('teamId'))
        assertEquals(8, list.getLookupItemId().size())
        assertNotNull(list.lookupId('T0'))
        assertNotNull(list.lookupId('T7'))
    }

    @Test
    void addAllBelowTheThresholdLeavesNoIndex() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)

        list.addAll([
                teamItem(itemMeta, 'T3'),
                teamItem(itemMeta, 'T4'),
                teamItem(itemMeta, 'T5'),
        ])

        assertEquals(5, list.size())
        assertNull(list.getLookupItemId())
    }

    @Test
    void addAllAboveTheThresholdIndexesTheAddedItems() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)

        list.addAll([
                teamItem(itemMeta, 'T3'),
                teamItem(itemMeta, 'T4'),
                teamItem(itemMeta, 'T5'),
                teamItem(itemMeta, 'T6'),
        ])

        assertEquals(6, list.size())
        assertEquals(6, list.getLookupItemId().size())
        assertNotNull(list.lookupId('T6'))
    }

    @Test
    void addAllAtIndexInsertsInOrderAndTracksTheIndex() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)

        list.addAll(1, [
                teamItem(itemMeta, 'T3'),
                teamItem(itemMeta, 'T4'),
                teamItem(itemMeta, 'T5'),
                teamItem(itemMeta, 'T6'),
        ])

        assertEquals(6, list.size())
        assertEquals(['T1', 'T3', 'T4', 'T5', 'T6', 'T2'],
                list.collect { MapExt item -> item.get('teamId') })
        assertNotNull(list.lookupId('T4'))
    }

    // =====================================================================
    // mutation overrides - removals
    // =====================================================================

    @Test
    void clearDropsTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        assertNotNull(list.getLookupItemId())

        list.clear()

        assertTrue(list.isEmpty())
        assertNull(list.getLookupItemId())
    }

    @Test
    void retainAllCollectionDropsTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        List<MapExt> keep = [list.get(1), list.get(3)]

        boolean changed = list.retainAll(keep)

        assertTrue(changed)
        assertEquals(2, list.size())
        assertEquals(['T2', 'T4'], list.collect { MapExt item -> item.get('teamId') })
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeAllCollectionDropsTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        List<MapExt> remove = [list.get(0), list.get(2)]

        boolean changed = list.removeAll(remove)

        assertTrue(changed)
        assertEquals(4, list.size())
        assertEquals(['T2', 'T4', 'T5', 'T6'], list.collect { MapExt item -> item.get('teamId') })
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeObjectMapExtUpdatesTheIndexAndTheList() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        MapExt third = list.get(2)
        assertNotNull(list.getLookupItemId().get('T3'))

        boolean removed = list.remove(third)

        assertTrue(removed)
        assertEquals(6, list.size())
        assertNotNull(list.getLookupItemId())
        assertNull(list.getLookupItemId().get('T3'))
    }

    /**
     * QUIRK: remove(Object) updates the index by the ARGUMENT's itemId before delegating to the
     * value-based LinkedList removal. A non-present MapExt that merely shares an itemId with a
     * present item therefore corrupts the index: the list is unchanged, but the real item can no
     * longer be found by id.
     */
    @Test
    void removeObjectWithANonPresentMapExtDropsTheSharedIdFromTheIndex() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 7)
        MapExt phantom = DslTestValues.of(itemMeta, [teamId: 'T3', name: 'Different'] as Map<String, Object>)

        boolean removed = list.remove(phantom)

        assertFalse(removed)
        assertEquals(7, list.size())
        assertNull(list.getLookupItemId().get('T3'))
        assertNull(list.lookupId('T3'))
    }

    /**
     * QUIRK: any non-MapExt argument is coerced to int and treated as an INDEX for the lookup
     * bookkeeping, while the delegated LinkedList.remove still removes by VALUE. The index entry
     * is therefore dropped even though the list itself does not change.
     */
    @Test
    void removeObjectNonMapExtIsTreatedAsAnIndexForTheLookup() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)

        boolean removed = list.remove((Object) 2)

        assertFalse(removed)
        assertEquals(7, list.size())
        assertNull(list.getLookupItemId().get('T3'))
    }

    @Test
    void removeObjectNonMapExtDropsTheWholeIndexAtOrBelowSixItems() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        assertNotNull(list.getLookupItemId())

        boolean removed = list.remove((Object) 2)

        assertFalse(removed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeObjectWithANonNumericNonMapExtThrows() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)

        assertThrows(ClassCastException) {
            list.remove((Object) 'not-an-index')
        }
        // null is not a MapExt either - the int coercion unboxes it and NPEs
        assertThrows(NullPointerException) {
            list.remove((Object) null)
        }
        assertEquals(7, list.size())
    }

    @Test
    void removeByIndexReturnsTheElementAndUpdatesTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        MapExt third = list.get(2)
        assertNotNull(list.getLookupItemId().get('T3'))

        MapExt removed = list.remove(2)

        assertSame(third, removed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId().get('T3'))
    }

    @Test
    void removeByIndexThrowsForAnOutOfRangeIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 3)

        assertThrows(IndexOutOfBoundsException) {
            list.remove(99)
        }
        assertEquals(3, list.size())
    }

    @Test
    void removeFirstReturnsTheHeadAndUpdatesTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        MapExt head = list.get(0)

        MapExt removed = list.removeFirst()

        assertSame(head, removed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId().get('T1'))
    }

    /**
     * QUIRK: removeFirst() on an empty list throws IndexOutOfBoundsException (raised by the
     * pre-removal lookup bookkeeping), not LinkedList's NoSuchElementException.
     */
    @Test
    void removeFirstOnAnEmptyListThrowsIndexOutOfBounds() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())

        assertThrows(IndexOutOfBoundsException) {
            list.removeFirst()
        }
    }

    @Test
    void removeLastReturnsTheTailAndUpdatesTheIndex() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        MapExt tail = list.get(6)

        MapExt removed = list.removeLast()

        assertSame(tail, removed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId().get('T7'))
    }

    /**
     * QUIRK: removeLast() on an empty list throws IndexOutOfBoundsException (index -1 in the
     * pre-removal lookup bookkeeping), not LinkedList's NoSuchElementException.
     */
    @Test
    void removeLastOnAnEmptyListThrowsIndexOutOfBounds() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())

        assertThrows(IndexOutOfBoundsException) {
            list.removeLast()
        }
    }

    @Test
    void removeIfDropsTheIndexWhenSomethingWasRemoved() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)

        boolean changed = list.removeIf { MapExt item -> item.get('teamId') == 'T3' }

        assertTrue(changed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeIfKeepsTheIndexWhenNothingWasRemoved() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        Map<Object, MapExt> index = list.getLookupItemId()

        boolean changed = list.removeIf { MapExt item -> false }

        assertFalse(changed)
        assertEquals(7, list.size())
        assertSame(index, list.getLookupItemId())
    }

    @Test
    void removeRangeUpdatesEveryRemovedIdWhenTheIndexExists() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 8)

        list.subList(1, 4).clear()

        assertEquals(5, list.size())
        assertEquals(['T1', 'T5', 'T6', 'T7', 'T8'], list.collect { MapExt item -> item.get('teamId') })
        assertNotNull(list.getLookupItemId())
        assertNull(list.getLookupItemId().get('T2'))
        assertNull(list.getLookupItemId().get('T3'))
        assertNull(list.getLookupItemId().get('T4'))
    }

    @Test
    void removeRangeDropsTheIndexAtOrBelowSixItems() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 6)
        assertNotNull(list.getLookupItemId())

        list.subList(0, 2).clear()

        assertEquals(4, list.size())
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeLastOccurrenceRemovesTheLastEqualMapExt() {
        DslObject itemMeta = teamMeta()
        MapExt first = teamItem(itemMeta, 'T1')
        MapExt second = teamItem(itemMeta, 'T1')
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.add(first)
        list.add(second)

        boolean removed = list.removeLastOccurrence(first)

        assertTrue(removed)
        assertEquals(1, list.size())
        assertSame(first, list.get(0))
    }

    @Test
    void removeLastOccurrenceUpdatesTheIndexForAMapExt() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        MapExt third = list.get(2)

        boolean removed = list.removeLastOccurrence(third)

        assertTrue(removed)
        assertEquals(6, list.size())
        assertNull(list.getLookupItemId().get('T3'))
    }

    /**
     * QUIRK: same index coercion as remove(Object) - a non-MapExt argument updates the lookup by
     * index but the delegated LinkedList.removeLastOccurrence still removes by value.
     */
    @Test
    void removeLastOccurrenceNonMapExtIsTreatedAsAnIndexForTheLookup() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)

        boolean removed = list.removeLastOccurrence((Object) 2)

        assertFalse(removed)
        assertEquals(7, list.size())
        assertNull(list.getLookupItemId().get('T3'))
    }

    @Test
    void removeLastOccurrenceWithANonNumericNonMapExtThrows() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)

        assertThrows(ClassCastException) {
            list.removeLastOccurrence((Object) 'not-an-index')
        }
        assertThrows(NullPointerException) {
            list.removeLastOccurrence((Object) null)
        }
        assertEquals(7, list.size())
    }

    // =====================================================================
    // predicate overloads
    // =====================================================================

    @Test
    void retainAllPredicateRemovesNonMatchingItemsAndReportsTheChange() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        Predicate<MapExt> keep = { MapExt item -> item.get('teamId') in ['T1', 'T5'] } as Predicate<MapExt>

        boolean changed = list.retainAll(keep)

        assertTrue(changed)
        assertEquals(2, list.size())
        assertEquals(['T1', 'T5'], list.collect { MapExt item -> item.get('teamId') })
        assertNull(list.getLookupItemId())
    }

    @Test
    void retainAllPredicateReturnsFalseWhenEverythingMatches() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 3)
        Predicate<MapExt> keep = { MapExt item -> true } as Predicate<MapExt>

        boolean changed = list.retainAll(keep)

        assertFalse(changed)
        assertEquals(3, list.size())
    }

    @Test
    void removeAllPredicateRemovesMatchingItemsAndReportsTheChange() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 7)
        Predicate<MapExt> remove = { MapExt item -> item.get('teamId') in ['T2', 'T4'] } as Predicate<MapExt>

        boolean changed = list.removeAll(remove)

        assertTrue(changed)
        assertEquals(5, list.size())
        assertEquals(['T1', 'T3', 'T5', 'T6', 'T7'], list.collect { MapExt item -> item.get('teamId') })
        assertNull(list.getLookupItemId())
    }

    @Test
    void removeAllPredicateReturnsFalseWhenNothingMatches() {
        ListExt<MapExt> list = listWithTeamIds(teamMeta(), 3)
        Predicate<MapExt> remove = { MapExt item -> false } as Predicate<MapExt>

        boolean changed = list.removeAll(remove)

        assertFalse(changed)
        assertEquals(3, list.size())
    }

    // =====================================================================
    // createEmpty
    // =====================================================================

    @Test
    void createEmptyForADslObjectKeepsTheModelAndDropsTheRootClass() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')
        ListExt<MapExt> list = new ListExt<MapExt>(teamsArray, MapObject)
        list.add(teamItem(DslTestModels.teamMeta(project), 'T1'))

        ListExt<?> empty = list.createEmpty()

        assertTrue(empty.isEmpty())
        assertSame(teamsArray.getItems(), empty.getModel())
        // QUIRK: the root class is not carried over
        assertNull(empty.getRootClass())
    }

    @Test
    void createEmptyForADslOneOfKeepsTheModel() {
        DslOneOf items = DslTestModels.oneOfNodesModel().nodesItems
        ListExt<MapExt> list = new ListExt<MapExt>(items)

        ListExt<?> empty = list.createEmpty()

        assertTrue(empty.isEmpty())
        assertSame(items, empty.getModel())
    }

    @Test
    void createEmptyWithANullModelCreatesAModellessList() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())
        list.resetModel()

        ListExt<?> empty = list.createEmpty()

        assertTrue(empty.isEmpty())
        assertNull(empty.getModel())
    }

    /**
     * QUIRK: createEmpty falls back to the DslOneOf cast for any non-DslObject model, so a list
     * built over a simple-type array item (a DslProperty) cannot be cloned this way.
     */
    @Test
    void createEmptyThrowsForAPropertyModel() {
        DslArray tagsArray = (DslArray) DslTestModels.simpleArrayModel().selectOne('tags')
        ListExt<MapExt> list = new ListExt<MapExt>(tagsArray)

        assertThrows(ClassCastException) {
            list.createEmpty()
        }
    }

    // =====================================================================
    // addMap
    // =====================================================================

    @Test
    void addMapWithNoArgumentsCreatesAnEmptyModelledItem() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        MapExt result = list.addMap()

        assertEquals(1, list.size())
        assertSame(result, list.get(0))
        assertTrue(result.isEmpty())
        assertSame(itemMeta, result.getModel())
        assertNull(result.getItemId())
    }

    /**
     * QUIRK: a oneOf list cannot create an empty item - with a null content map findType has no
     * discriminator to read and dereferences null.
     */
    @Test
    void addMapWithNoArgumentsOnAOneOfListThrows() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems)

        assertThrows(NullPointerException) {
            list.addMap()
        }
        assertTrue(list.isEmpty())
    }

    @Test
    void addMapWithANullPlainMapCreatesAnEmptyModelledItem() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        MapExt result = list.addMap((Map) null)

        assertEquals(1, list.size())
        assertTrue(result.isEmpty())
        assertSame(itemMeta, result.getModel())
    }

    @Test
    void addMapWithAPlainMapCreatesAModelledItem() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        MapExt result = list.addMap([teamId: 'T1', name: 'Red'] as Map)

        assertEquals(1, list.size())
        assertSame(result, list.get(0))
        assertSame(itemMeta, result.getModel())
        assertEquals('T1', result.get('teamId'))
        assertEquals('Red', result.get('name'))
    }

    @Test
    void addMapWithAPlainMapConvertsNestedArrays() {
        DslObject project = DslTestModels.projectModel()
        DslObject teamMeta = DslTestModels.teamMeta(project)
        DslObject memberMeta = DslTestModels.memberMeta(teamMeta)
        ListExt<MapExt> list = new ListExt<MapExt>(memberMeta)

        MapExt result = list.addMap(
                [userId: 'U1', name: 'Ada', active: true, skills: [[skillId: 'S1', level: 2] as Map]] as Map)

        ListExt<MapExt> skills = (ListExt<MapExt>) result.get('skills')
        assertTrue(skills instanceof ListExt)
        assertEquals(1, skills.size())
        assertSame(DslTestModels.skillMeta(memberMeta), skills.get(0).getModel())
        assertEquals('S1', skills.get(0).get('skillId'))
    }

    /**
     * QUIRK: for plain maps the mode argument is ignored and MapExt.create always runs in
     * VALIDATE mode. A null value is therefore kept even when create was requested, and a merge
     * request still rejects unknown properties.
     */
    @Test
    void addMapWithAPlainMapIgnoresTheModeAndAlwaysValidates() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> nullKeeping = new ListExt<MapExt>(itemMeta)

        MapExt created = nullKeeping.addMap([teamId: 'T1', name: null] as Map, SetModelMode.create)

        assertTrue(created.containsKey('name'))
        assertNull(created.get('name'))

        ListExt<MapExt> unknownRejecting = new ListExt<MapExt>(itemMeta)
        assertThrows(FrameworkException) {
            unknownRejecting.addMap([teamId: 'T2', extra: 'E'] as Map, SetModelMode.merge)
        }
        assertTrue(unknownRejecting.isEmpty())
    }

    @Test
    void addMapWithAPlainMapRejectsUnknownProperties() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())

        assertThrows(FrameworkException) {
            list.addMap([teamId: 'T1', bogus: 'x'] as Map)
        }
        assertTrue(list.isEmpty())
    }

    @Test
    void addMapWithoutAModelThrows() {
        ListExt<MapExt> list = new ListExt<MapExt>(teamMeta())
        list.resetModel()

        assertThrows(IllegalArgumentException) {
            list.addMap([teamId: 'T1'] as Map)
        }
        assertTrue(list.isEmpty())
    }

    @Test
    void addMapWithAMapExtOfTheSameModelKeepsItWithoutRebinding() {
        DslObject itemMeta = teamMeta()
        MapExt item = DslTestValues.of(itemMeta, [teamId: 'T1', name: null] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        MapExt result = list.addMap(item, SetModelMode.create)

        assertSame(item, result)
        // no rebind happened, so the create-mode walk did NOT drop the null value
        assertTrue(item.containsKey('name'))
    }

    @Test
    void addMapWithAMapExtOfAnotherModelRebindsIt() {
        DslObject itemMetaA = teamMeta()
        DslObject itemMetaB = teamMeta()
        MapExt item = DslTestValues.of(itemMetaA, [teamId: 'T1', name: 'Red'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMetaB)

        MapExt result = list.addMap(item, SetModelMode.validate)

        assertSame(item, result)
        assertEquals(1, list.size())
        assertSame(itemMetaB, item.getModel())
    }

    @Test
    void addMapWithAMapExtForwardsTheModeWhenRebinding() {
        DslObject itemMetaA = teamMeta()
        DslObject itemMetaB = teamMeta()
        MapExt item = DslTestValues.of(itemMetaA, [teamId: 'T1', name: null] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMetaB)

        list.addMap(item, SetModelMode.create)

        assertSame(itemMetaB, item.getModel())
        assertFalse(item.containsKey('name'))
    }

    @Test
    void addMapWithAModellessMapExtRebindsIt() {
        DslObject itemMeta = teamMeta()
        MapExt item = new MapExt((DslObject) null)
        item.put('teamId', 'T1')
        item.put('name', 'Red')
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        MapExt result = list.addMap(item)

        assertSame(item, result)
        assertSame(itemMeta, item.getModel())
        assertEquals('Red', item.get('name'))
    }

    @Test
    void addMapDeduplicatesThroughTheLinearScanBelowTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        list.addMap([teamId: 'T1', name: 'Old'] as Map)
        assertNull(list.getLookupItemId())

        MapExt result = list.addMap([teamId: 'T1', name: 'New'] as Map)

        assertEquals(1, list.size())
        assertSame(result, list.get(0))
        assertEquals('New', result.get('name'))
    }

    @Test
    void addMapDeduplicatesThroughTheIndexAboveTheThreshold() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 7)
        assertNotNull(list.getLookupItemId())

        MapExt result = list.addMap([teamId: 'T3', name: 'Updated'] as Map)

        assertEquals(7, list.size())
        assertSame(result, list.lookupId('T3'))
        assertEquals('Updated', result.get('name'))
        assertEquals(7, list.getLookupItemId().size())
    }

    @Test
    void addMapDeduplicatesWhenTheIncomingItemIsAMapExt() {
        DslObject itemMeta = teamMeta()
        ListExt<MapExt> list = listWithTeamIds(itemMeta, 2)
        MapExt replacement = DslTestValues.of(itemMeta, [teamId: 'T1', name: 'New'] as Map<String, Object>)

        MapExt result = list.addMap(replacement)

        assertEquals(2, list.size())
        assertSame(replacement, result)
        assertSame(replacement, list.lookupId('T1'))
        assertEquals('New', replacement.get('name'))
    }

    @Test
    void addMapDeduplicatesCompositeItemIds() {
        DslObject root = DslTestModels.multiIdModel()
        DslObject rowsMeta = DslTestModels.rowsMeta(root)
        ListExt<MapExt> list = new ListExt<MapExt>(rowsMeta)
        for (int i = 1; i <= 7; i++) {
            list.add(DslTestValues.of(rowsMeta,
                    [code: "R$i".toString(), role: 'Admin', text: "old-$i".toString()] as Map<String, Object>))
        }

        MapExt result = list.addMap([code: 'R3', role: 'Admin', text: 'updated'] as Map)

        assertEquals(7, list.size())
        assertSame(result, list.lookupId([code: 'R3', role: 'Admin'] as Map))
        assertEquals('updated', result.get('text'))
        assertNull(list.lookupId([code: 'R3', role: 'Other'] as Map))
    }

    @Test
    void addMapDoesNotDeduplicateKeylessItems() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject itemMeta = DslTestModels.plainRowsItemMeta(root)
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)

        list.addMap([text: 'same'] as Map)
        list.addMap([text: 'same'] as Map)

        assertEquals(2, list.size())
        assertNull(list.get(0).getItemId())
    }

    @Test
    void addMapWithAOneOfPlainMapResolvesTheArmPerItem() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems)

        MapExt person = list.addMap([kind: 'person', id: 'P1', firstName: 'Ada'] as Map)
        MapExt org = list.addMap([kind: 'org', id: 'O1', companyName: 'ACME'] as Map)

        assertEquals(2, list.size())
        assertSame(oneOf.person, person.getModel())
        assertSame(oneOf.org, org.getModel())
    }

    @Test
    void addMapWithAOneOfPlainMapRejectsAnUnknownDiscriminator() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems)

        assertThrows(IllegalArgumentException) {
            list.addMap([kind: 'nope', id: 'X'] as Map)
        }
        assertTrue(list.isEmpty())
    }

    @Test
    void addMapWithAOneOfMapExtRebindsToTheMatchingArmOfThisList() {
        DslTestModels.OneOfNodesMeta otherOneOf = DslTestModels.oneOfNodesModel()
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt item = DslTestValues.of(otherOneOf.person,
                [kind: 'person', id: 'P1', firstName: 'Ada'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems)

        MapExt result = list.addMap(item)

        assertSame(item, result)
        assertEquals(1, list.size())
        assertSame(oneOf.person, item.getModel())
    }

    /**
     * QUIRK: a MapExt added to a oneOf list is dispatched by the discriminator VALUE in its
     * content. When the discriminator is missing, findType returns null and the subsequent
     * identity check dereferences it (NPE) instead of raising a framework validation error.
     */
    @Test
    void addMapWithAOneOfMapExtWithoutDiscriminatorThrows() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt item = DslTestValues.of(oneOf.person, [id: 'P1', firstName: 'Ada'] as Map<String, Object>)
        ListExt<MapExt> list = new ListExt<MapExt>(oneOf.nodesItems)

        assertThrows(NullPointerException) {
            list.addMap(item)
        }
        assertTrue(list.isEmpty())
    }

    @Test
    void addMapForwardsTheRootClassToCreatedItems() {
        DslObject project = DslTestModels.projectModel()
        DslArray teamsArray = (DslArray) project.selectOne('teams')
        DslObject itemMeta = (DslObject) teamsArray.getItems()
        itemMeta.className = 'NativeTeam'
        ListExt<MapExt> list = new ListExt<MapExt>(teamsArray, NativeTeamHolder)

        MapExt result = list.addMap([teamId: 'T1', name: 'Red'] as Map)

        assertTrue(result instanceof NativeTeamHolder.NativeTeam)
        assertEquals('T1', result.get('teamId'))
        assertEquals('Red', result.get('name'))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static DslObject teamMeta() {
        DslTestModels.teamMeta(DslTestModels.projectModel())
    }

    private static MapExt teamItem(DslObject itemMeta, String id) {
        DslTestValues.of(itemMeta, [teamId: id, name: "N-$id".toString()] as Map<String, Object>)
    }

    private static ListExt<MapExt> listWithTeamIds(DslObject itemMeta, int count) {
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        for (int i = 1; i <= count; i++) {
            list.add(teamItem(itemMeta, "T$i".toString()))
        }
        return list
    }

    private static MapExt plainRow(DslObject itemMeta, String text) {
        DslTestValues.of(itemMeta, [text: text] as Map<String, Object>)
    }

    private static ListExt<MapExt> listWithPlainRows(DslObject itemMeta, int count) {
        ListExt<MapExt> list = new ListExt<MapExt>(itemMeta)
        for (int i = 1; i <= count; i++) {
            list.add(plainRow(itemMeta, "row-$i".toString()))
        }
        return list
    }

    /**
     * Native-resolution carrier for addMap rootClass forwarding: DslObject.getJavaClass looks for
     * {@code NativeTeamHolder.name + '$' + model.className}, so the nested NativeTeam is
     * instantiated when the list has this root class and the item meta className is 'NativeTeam'.
     */
    static class NativeTeamHolder extends MapObject {
        static class NativeTeam extends MapObject {
            NativeTeam() {
                super((DslObject) null)
            }
        }

        NativeTeamHolder(DslObject model) {
            super(model)
        }
    }
}
