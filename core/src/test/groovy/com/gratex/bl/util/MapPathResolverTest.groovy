// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util

import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileDynamic
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import static org.junit.jupiter.api.Assertions.*

@CompileStatic
class MapPathResolverTest {

    // =====================================================================
    // path: scalar walk and list-unwrap semantics
    // =====================================================================

    @Test
    void pathReadsSimpleSingleAndMultiLevelProperties() {
        Map details = [id: 'D1', note: 'n']
        Map tree = [code: 'PRJ1', name: 'Apollo', details: details]

        assertEquals('Apollo', MapPathResolver.path(tree, 'name'))
        assertEquals('n', MapPathResolver.path(tree, 'details.note'))
        assertEquals(details, MapPathResolver.path(tree, 'details'))
    }

    @Test
    void pathReturnsNullForNullSourceAndMissingKeysOnAnyLevel() {
        assertNull(MapPathResolver.path(null, 'anything'))

        Map tree = [name: 'Apollo', details: [note: 'n']]

        assertNull(MapPathResolver.path(tree, 'missing'))
        assertNull(MapPathResolver.path(tree, 'other.note'))                       // missing intermediate
        assertNull(MapPathResolver.path(tree, 'details.missing'))                  // missing leaf
    }

    /** QUIRK: a ONE-element list encountered on the way is UNWRAPPED to its item (null guard:
     * an EMPTY list yields null, a MULTI-element list breaks navigation with an exception). */
    @Test
    void pathUnwrapsSingleElementListsDuringNavigation() {
        Map item = [note: 'n']

        assertEquals('n', MapPathResolver.path([item], 'note'))                    // list as the root source
        assertEquals('n', MapPathResolver.path([details: [item]], 'details.note')) // list as an intermediate
    }

    @Test
    void pathReturnsNullForEmptyListAmidNavigation() {
        assertNull(MapPathResolver.path([details: []], 'details.note'))
    }

    /** QUIRK: a MULTI-element list on the path can not be navigated with plain segments -
     * one must use the bracket selector (tested below). */
    @Test
    void pathThrowsOnMultiElementListAmidNavigation() {
        Map tree = [items: [[note: 'a'], [note: 'b']]]

        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'items.note') }
    }

    /** QUIRK: the unwrap applies only BEFORE the next hop - the FINAL value is returned as-is,
     * so a one-element LIST property is returned as the list, not as its single item. */
    @Test
    void pathReturnsWholeListAsFinalValueWithoutUnwrapping() {
        Map tree = [tags: ['a']]

        assertEquals(['a'], MapPathResolver.path(tree, 'tags'))
    }

    @Test
    void pathThrowsWhenAnIntermediateIsScalar() {
        Map tree = [details: [note: 'n']]

        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'details.note.z') }
    }

    // =====================================================================
    // path: bracket item selectors over ListExt
    // =====================================================================

    /** QUIRK: in normal loaded trees the ListExt only knows its ITEM model (the array property's
     * model was consumed at construction), so the selector branches of path() fail at
     * source.getModel().asArray() - bracket selectors THROW for standard entities ("Dsl item is
     * not instance of dsl array teams"), wrapped into "... contains invalid item id selector". */
    @Test
    void pathBracketSelectorOnStandardArrayThrowsBecauseListModelIsTheItemModel() {
        DslObject root = DslTestModels.dbProjectModel()
        def tree = teamsTree(root, DslTestModels.dbTeamMeta(root))

        def ex = assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'teams[T1]') }
        assertTrue(ex.getMessage().contains('invalid item id selector'))
    }

    /** QUIRK: even with the array model attached, a plain String itemId can NOT be selected:
     * ModelUtils.convertByProperty returns null for unmodified String values and lookupId(null)
     * returns null - the selector is silently dropped, the result is null (not an error). */
    @Test
    void pathSelectorDropsStringItemIdsEvenWithArrayModelAttached() {
        DslObject root = DslTestModels.dbProjectModel()
        DslObject teamMetaB = DslTestModels.dbTeamMeta(root)
        MapExt tree = teamsTree(root, teamMetaB)
        attachArrayModel((ListExt<MapExt>) tree.get('teams'), root, 'teams')

        assertNull(MapPathResolver.path(tree, 'teams[T1]'))
    }

    @Test
    void pathSelectorResolvesSingleNumericItemIdWithArrayModelAttached() {
        DslObject root = DslTestModels.numSingleModel()
        DslObject numMetaB = DslTestModels.numRowsItemMeta(root)
        MapExt tree = DslTestValues.of(root, [
                code: 'P1',
                nums: new ListExt<MapExt>(numMetaB).tap {
                    add(DslTestValues.of(numMetaB, [numId: 7, label: 'L7'] as Map<String, Object>))
                    add(DslTestValues.of(numMetaB, [numId: 9, label: 'L9'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
        attachArrayModel((ListExt<MapExt>) tree.get('nums'), root, 'nums')

        MapExt item = (MapExt) MapPathResolver.path(tree, 'nums[7]')
        assertNotNull(item)
        assertEquals('L7', item['label'])

        assertEquals('L7', MapPathResolver.path(tree, 'nums[7].label'))             // navigation beyond the selector
        assertNull(MapPathResolver.path(tree, 'nums[99]'))                          // no match -> null
    }

    @Test
    void pathSelectorResolvesCompositeLongIdsViaJsonSelector() {
        DslObject root = DslTestModels.numCompositeModel()
        DslObject numMetaB = DslTestModels.numCompositeItemMeta(root)
        MapExt tree = DslTestValues.of(root, [
                code: 'P1',
                nums: new ListExt<MapExt>(numMetaB).tap {
                    add(DslTestValues.of(numMetaB, [x: 7L, y: 9L, label: 'A'] as Map<String, Object>))
                    add(DslTestValues.of(numMetaB, [x: 7L, y: 12L, label: 'B'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
        attachArrayModel((ListExt<MapExt>) tree.get('nums'), root, 'nums')

        MapExt item = (MapExt) MapPathResolver.path(tree, 'nums[{"x":7,"y":9}]')
        assertNotNull(item)
        assertEquals('A', item['label'])

        assertNull(MapPathResolver.path(tree, 'nums[{"x":7,"y":10}]'))              // mismatch -> null
    }

    /** QUIRK: composite ids typed int32 can never be selected: the JSON parser produces Integer
     * selector values and ModelUtils.convertByProperty has no Integer -> Int32 case (only Long),
     * so every component converts to null and the lookup always fails. */
    @Test
    void pathSelectorDropsIntCompositeIdsViaJsonSelector() {
        DslObject root = DslTestModels.intCompositeModel()
        DslObject numMetaB = DslTestModels.intCompositeItemMeta(root)
        MapExt tree = DslTestValues.of(root, [
                code: 'P1',
                nums: new ListExt<MapExt>(numMetaB).tap {
                    add(DslTestValues.of(numMetaB, [ci: 7, cj: 9, label: 'A'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
        attachArrayModel((ListExt<MapExt>) tree.get('nums'), root, 'nums')

        assertNull(MapPathResolver.path(tree, 'nums[{"ci":7,"cj":9}]'))
    }

    /** All selector failures are wrapped into IllegalArgumentException("Path: ... invalid item id
     * selector") - with the model so that the intended failure paths (not the asArray guard) fire. */
    @Test
    void pathWrapsSelectorFailuresIntoIllegalArgument() {
        DslObject metaB = DslTestModels.multiIdModel()
        DslObject rowsMetaB = DslTestModels.rowsMeta(metaB)
        MapExt tree = DslTestValues.of(metaB, [
                code: 'P1',
                rows: new ListExt<MapExt>(rowsMetaB).tap {
                    add(DslTestValues.of(rowsMetaB, [code: 'C1', role: 'R1', text: 'a'] as Map<String, Object>))
                    add(DslTestValues.of(rowsMetaB, [code: 'C1', role: 'R2', text: 'b'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
        attachArrayModel((ListExt<MapExt>) tree.get('rows'), metaB, 'rows')

        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'rows[{invalid') }
        // broken JSON
        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'rows[{"code":"C1"}]') }
        // wrong key count
        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'rows[{"code":"C1","other":"R2"}]') }
        // missing 'role'
    }

    @Test
    void pathThrowsWhenBracketPropertyIsNotAListExt() {
        Map tree = [items: [note: 'a']]                                     // plain map, not a ListExt

        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'items[a]') }
    }

    @Test
    void pathSelectorToleratesMissingListProperty() {
        MapExt noTeams = new MapExt(DslTestModels.dbProjectModel()); noTeams.put('code', 'PRJ1')
        assertNull(MapPathResolver.path(noTeams, 'teams[T1]'))
        // 'teams' not present at all -> null, no exception
    }

    /** Degenerate: no-id array model with the array property model attached - itemIdProperties is
     * null; the resulting NPE is wrapped into IllegalArgumentException. */
    @Test
    void pathWrapsNoItemModelSelectorFailure() {
        DslObject root = DslTestModels.plainRowsModel()
        DslObject rowMetaB = DslTestModels.plainRowsItemMeta(root)
        MapExt tree = DslTestValues.of(root, [
                code: 'P1',
                rows: new ListExt<MapExt>(rowMetaB).tap {
                    add(DslTestValues.of(rowMetaB, [text: 'a'] as Map<String, Object>))
                },
        ] as Map<String, Object>)
        attachArrayModel((ListExt<MapExt>) tree.get('rows'), root, 'rows')

        assertThrows(IllegalArgumentException) { MapPathResolver.path(tree, 'rows[x]') }
    }

    /** QUIRK: consecutive/trailing dot sequences create EMPTY segments that are processed as
     * property name ''. Normally that property is missing -> the path resolves to null (the
     * extra dot is NOT ignored). If the source really has a property named '', its value IS
     * used - as a final segment its value is returned, mid-path a scalar value throws
     * ("is not a Map or List with 1 item") like any scalar would. */
    @Test
    void pathResolvesOddDotsToNullInsteadOfIgnoringThem() {
        Map tree = [name: 'Apollo', a: [b: 'x']]

        assertNull(MapPathResolver.path(tree, 'note.'))                // trailing dot: property '' missing
        assertNull(MapPathResolver.path(tree, '.note'))                // leading dot: property '' missing
        assertNull(MapPathResolver.path(tree, 'a..b'))                 // empty segment: property '' missing
        assertNull(MapPathResolver.path(tree, ''))                     // empty path = single '' segment

        // when the source legitimately carries a property named '':
        assertEquals('E', MapPathResolver.path(['': 'E'], ''))         // final '' segment returns it
        assertThrows(IllegalArgumentException) { MapPathResolver.path(['': 'E'], '.note') }   // scalar mid-path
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

    /**
     * The bracket selector branches of path() need the ListExt to carry the ARRAY property model
     * itself (source.getModel().asArray()); normal loaded trees only know the item model, so this
     * helper arranges the working state deliberately (in production it exists only for nested
     * array models).
     * @CompileDynamic because @CompileStatic raises a false positive on the DslArray ->
     * DslModelItem field write (the runtime cast works, as DslTestModels.arrayItem proves).
     */
    @CompileDynamic
    private static void attachArrayModel(ListExt<MapExt> list, DslObject rootMeta, String arrayProp) {
        list.model = (DslArray) rootMeta.selectOne(arrayProp)
    }

}
