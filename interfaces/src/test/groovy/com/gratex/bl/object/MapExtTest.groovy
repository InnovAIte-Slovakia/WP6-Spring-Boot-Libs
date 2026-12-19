// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.object

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.dsl.DslFactory
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityManager
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.MapperTraverse
import com.gratex.bl.meta.MapObject
import com.gratex.bl.util.DslTestModels
import com.gratex.bl.util.DslTestValues
import com.gratex.bl.utils.Pair
import com.mongodb.client.FindIterable
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoCursor
import com.mongodb.client.model.Collation
import groovy.transform.CompileStatic
import org.bson.Document
import org.bson.conversions.Bson
import org.bson.types.Binary
import org.bson.types.ObjectId
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor

import java.time.*
import java.util.function.Consumer
import java.util.function.Function

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.Mockito.*

/**
 * Characterization (pinning) tests for {@link MapExt}, written as the safety net for the planned
 * Groovy-to-Java rewrite of the class.
 *
 * Every test pins the OBSERVED contract of the current implementation. QUIRK-marked tests document
 * non-obvious but established behaviors that must survive the rewrite unchanged; they are not bug
 * claims and may only change together with a deliberate production behavior change.
 *
 * The suite is organized method by method, in the order the methods appear in MapExt. Fixture
 * helpers come from the shared test-support module (DslTestModels, DslTestValues), same style as the
 * MapUtils pinning suite. The deep sub-collection loading paths (load with real storage access
 * via ApplicationEnvironment.clientFactory) are out of scope for pure unit tests; only their
 * early-exit contracts are pinned here.
 */
@CompileStatic
class MapExtTest {

    // =====================================================================
    // construction and model wiring
    // =====================================================================

    @Test
    void constructorWithNullModelSupportsModellessUse() {
        MapExt mapless = new MapExt(null)

        assertNull(mapless.getModel())
        // without loaded bookkeeping every property reports as loaded
        assertTrue(mapless.isLoaded('anything'))
        mapless.put('a', 1)
        assertEquals(1, mapless.get('a'))
    }

    @Test
    void modelMapConstructorDropsNullsAndAppliesCreateMode() {
        DslObject model = DslTestModels.dbProjectModel()

        MapExt result = new MapExt(model, [code: 'P1', name: null, teams: null] as Map<String, Object>, true)

        // raw null values are removed by the create pass; present values stay as raw entries
        assertEquals([code: 'P1'] as Map<String, Object>, result)
        assertSame(model, result.getModel())
    }

    /**
     * QUIRK: the protected model-map constructor puts ALL raw entries FIRST and runs the model
     * pass (setModelCreate) only afterwards, so nested raw maps are converted into MapExt
     * children with their model by the create pass, while known scalar entries are not re-put.
     */
    @Test
    void modelMapConstructorAppliesCreateModelOnRawContent() {
        DslObject model = DslTestModels.dbProjectModel()

        MapExt result = new MapExt(model, [code: 'P1', details: [id: 'D1'] as Map<String, Object>] as Map<String, Object>, true)

        // the nested raw map was converted into a MapExt child by the create pass
        MapExt details = (MapExt) result.get('details')
        assertEquals([id: 'D1'] as Map<String, Object>, details)
        assertSame(DslTestModels.dbDetailsMeta(model), details.getModel())
        assertEquals('P1', result.string('code'))
    }

    @Test
    void modelMapConstructorKeepsNullsInValidateMode() {
        DslObject model = DslTestModels.projectModel()

        MapExt result = new MapExt(model, [code: 'P1', name: null] as Map<String, Object>, false)

        // validate mode keeps null-valued raw entries
        assertEquals([code: 'P1', name: null] as Map<String, Object>, result)
        assertSame(model, result.getModel())
    }

    @Test
    void modelMapConstructorInValidateModeRejectsUnknownProperties() {
        DslObject model = DslTestModels.projectModel()

        assertThrows(FrameworkException) {
            new MapExt(model, [name: 'Alpha', unknown: 'x'] as Map<String, Object>, false)
        }
    }

    // =====================================================================
    // static create / setModel modes
    // =====================================================================

    @Test
    void createBuildsTypedMapFromGivenValues() {
        DslObject model = DslTestModels.projectModel()

        MapExt result = MapExt.create(model, [code: 'P1', name: 'Alpha'] as Map<String, Object>)

        // exact shape: nothing except the given values may leak into the result
        assertEquals([code: 'P1', name: 'Alpha'] as Map<String, Object>, result)
        assertSame(model, result.getModel())
    }

    @Test
    void createWithNullMetaThrows() {
        assertThrows(IllegalArgumentException) {
            MapExt.create(null, [code: 'P1'] as Map<String, Object>, SetModelMode.create, null)
        }
    }

    @Test
    void createWithoutMapReturnsEmptyMapWithTheModel() {
        DslObject model = DslTestModels.projectModel()

        MapExt result = MapExt.create(model)

        assertTrue(result.isEmpty())
        assertSame(model, result.getModel())
    }

    /**
     * QUIRK: a rootClass without matching generated natives still produces a plain MapExt:
     * getJavaClass looks up the generated class name, misses, falls back to the rootClass itself
     * and create() skips native instantiation for the fallback.
     */
    @Test
    void createWithRootClassFallsBackToPlainMapExt() {
        DslObject model = DslTestModels.projectModel()

        MapExt result = MapExt.create(model, [code: 'P1'] as Map<String, Object>, SetModelMode.create, MapObject.class)

        assertEquals([code: 'P1'] as Map<String, Object>, result)
        assertTrue(result instanceof MapExt)
        assertSame(model, result.getModel())
    }

    /**
     * Instantiates the native MapObject root configured on the model (javaRootClass wins over the
     * nested-class lookup). The stub's meta template is compiled at runtime by MetaCompiler.
     */
    @Test
    void createWithJavaRootClassInstantiatesTheNative() {
        DslObject model = plainModel()
        model.javaRootClass = StubMapObject

        MapExt result = MapExt.create(model, [name: 'Alpha'] as Map<String, Object>)

        assertTrue(result instanceof StubMapObject)
        assertEquals([name: 'Alpha'] as Map<String, Object>, result)
        assertSame(model, result.getModel())
    }

    /**
     * Native instantiation via getJavaClass: the lookup name is
     * rootClass.name + '$' + the model className; the nested stub class is found, is not abstract,
     * extends MapObject and differs from the rootClass -> it is instantiated.
     */
    @Test
    void createWithRootClassResolvesNestedNatives() {
        DslObject model = plainModel()
        model.className = 'NativeTestObject'

        MapExt result = MapExt.create(model, [name: 'Alpha'] as Map<String, Object>, SetModelMode.create, NativeHolder)

        assertTrue(result instanceof NativeHolder.NativeTestObject)
        assertEquals([name: 'Alpha'] as Map<String, Object>, result)
        assertSame(model, result.getModel())
    }

    @Test
    void createWithEmptyMapReturnsAnEmptyMapWithTheModel() {
        DslObject model = DslTestModels.projectModel()

        MapExt result = MapExt.create(model, [:] as Map<String, Object>)

        assertTrue(result.isEmpty())
        assertSame(model, result.getModel())
    }

    @Test
    void createDropsNullValuesInCreateMode() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [code: 'P1', name: null] as Map<String, Object>)

        assertEquals([code: 'P1'] as Map<String, Object>, result)
    }

    @Test
    void createThrowsForUnknownPropertiesWithValues() {
        FrameworkException ex = assertThrows(FrameworkException) {
            MapExt.create(DslTestModels.projectModel(), [code: 'P1', unknown: 'x'] as Map<String, Object>)
        }

        assertEquals(ValidationExceptions.MODEL_UNWANTED_PROPERTY_ERROR.code, ex.code)
        // first param: the offending key; second param: the path - which already contains the key itself
        assertEquals('unknown', ex.params[0])
        assertEquals(['unknown'], ex.params[1])
    }

    /**
     * QUIRK: '_delete' is a reserved word that bypasses the unknown-property check. A non-null
     * '_delete' input on any path is copied into the map as a regular entry although the model
     * does not define it. Only the reserved key itself behaves this way.
     */
    @Test
    void createKeepsTheReservedDeleteKeyAsRegularEntry() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [code: 'P1', _delete: 'flag'] as Map<String, Object>)

        assertEquals([code: 'P1', _delete: 'flag'] as Map<String, Object>, result)
    }

    @Test
    void createKeepsUnknownPropertiesOnOpenModels() {
        MapExt result = MapExt.create(openModel(), [code: 'P1', extra: 'E'] as Map<String, Object>)

        assertEquals([code: 'P1', extra: 'E'] as Map<String, Object>, result)
    }

    @Test
    void createPreservesInputKeyOrder() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [name: 'Alpha', code: 'P1'] as Map<String, Object>)

        assertEquals(['name', 'code'], new ArrayList<String>(result.keySet()))
    }

    @Test
    void createWrapsNestedObjectsAndArraysIntoExtTypes() {
        DslObject model = DslTestModels.dbProjectModel()

        MapExt result = MapExt.create(model, [
                details: [id: 'D1', note: 'n'] as Map<String, Object>,
                teams  : [[teamId: 'T1', name: 'Red']],
        ] as Map<String, Object>)

        MapExt details = (MapExt) result.get('details')
        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, details)
        assertSame(DslTestModels.dbDetailsMeta(model), details.getModel())

        ListExt<MapExt> teams = (ListExt<MapExt>) result.get('teams')
        assertEquals(1, teams.size())
        MapExt team = teams.get(0)
        assertEquals([teamId: 'T1', name: 'Red'] as Map<String, Object>, team)
        assertSame(DslTestModels.dbTeamMeta(model), team.getModel())
    }

    @Test
    void createKeepsSimpleTypeArraysAsPlainLists() {
        MapExt result = MapExt.create(DslTestModels.simpleArrayModel(), [tags: ['a', 'b']] as Map<String, Object>)

        Object tags = result.get('tags')
        assertTrue(tags instanceof List && !(tags instanceof ListExt))
        assertEquals(['a', 'b'], tags)
    }

    @Test
    void createAcceptsPrebuiltListExtValues() {
        DslObject model = DslTestModels.dbProjectModel()
        ListExt<MapExt> teams = DslTestValues.newList(DslTestModels.dbTeamMeta(model))
        teams.add(DslTestValues.of(DslTestModels.dbTeamMeta(model), [teamId: 'T1'] as Map<String, Object>))

        MapExt result = MapExt.create(model, [teams: teams] as Map<String, Object>)
        ListExt<MapExt> stored = (ListExt<MapExt>) result.get('teams')

        assertSame(teams, stored)
        assertEquals(1, stored.size())
        assertEquals('T1', stored.get(0).string('teamId'))
    }

    /**
     * QUIRK: prebuilt MapExt children inside the input map are kept AS-IS and only re-attached
     * under the owning key (their model is handed over through the same-model guard of setModel,
     * content is not revalidated and stays untouched).
     */
    @Test
    void createKeepsPrebuiltMapExtChildren() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt details = DslTestValues.of(DslTestModels.dbDetailsMeta(model), [id: 'D1'] as Map<String, Object>)

        MapExt result = MapExt.create(model, [details: details] as Map<String, Object>)

        assertSame(details, result.get('details'))
        assertEquals([id: 'D1'] as Map<String, Object>, result.get('details'))
        assertSame(DslTestModels.dbDetailsMeta(model), ((MapExt) result.get('details')).getModel())
    }

    /**
     * QUIRK: validate mode preserves explicit null values of known properties (only create mode
     * removes them), so the resulting map contains null-valued entries.
     */
    @Test
    void createInValidateModeKeepsKnownNullValues() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [code: 'P1', name: null] as Map<String, Object>, SetModelMode.validate, null)

        assertEquals([code: 'P1', name: null] as Map<String, Object>, result)
    }

    @Test
    void createInValidateModeSilentlyDropsUnknownNullProperties() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [name: 'Alpha', unknown: null] as Map<String, Object>, SetModelMode.validate, null)

        assertEquals([name: 'Alpha'] as Map<String, Object>, result)
    }

    /**
     * QUIRK: merge mode silently DROPS unknown input values (no error, no copy) while keeping
     * known null values, so the merge result contains only the modelled part of the input.
     */
    @Test
    void createInMergeModeSilentlyDropsUnknownInputValues() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [code: 'P1', name: null, unknown: 'x'] as Map<String, Object>, SetModelMode.merge, null)

        assertEquals([code: 'P1', name: null] as Map<String, Object>, result)
    }

    @Test
    void createInRemoveModeDropsUnknownPropertiesIncludingTheirValues() {
        MapExt result = MapExt.create(DslTestModels.projectModel(), [code: 'P1', unknown: 'junk'] as Map<String, Object>, SetModelMode.remove, null)

        assertEquals([code: 'P1'] as Map<String, Object>, result)
    }

    @Test
    void createResolvesOneOfArmsFromTheDiscriminatorValue() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()

        MapExt result = MapExt.create(oneOf.root, [kind: [kind: 'person', name: 'Nina']] as Map<String, Object>)

        MapExt kind = (MapExt) result.get('kind')
        assertEquals([kind: 'person', name: 'Nina'] as Map<String, Object>, kind)
        assertSame(oneOf.person, kind.getModel())
        assertEquals('Nina', result.getAt('kind.name'))
    }

    /**
     * QUIRK: create over a DslOneOf meta resolves the ARM model from the discriminator value and
     * returns the map OF THAT ARM.
     */
    @Test
    void createWithOneOfNodeItselfResolvesTheArmModel() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()

        MapExt result = MapExt.create(oneOf.kindOneOf, [kind: 'person', name: 'Nina'] as Map<String, Object>)

        assertEquals([kind: 'person', name: 'Nina'] as Map<String, Object>, result)
        assertSame(oneOf.person, result.getModel())
    }

    @Test
    void createWithUnknownOneOfDiscriminatorThrows() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()

        assertThrows(IllegalArgumentException) {
            MapExt.create(oneOf.kindOneOf, [kind: 'unknown'] as Map<String, Object>)
        }
    }

    /**
     * QUIRK: the setModel shorthand methods over EXISTING content with the setter target being a
     * different model instance run the mode flow with values == null: merge keeps unknown keys
     * (divergence - the create-input merge flow DROPS unknown input values), validate and create
     * reject unknown keys, remove deletes them. Same-model targets early-return without any
     * effect.
     */
    @Test
    void setModelModeShorthandsFollowTheModeContract() {
        assertAll(
                () -> {
                    MapExt map = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', extra: 'E'] as Map<String, Object>)
                    map.setModelMerge(DslTestModels.projectModel())
                    assertEquals([code: 'P1', extra: 'E'] as Map<String, Object>, map)
                },
                () -> assertThrows(FrameworkException) {
                    DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', extra: 'E'] as Map<String, Object>)
                            .setModelValidate(DslTestModels.projectModel())
                },
                () -> {
                    MapExt map = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)
                    map.setModelValidate(DslTestModels.projectModel())
                    assertEquals([code: 'P1'] as Map<String, Object>, map)
                },
                () -> {
                    MapExt map = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', extra: 'E'] as Map<String, Object>)
                    map.setModelRemove(DslTestModels.projectModel())
                    assertEquals([code: 'P1'] as Map<String, Object>, map)
                },
                () -> assertThrows(FrameworkException) {
                    DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', extra: 'E'] as Map<String, Object>)
                            .setModelCreate(DslTestModels.projectModel())
                },
                () -> {
                    MapExt map = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)
                    map.setModelCreate(DslTestModels.projectModel())
                    assertEquals([code: 'P1'] as Map<String, Object>, map)
                }
        )
    }

    @Test
    void setModelSwapsTheModelEvenForEmptyContent() {
        MapExt map = new MapExt(DslTestModels.projectModel())
        DslObject secondInstance = DslTestModels.projectModel()

        // empty content without values: the model is swapped, no walk happens
        map.setModelMerge(secondInstance)

        assertSame(secondInstance, map.getModel())
        assertTrue(map.isEmpty())
        assertFalse(map.isLazyLoadOff())
    }

    @Test
    void setModelAssignsTheModelToPrebuiltModellessChildren() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt parentlessChild = new MapExt(null)
        parentlessChild.put('id', 'D1')

        MapExt result = MapExt.create(model, [details: parentlessChild] as Map<String, Object>)

        MapExt stored = (MapExt) result.get('details')
        assertSame(parentlessChild, stored)
        assertSame(DslTestModels.dbDetailsMeta(model), stored.getModel())
        assertEquals([id: 'D1'] as Map<String, Object>, stored)
    }

    /**
     * The MapObject variant of the nested-map handling: instead of the create() + re-put used by
     * plain MapExt, the nested node is built via the MapObject branch of setModel, which hands
     * the value over through the holder's generated accessor machinery.
     */
    @Test
    void setModelOnMapObjectBuildsNestedNodesThroughGeneratedAccessors() {
        DslObject model = DslTestModels.dbProjectModel()
        StubMapObject holder = new StubMapObject(DslTestModels.dbProjectModel())

        holder.setModel(model, SetModelMode.merge, [], [
                details: [id: 'D1'] as Map<String, Object>,
        ] as Map<String, Object>)

        MapExt details = (MapExt) holder.get('details')
        assertEquals([id: 'D1'] as Map<String, Object>, details)
        assertSame(DslTestModels.dbDetailsMeta(model), details.getModel())
    }

    // =====================================================================
    // getRootClass
    // =====================================================================

    @Test
    void rootClassOfPlainMapExtIsNull() {
        assertNull(new MapExt(DslTestModels.projectModel()).getRootClass())
    }

    // =====================================================================
    // getAt - dotted path traversal
    // =====================================================================

    @Test
    void getAtReturnsTopLevelValue() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', name: 'Alpha'] as Map<String, Object>)

        assertEquals('P1', (String) root.getAt('code'))
        assertEquals('Alpha', (String) root.getAt('name'))
    }

    @Test
    void getAtFansOutOverNestedObjectAndArrayPaths() {
        DslObject projectMeta = DslTestModels.projectModel()
        DslObject teamMeta = DslTestModels.teamMeta(projectMeta)
        DslObject memberMeta = DslTestModels.memberMeta(teamMeta)

        MapExt root = DslTestValues.project(projectMeta, 'P1', 'Alpha', new BigDecimal('100.25'), [
                DslTestValues.team(teamMeta, 'T1', 'Red', [
                        DslTestValues.member(memberMeta, 'U1', 'John', true, [
                                DslTestValues.skill(DslTestModels.skillMeta(memberMeta), 'S1', 3, new BigDecimal('9.5')),
                        ] as List<MapExt>),
                ] as List<MapExt>),
        ] as List<MapExt>)

        // every path through an array property fans out over the array items and returns a List
        assertEquals(['Red'], root.getAt('teams.name'))
        assertEquals(['U1'], root.getAt('teams.members.userId'))
        assertEquals(['S1'], root.getAt('teams.members.skills.skillId'))
        assertEquals([3], root.getAt('teams.members.skills.level'))
    }

    @Test
    void getAtReturnsNullForMissingPropertyAndBrokenMidPath() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)

        assertNull(root.getAt('nothing'))
        assertNull(root.getAt('nothing.sub'))
        assertNull(root.getAt('a.b.c'))
    }

    @Test
    void getAtThrowsWhenIntermediateSegmentIsNotAMapOrList() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [name: 'Alpha'] as Map<String, Object>)

        // 'name' resolves to a String; walking further than a scalar is a hard error
        assertThrows(IllegalArgumentException) {
            root.getAt('name.first')
        }
    }

    /**
     * QUIRK: a PLAIN list (not ListExt) stored under a property is neither a ListExt nor a Map -
     * walking a path through it hits the hard else-branch and throws IllegalArgumentException.
     */
    @Test
    void getAtThrowsForPlainListIntermediates() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        root.put('teams', [[teamId: 'T1']] as List)

        assertThrows(IllegalArgumentException) {
            root.getAt('teams.teamId')
        }
    }

    /**
     * QUIRK: empty segments (leading, trailing or consecutive dots) are treated as a property
     * with the name '' - the extra dots are never ignored and do not shorten the path. Resolved
     * against a map (the walking root or any map-typed value) the missing '' key yields null.
     */
    @Test
    void getAtResolvesEmptySegmentsToNullEntriesAgainstMaps() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = DslTestValues.of(model, [details: new MapExt(DslTestModels.dbDetailsMeta(model))] as Map<String, Object>)

        assertNull(root.getAt('.code'))
        assertNull(root.getAt('details..note'))
        assertNull(root.getAt('details.'))
    }

    /**
     * QUIRK: the empty segment '' from extra dots is resolved against the PREVIOUS segment's
     * value: when that value is a scalar (neither Map nor ListExt), the walk hits the hard
     * else-branch and throws IllegalArgumentException - it does not fall back to null.
     */
    @Test
    void getAtThrowsWhenEmptySegmentIsResolvedAgainstAScalar() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)

        assertThrows(IllegalArgumentException) {
            root.getAt('code.')
        }
        assertThrows(IllegalArgumentException) {
            root.getAt('code..name')
        }
    }

    @Test
    void getAtReturnsTheListExtInstanceAtAListProperty() {
        MapExt root = singleTeamProject()

        assertSame(root.get('teams'), root.getAt('teams'))
    }

    /**
     * QUIRK: fan-out keeps positional correspondence - items missing the requested path contribute
     * a null entry instead of being skipped. An item whose path segment leads to a nested list
     * contributes a flattened list (addAll), a missing item contributes a null entry (add).
     */
    @Test
    void getAtFanOutAddsNullEntriesForItemsMissingThePath() {
        DslObject projectMeta = DslTestModels.projectModel()
        DslObject teamMeta = DslTestModels.teamMeta(projectMeta)
        DslObject memberMeta = DslTestModels.memberMeta(teamMeta)
        DslObject skillMeta = DslTestModels.skillMeta(memberMeta)

        MapExt memberWithSkills = DslTestValues.member(memberMeta, 'U1', 'John', true, [
                DslTestValues.skill(skillMeta, 'S1', 3, null),
                DslTestValues.skill(skillMeta, 'S2', 7, null),
        ] as List<MapExt>)
        MapExt memberWithoutSkills = DslTestValues.of(memberMeta, [userId: 'U2', name: 'Bea'] as Map<String, Object>)
        MapExt root = DslTestValues.project(projectMeta, 'P1', 'Alpha', null, [
                DslTestValues.team(teamMeta, 'T1', 'Red', [memberWithSkills, memberWithoutSkills] as List<MapExt>),
        ] as List<MapExt>)

        // U1: nested list flattened via addAll [3, 7]; U2: missing 'skills' key -> null entry appended
        assertEquals([3, 7, null], root.getAt('teams.members.skills.level'))
    }

    /**
     * QUIRK: fan-out over an EMPTY ListExt yields null for that item - a null slot in the
     * parent fan-out result, and null (not an empty list) when the fan-out starts at the empty
     * list itself.
     */
    @Test
    void getAtFanOutOverEmptyListsYieldsNull() {
        DslObject projectMeta = DslTestModels.projectModel()
        DslObject teamMeta = DslTestModels.teamMeta(projectMeta)

        MapExt root = DslTestValues.project(projectMeta, 'P1', 'Alpha', null, [
                // members stored as an EMPTY ListExt
                DslTestValues.team(teamMeta, 'T1', 'Red', [] as List<MapExt>),
                // 'members' key missing entirely
                DslTestValues.of(teamMeta, [teamId: 'T2', name: 'Blue'] as Map<String, Object>),
        ] as List<MapExt>)

        assertEquals([null, null], root.getAt('teams.members.userId'))

        MapExt emptyTeamsRoot = DslTestValues.project(projectMeta, 'P2', 'Empty', null, [] as List<MapExt>)
        assertNull(emptyTeamsRoot.getAt('teams.members.userId'))
    }

    // =====================================================================
    // typed accessors over getAt
    // =====================================================================

    @Test
    void typedAccessorsReturnTheStoredValue() {
        MapExt root = new MapExt(DslTestModels.projectModel())
        Binary blob = new Binary([1, 2, 3] as byte[])
        ObjectId oid = new ObjectId()
        root.put('name', 'Alpha')
        root.put('active', Boolean.TRUE)
        root.put('age', 42)
        root.put('count', 4200000000L)
        root.put('budget', new BigDecimal('10.50'))
        root.put('when', LocalDate.of(2024, 5, 6))
        root.put('createdAt', LocalDateTime.of(2024, 5, 6, 12, 30))
        root.put('tsOffset', ZonedDateTime.of(2024, 5, 6, 12, 30, 0, 0, java.time.ZoneOffset.UTC))
        root.put('atTime', LocalTime.of(10, 15, 30))
        root.put('span', Duration.ofHours(3))
        root.put('blob', blob)
        root.put('oid', oid)

        assertEquals('Alpha', root.string('name'))
        assertTrue(root.bool('active'))
        assertTrue(root.bool('age'))
        assertEquals(42, root.int32('age'))
        assertEquals(4200000000L, root.int64('count'))
        assertEquals(new BigDecimal('10.50'), root.decimal('budget'))
        assertEquals(LocalDate.of(2024, 5, 6), root.date('when'))
        assertEquals(LocalDateTime.of(2024, 5, 6, 12, 30), root.dateTime('createdAt'))
        assertEquals(ZonedDateTime.of(2024, 5, 6, 12, 30, 0, 0, java.time.ZoneOffset.UTC), root.dateTimeOffset('tsOffset'))
        assertEquals(LocalTime.of(10, 15, 30), root.time('atTime'))
        assertEquals(Duration.ofHours(3), root.duration('span'))
        assertSame(blob, root.binary('blob'))
        assertSame(oid, root.objectId('oid'))
    }

    @Test
    void typedAccessorsReturnNullForMissingPaths() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)

        assertNull(root.bool('nothing'))
        assertNull(root.int32('nothing'))
        assertNull(root.int64('nothing'))
        assertNull(root.decimal('nothing'))
        assertNull(root.date('nothing'))
        assertNull(root.dateTime('nothing'))
        assertNull(root.dateTimeOffset('nothing'))
        assertNull(root.time('nothing'))
        assertNull(root.duration('nothing'))
        assertNull(root.string('nothing'))
        assertNull(root.binary('nothing'))
        assertNull(root.objectId('nothing'))
        assertNull(root.list('nothing'))
        assertNull(root.map('nothing'))
    }

    /**
     * QUIRK: the typed accessors cast the stored value through Groovy's runtime conversion, not
     * through a plain checkcast: bool() coerces incompatible values by truthiness (a non-empty
     * String such as 'Alpha' reads as true), while map()/list() raise GroovyCastException - which
     * extends ClassCastException - for incompatible values. Established behavior; the Java
     * rewrite must reproduce these outcomes or change them deliberately.
     */
    @Test
    void typedAccessorCastsUseGroovyRuntimeConversion() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [name: 'Alpha'] as Map<String, Object>)

        assertAll(
                () -> assertTrue(root.bool('name')),        // truthiness: non-empty String -> true
                () -> assertThrows(ClassCastException) { root.map('name') },
                () -> assertThrows(ClassCastException) { root.list('name') }
        )
    }

    @Test
    void listAccessorReturnsTheStoredListExtInstance() {
        MapExt root = singleTeamProject()

        assertSame(root.get('teams'), root.list('teams'))
    }

    // =====================================================================
    // makeList / makeMap
    // =====================================================================

    @Test
    void makeListCreatesAndStoresListExtForArrayProperties() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        ListExt<MapExt> list = root.makeList('teams')

        assertTrue(list.isEmpty())
        assertSame(list, root.get('teams'))
        assertSame(DslTestModels.dbTeamMeta(model), list.getModel())

        // second call must return the existing instance
        assertSame(list, root.makeList('teams'))
    }

    @Test
    void makeListFillsTheListFromGivenIterable() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        List<Map> from = [
                [teamId: 'T1', name: 'Red'],
                [teamId: 'T2', name: 'Blue'],
        ] as List<Map>
        ListExt<MapExt> list = root.makeList('teams', from)

        assertEquals(2, list.size())
        assertEquals([teamId: 'T1', name: 'Red'] as Map<String, Object>, list.get(0))
        assertEquals([teamId: 'T2', name: 'Blue'] as Map<String, Object>, list.get(1))
        assertSame(list, root.get('teams'))
    }

    @Test
    void makeListThrowsForPropertiesMissingInTheModel() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            root.makeList('nonexistent')
        }

        assertTrue(ex.message.contains('nonexistent'))
    }

    @Test
    void makeMapCreatesAndStoresMapExtForObjectProperties() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        MapExt map = root.makeMap('details')

        assertTrue(map.isEmpty())
        assertSame(map, root.get('details'))
        assertSame(DslTestModels.dbDetailsMeta(model), map.getModel())
        assertSame(map, root.makeMap('details'))
    }

    @Test
    void makeMapFillsTheMapFromGivenSourceInValidateMode() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        MapExt map = root.makeMap('details', [id: 'D1', note: 'n'] as Map<String, Object>)

        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, map)
        assertSame(DslTestModels.dbDetailsMeta(model), map.getModel())
        assertSame(map, root.get('details'))
    }

    /**
     * QUIRK: makeMap on an ARRAY property casts the found DslArray node to DslObject and throws
     * ClassCastException (not IllegalArgumentException). The error type is part of the pinned
     * contract.
     */
    @Test
    void makeMapOnArrayPropertyThrowsClassCastException() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())

        assertThrows(ClassCastException) {
            root.makeMap('teams')
        }
    }

    @Test
    void makeMapThrowsForPropertiesMissingInTheModel() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            root.makeMap('nonexistent')
        }

        assertTrue(ex.message.contains('nonexistent'))
    }

    // =====================================================================
    // preparePath
    // =====================================================================

    @Test
    void preparePathAppliesTheClosureToTheRootForSingleSegmentPaths() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)
        List<Object> seen = []

        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair ->
            seen.add(pair.left())
            seen.add(pair.right())
            null
        }
        root.preparePath('code', closure)

        assertEquals(['code', root], seen)
        assertSame(root, seen[1])
    }

    @Test
    void preparePathThrowsForNullPath() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair -> null }

        assertThrows(IllegalArgumentException) {
            root.preparePath(null, closure)
        }
    }

    @Test
    void preparePathCreatesMissingObjectsAlongThePath() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair ->
            pair.right().put('note', 'created')
            null
        }

        root.preparePath('details.note', closure)

        MapExt details = (MapExt) root.get('details')
        assertTrue(details instanceof MapExt)
        assertEquals('created', details.string('note'))
        assertEquals('created', root.getAt('details.note'))
    }

    /**
     * QUIRK: for a MapObject holder the missing object along the path is created through
     * MapExt.create(..., create mode, getRootClass()) instead of the bare new MapExt(...) used
     * for plain Maps; without native config the result is a plain MapExt either way.
     */
    @Test
    void preparePathOnMapObjectCreatesThroughCreateMode() {
        DslObject model = DslTestModels.dbProjectModel()
        StubMapObject holder = new StubMapObject(model)
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair ->
            pair.right().put('note', 'created')
            null
        }

        holder.preparePath('details.note', closure)

        MapExt details = (MapExt) holder.get('details')
        assertTrue(details instanceof MapExt)
        assertSame(DslTestModels.dbDetailsMeta(model), details.getModel())
        assertEquals('created', details.string('note'))
    }

    @Test
    void preparePathReusesExistingMapExtInstances() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        MapExt details = root.makeMap('details')
        List<MapExt> seen = []

        Function<Pair<String, MapExt>, MapExt> closure = { Pair<String, MapExt> pair ->
            seen.add(pair.right())
            pair.right()
        }
        root.preparePath('details.note', closure)

        assertSame(details, seen[0])
        assertSame(details, root.get('details'))
    }

    /**
     * QUIRK: preparePath walks OBJECT oneOf properties with the discriminator VALUE as the middle
     * path segment ('kind.person.leaf'), resolving the polymorphic arm model for the created sub
     * map. The created arm map is stored under the oneOf PROPERTY key ('kind') and contains only
     * what the closure writes - the discriminator key itself is not copied.
     */
    @Test
    void preparePathWalksObjectOneOfThroughTheDiscriminatorSegment() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()
        MapExt root = DslTestValues.of(oneOf.root, [code: 'P1'] as Map<String, Object>)
        List<MapExt> seen = []

        Function<Pair<String, MapExt>, MapExt> closure = { Pair<String, MapExt> pair ->
            seen.add(pair.right())
            pair.right().put('name', 'Nina')
            pair.right()
        }
        MapExt result = (MapExt) root.preparePath('kind.person.name', closure)

        MapExt kind = (MapExt) root.get('kind')
        assertSame(kind, result)
        assertSame(kind, seen[0])
        assertSame(oneOf.person, kind.getModel())
        assertEquals([name: 'Nina'] as Map<String, Object>, kind)
        assertEquals('Nina', root.getAt('kind.name'))
    }

    @Test
    void preparePathThrowsWhenOneOfDiscriminatorSegmentIsMissing() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()
        MapExt root = new MapExt(oneOf.root)
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair -> null }

        // 'kind.person' lacks the leaf segment after the discriminator value
        assertThrows(IllegalArgumentException) {
            root.preparePath('kind.person', closure)
        }
    }

    @Test
    void preparePathThrowsForSimplePropertiesInsideThePath() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair -> null }

        // 'code' is a simple property - the path may only contain objects and oneOf objects
        assertThrows(IllegalArgumentException) {
            root.preparePath('code.next', closure)
        }
    }

    /**
     * QUIRK: when a plain Map (not MapExt) is stored under an object property, preparePath
     * performs its instanceof check on the SOURCE parent (always a MapExt) instead of the stored
     * value, then casts the plain Map to MapExt - a runtime ClassCastException results. The
     * misplaced assert is part of the established behavior.
     */
    @Test
    void preparePathThrowsOnPlainMapStoredUnderObjectProperty() {
        MapExt root = new MapExt(DslTestModels.dbProjectModel())
        root.put('details', [note: 'plain'] as Map<String, Object>)
        Function<Pair<String, MapExt>, Object> closure = { Pair<String, MapExt> pair -> null }

        assertThrows(ClassCastException) {
            root.preparePath('details.note', closure)
        }
    }

    // =====================================================================
    // putList / putMap
    // =====================================================================

    @Test
    void putListStoresTheGivenListExtInstance() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)
        ListExt<MapExt> teams = DslTestValues.newList(DslTestModels.dbTeamMeta(model))

        assertSame(teams, root.putList('teams', teams, SetModelMode.merge))
        assertSame(teams, root.get('teams'))
    }

    @Test
    void putListConvertsPlainListsIntoListExt() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        List plain = [[teamId: 'T1', name: 'Red']]
        ListExt<MapExt> stored = root.putList('teams', plain, SetModelMode.merge)

        assertTrue(stored instanceof ListExt)
        assertSame(stored, root.get('teams'))
        assertEquals([teamId: 'T1', name: 'Red'] as Map<String, Object>, stored.get(0))
    }

    /**
     * QUIRK: putList (and convertList on top of it) on a SIMPLE-type array (items are a property,
     * not an object) casts the DslProperty item model to DslOneOf and throws ClassCastException.
     * Only object- and oneOf-typed arrays are supported by putList.
     */
    @Test
    void putListOnSimpleTypeArrayThrowsClassCastException() {
        DslObject model = DslTestModels.simpleArrayModel()
        MapExt root = DslTestValues.of(model, [tags: ['a']] as Map<String, Object>)

        assertThrows(ClassCastException) {
            root.putList('tags', ['a'] as List, SetModelMode.merge)
        }
    }

    @Test
    void putListOnOneOfArrayResolvesTheArmForEveryItem() {
        DslTestModels.OneOfNodesMeta oneOf = DslTestModels.oneOfNodesModel()
        MapExt root = new MapExt(oneOf.root)

        List<Map> from = [
                [kind: 'person', id: 'P1', firstName: 'Ada'],
                [kind: 'org', id: 'P2', companyName: 'Bee'],
        ] as List<Map>
        ListExt<MapExt> stored = root.putList('nodes', from, SetModelMode.validate)

        assertEquals(2, stored.size())
        assertEquals([kind: 'person', id: 'P1', firstName: 'Ada'] as Map<String, Object>, stored.get(0))
        assertEquals([kind: 'org', id: 'P2', companyName: 'Bee'] as Map<String, Object>, stored.get(1))
        assertSame(oneOf.person, stored.get(0).getModel())
        assertSame(oneOf.org, stored.get(1).getModel())
    }

    @Test
    void putMapStoresTheGivenMapExtInstance() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)
        MapExt details = new MapExt(DslTestModels.dbDetailsMeta(model))

        assertSame(details, root.putMap('details', details))
        assertSame(details, root.get('details'))
    }

    @Test
    void putMapConvertsPlainMapsUsingCreateMode() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        MapExt stored = root.putMap('details', [id: 'D1', note: 'n'] as Map<String, Object>)

        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, stored)
        assertSame(DslTestModels.dbDetailsMeta(model), stored.getModel())
        assertSame(stored, root.get('details'))
    }

    /**
     * QUIRK: putMap always converts through create mode, so null values in the input map are
     * silently dropped - the stored map does not contain the null-valued keys.
     */
    @Test
    void putMapDropsNullValuesFromTheInputMap() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        MapExt stored = root.putMap('details', [id: null, note: 'n'] as Map<String, Object>)

        assertEquals([note: 'n'] as Map<String, Object>, stored)
    }

    // =====================================================================
    // getModel (property model resolution)
    // =====================================================================

    @Test
    void getModelResolvesOneOfArmsFromTheOneOfValue() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()
        MapExt root = new MapExt(oneOf.root)

        assertSame(oneOf.person, root.getModel('kind', 'person'))
        assertSame(oneOf.org, root.getModel('kind', 'org'))

        // no arm claims the given value
        assertThrows(IllegalArgumentException) {
            root.getModel('kind', 'unknown')
        }
    }

    @Test
    void getModelThrowsForSimpleProperties() {
        MapExt root = new MapExt(DslTestModels.projectModel())

        // the public accessor only returns OBJECT models - simple properties are rejected
        assertThrows(IllegalArgumentException) {
            root.getModel('name')
        }
    }

    /**
     * QUIRK: the map-based variant resolves the arm by looking up the oneOfIdProperty on the
     * GIVEN map; a record without a valid discriminator is rejected.
     */
    @Test
    void getModelFromRecordResolvesOneOfArmsByTheIdentifierProperty() {
        ObjectOneOfMeta oneOf = oneOfObjectModel()
        MapExt root = new MapExt(oneOf.root)

        assertSame(oneOf.person, root.getModel('kind', [kind: 'person'] as Map<String, Object>))
        assertThrows(IllegalArgumentException) {
            root.getModel('kind', [kind: 'unknown'] as Map<String, Object>)
        }
    }

    @Test
    void getModelFromRecordResolvesReferencedRepositories() {
        EntityRepository repo = mock(EntityRepository)
        DslObject referencedModel = plainModel()
        when(repo.model()).thenReturn(referencedModel)
        // test-local model: a simple property referencing the stubbed repository
        DslObject model = DslFactory.from(DslFactory.object([name: DslFactory.string().ref(repo)])).json(false).build()
        MapExt root = new MapExt(model)

        // the map-based model lookup resolves through the property's repository
        assertSame(referencedModel, root.getModel('name', [:] as Map<String, Object>))
    }

    /**
     * QUIRK: a property missing in the model yields a RuntimeException (not
     * IllegalArgumentException) mentioning the property.
     */
    @Test
    void getModelFromRecordThrowsForUnknownProperties() {
        MapExt root = new MapExt(DslTestModels.projectModel())

        RuntimeException ex = assertThrows(RuntimeException) {
            root.getModel('nonexistent', [:] as Map<String, Object>)
        }

        assertTrue(ex.message.contains('nonexistent'))
    }

    // =====================================================================
    // convertList / convertMap
    // =====================================================================

    @Test
    void convertListReturnsExistingListExtUntouched() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)
        ListExt<MapExt> teams = DslTestValues.newList(DslTestModels.dbTeamMeta(model))
        root.put('teams', teams)

        assertSame(teams, root.convertList('teams', SetModelMode.create))
    }

    @Test
    void convertListConvertsPlainListValues() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)
        root.put('teams', [[teamId: 'T9', name: 'Zen']] as List)

        ListExt<MapExt> stored = root.convertList('teams', SetModelMode.create)

        assertEquals([teamId: 'T9', name: 'Zen'] as Map<String, Object>, stored.get(0))
        assertSame(stored, root.get('teams'))
    }

    @Test
    void convertMapReturnsExistingMapExtAndKeepsContentOnSameModel() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt details = DslTestValues.of(DslTestModels.dbDetailsMeta(model), [id: 'D1'] as Map<String, Object>)
        MapExt root = DslTestValues.of(model, [details: details] as Map<String, Object>)

        assertSame(details, root.convertMap('details', SetModelMode.merge))
        assertEquals([id: 'D1'] as Map<String, Object>, root.get('details'))
    }

    @Test
    void convertMapCreatesAnEmptySubObjectForMissingValues() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)

        MapExt stored = root.convertMap('details', SetModelMode.merge)

        assertTrue(stored.isEmpty())
        assertSame(DslTestModels.dbDetailsMeta(model), stored.getModel())
        assertSame(stored, root.get('details'))
    }

    // =====================================================================
    // getUniqueId / getItemId / getIdentity
    // =====================================================================

    @Test
    void identityHelpersFollowTheEntityIdProperty() {
        MapExt project = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)

        assertEquals('P1', project.getUniqueId())
        assertEquals('P1', project.getItemId())
        assertEquals('P1', project.getIdentity())
    }

    @Test
    void identityHelpersUseSingleItemIdWithoutParents() {
        DslObject teamMeta = DslTestModels.teamMeta(DslTestModels.projectModel())
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1'] as Map<String, Object>)

        assertEquals('T1', team.getUniqueId())
        assertEquals('T1', team.getItemId())
        assertEquals('T1', team.getIdentity())
    }

    /**
     * QUIRK: getUniqueId switches to the composite-key Map as soon as parent references exist,
     * while getItemId keeps returning the single itemId value. The two methods diverge on the
     * same data; the rewrite must reproduce both behaviors.
     */
    @Test
    void getUniqueIdGrowsIntoKeyMapWhenParentReferencesExist() {
        DslObject rootMeta = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(rootMeta)
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1', projectRef: 'P1'] as Map<String, Object>)

        // getUniqueId: single itemId + parentIdProperties != null -> map of item ids AND parent ids
        assertEquals([teamId: 'T1', projectRef: 'P1'] as Map<String, Object>, team.getUniqueId())
        // getItemId: single itemId only, parents ignored
        assertEquals('T1', team.getItemId())
        assertEquals('T1', team.getIdentity())
    }

    @Test
    void identityHelpersUseCompositeItemIdsAsKeyMap() {
        DslObject rootMeta = DslTestModels.multiIdModel()
        DslObject rowMeta = DslTestModels.rowsMeta(rootMeta)
        MapExt row = DslTestValues.of(rowMeta, [code: 'R1', role: 'Admin'] as Map<String, Object>)

        Map<String, Object> expected = [code: 'R1', role: 'Admin'] as Map<String, Object>
        assertEquals(expected, row.getUniqueId())
        assertEquals(expected, row.getItemId())
        assertEquals(expected, row.getIdentity())
    }

    @Test
    void identityHelpersReturnNullOnKeylessModels() {
        DslObject rootMeta = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(rootMeta)
        MapExt row = DslTestValues.of(rowMeta, [text: 'hello'] as Map<String, Object>)

        assertNull(row.getUniqueId())
        assertNull(row.getItemId())
        assertNull(row.getIdentity())
    }

    // =====================================================================
    // getItemIdClause / getItemKeys
    // =====================================================================

    @Test
    void getItemKeysFollowsItemIdOrEntityIdProperties() {
        DslObject projectMeta = DslTestModels.projectModel()
        MapExt project = DslTestValues.of(projectMeta, [code: 'P1'] as Map<String, Object>)
        // itemIdProperties is null on the entity model -> entityId branch
        assertEquals([code: 'P1'] as Map<String, Object>, project.getItemKeys())

        DslObject teamMeta = DslTestModels.teamMeta(projectMeta)
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1'] as Map<String, Object>)
        // itemIdProperties wins when configured
        assertEquals([teamId: 'T1'] as Map<String, Object>, team.getItemKeys())
    }

    @Test
    void getItemKeysReturnsEmptyMapOnKeylessModels() {
        DslObject rootMeta = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(rootMeta)
        MapExt row = DslTestValues.of(rowMeta, [text: 'hello'] as Map<String, Object>)

        assertEquals([:] as Map<String, Object>, row.getItemKeys())
    }

    @Test
    void getItemIdClauseBuildsSingleEqForEntityId() {
        MapExt project = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', name: 'Alpha'] as Map<String, Object>)

        // the forked Filters.eq returns a BasicDBObject keyed by the property id
        assertEquals([code: 'P1'] as Map<String, Object>, project.getItemIdClause())
    }

    @Test
    void getItemIdClauseBuildsAndFilterWithParentFksFirst() {
        DslObject rootMeta = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(rootMeta)
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1', projectRef: 'P1'] as Map<String, Object>)

        // parentIdProperties eq filters come BEFORE the itemIdProperties eq filters
        assertEquals(['$and': [[projectRef: 'P1'] as Map<String, Object>, [teamId: 'T1'] as Map<String, Object>]] as Map<String, Object>,
                team.getItemIdClause())
    }

    @Test
    void getItemIdClauseBuildsEmptyAndFilterWithoutKeyProperties() {
        DslObject rootMeta = DslTestModels.plainRowsModel()
        DslObject rowMeta = DslTestModels.plainRowsItemMeta(rootMeta)
        MapExt row = DslTestValues.of(rowMeta, [text: 'hello'] as Map<String, Object>)

        assertEquals(['$and': []] as Map<String, Object>, row.getItemIdClause())
    }

    // =====================================================================
    // subMap
    // =====================================================================

    @Test
    void subMapCopiesOnlyRequestedExistingKeysInRequestedOrder() {
        MapExt root = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1', name: 'Alpha', budget: new BigDecimal('5')] as Map<String, Object>)

        MapExt answer = root.subMap(['budget', 'code', 'missing'] as List<String>)

        // exact shape: nothing except the requested copies may leak into the result
        assertEquals([budget: new BigDecimal('5'), code: 'P1'] as Map<String, Object>, answer)
        // copy order follows the REQUEST order, not the source order
        assertEquals(['budget', 'code'], new ArrayList<String>(answer.keySet()))
    }

    @Test
    void subMapSharesTheSourceModel() {
        DslObject model = DslTestModels.projectModel()
        MapExt root = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        assertSame(root.getModel(), root.subMap(['code'] as List<String>).getModel())
    }

    // =====================================================================
    // initLoaded / isLoaded / load (flag bookkeeping, early exits)
    // =====================================================================

    @Test
    void isLoadedDefaultsToTrueWithoutSubCollectionProperties() {
        MapExt project = DslTestValues.of(DslTestModels.projectModel(), [code: 'P1'] as Map<String, Object>)

        assertTrue(project.isLoaded('teams'))
        assertTrue(project.isLoaded('anything'))
    }

    @Test
    void loadedFlagsTrackSubCollectionProperties() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        assertFalse(project.isLoaded('teams'))
        // a property outside the sub collection properties is always considered loaded
        assertTrue(project.isLoaded('unknownProperty'))

        project.initLoaded('teams', true)
        assertTrue(project.isLoaded('teams'))

        project.initLoaded('teams', false)
        assertFalse(project.isLoaded('teams'))

        // initLoaded on a property outside the sub collection properties must stay a no-op
        project.initLoaded('unknownProperty', true)
        assertFalse(project.isLoaded('teams'))
    }

    @Test
    void loadReturnsFalseOnEarlyExits() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        // unknown property -> flag index not found
        assertFalse(project.load('unknownProperty', project))
        // already loaded -> second load is a no-op returning false
        project.initLoaded('teams', true)
        assertFalse(project.load('teams', project))
        // no loaded bookkeeping at all (model without sub collection properties)
        MapExt plain = DslTestValues.of(DslTestModels.projectModel(), [code: 'P2'] as Map<String, Object>)
        assertFalse(plain.load('teams', plain))
    }

    @Test
    void loadSkipsEverythingWhenLazyLoadIsOffOnTheParent() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)
        project.setLazyLoadOff(true)

        project.load(project, true)

        // nothing attempted: the flag stays untouched and no storage access happens
        assertFalse(project.isLoaded('teams'))
        project.setLazyLoadOff(false)
    }

    @Test
    void modelSwapWithoutSubCollectionsReportsEverythingLoaded() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        // the allocated flags lose their target model: everything reports loaded, load exits early
        project.setModelMerge(DslTestModels.projectModel())

        assertTrue(project.isLoaded('teams'))
        assertFalse(project.load('teams', project))
    }

    @Test
    void loadIteratesSubCollectionPropertiesSkippingAlreadyLoaded() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)
        project.initLoaded('teams', true)

        project.load(project, true)

        // the loop body runs, but every sub collection is already loaded - no storage access
        assertTrue(project.isLoaded('teams'))
    }

    /**
     * QUIRK: a load refused because the storage lookup is not allowed (nothing tracked) still marks
     * the sub collection property LOADED and removes the (empty) ListExt the dispatch created
     * under the property; storage is never queried.
     */
    @Test
    void loadWithoutStorageAllowedMarksPropertyLoadedAndCleansTheList() {
        MongoCollection<Document> collection = installMongoStorage([])
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        assertFalse(project.load('teams', project, false))

        assertTrue(project.isLoaded('teams'))
        assertNull(project.get('teams'))
        verify(collection, never()).find(any(Bson))
    }

    @Test
    void loadWithoutStorageAllowedStillAppliesTrackedSubEntities() {
        installTrackedStorage([[teamId: 'T1', name: 'N', projectRef: 'P1']] as List<Map>)
        DslObject model = DslTestModels.dbRecursiveModel()
        MapExt root = DslTestValues.of(model, [code: 'P1', projectRef: 'P1'] as Map<String, Object>)

        assertTrue(root.load('teams', root, false))

        assertEquals(['N'], root.getAt('teams.name'))
    }

    @Test
    void loadAppliesTrackedSubEntitiesToTheArrayProperty() {
        installTrackedStorage([[teamId: 'T1', name: 'N', projectRef: 'P1']] as List<Map>)
        DslObject model = DslTestModels.dbRecursiveModel()
        MapExt root = DslTestValues.of(model, [code: 'P1', projectRef: 'P1'] as Map<String, Object>)

        assertTrue(root.load('teams', root, true))

        assertTrue(root.isLoaded('teams'))
        assertEquals(['N'], root.getAt('teams.name'))
    }

    @Test
    void loadSubCollectionAppliesTrackedSubEntitiesViaTheClosure() {
        installTrackedStorage([[teamId: 'T2', name: 'M', projectRef: 'P9']] as List<Map>)
        DslObject model = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(model)
        MapExt entity = DslTestValues.of(teamMeta, [teamId: 'T2', projectRef: 'P9'] as Map<String, Object>)
        List<MapExt> collected = []
        Consumer<MapExt> closure = { MapExt mapExt -> collected.add(mapExt) }

        assertTrue(entity.loadSubCollection(teamMeta, true, entity, closure))

        assertEquals(1, collected.size())
        assertEquals([teamId: 'T2', name: 'M', projectRef: 'P9'] as Map<String, Object>, collected[0])
        assertSame(teamMeta, collected[0].getModel())
    }

    @Test
    void loadSubCollectionReturnsFalseForAModelWithoutASubCollection() {
        DslObject model = DslTestModels.dbProjectModel()
        DslObject detailsMeta = DslTestModels.dbDetailsMeta(model)
        MapExt root = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)
        List<MapExt> collected = []
        Consumer<MapExt> closure = { MapExt mapExt -> collected.add(mapExt) }

        assertFalse(root.loadSubCollection(detailsMeta, true, root, closure))

        assertTrue(collected.isEmpty())
    }

    /**
     * QUIRK: when the parent map does not carry the FK key, the query filter falls back to the
     * parent ENTITY identity (getItemId) for single-FK sub collections - observable through the
     * captured collection query filter.
     */
    @Test
    void loadSubCollectionQueriesStorageWithoutTrackingFallingBackToParentIdentity() {
        MongoCollection<Document> collection =
                installMongoStorage([new Document([teamId: 'T1', name: 'N'] as Map<String, Object>)])
        DslObject model = DslTestModels.dbRecursiveModel()
        MapExt root = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        // no 'projectRef' key on the parent map -> the filter falls back to parent.getItemId() = 'P1'
        assertTrue(root.load('teams', root, true))

        assertTrue(root.isLoaded('teams'))
        assertEquals(['N'], root.getAt('teams.name'))
        ArgumentCaptor<Bson> filterCaptor = ArgumentCaptor.forClass(Bson)
        verify(collection).find(filterCaptor.capture())
        // the forked Filters.and wraps the single eq filter in a $and entry
        assertEquals(['$and': [[projectRef: 'P1'] as Map<String, Object>]] as Map<String, Object>, (Map) filterCaptor.value)
    }

    @Test
    void loadObjectSubCollectionPutsTheRecordOnTheProperty() {
        installTrackedStorage([[detail: 'D']] as List<Map>)
        DslObject model = subObjectModel()
        MapExt root = new MapExt(model)

        assertTrue(root.load('details', root, true))

        assertTrue(root.isLoaded('details'))
        MapExt details = (MapExt) root.get('details')
        assertEquals([detail: 'D'] as Map<String, Object>, details)
    }

    @Test
    void loadMapSubCollectionsPutsRecordsUnderTheirItemIds() {
        installTrackedStorage([[id: 'X1', note: 'Note']] as List<Map>)
        DslObject model = additionalMapModel()
        MapExt root = new MapExt(model)

        assertTrue(root.load('details', root, true))

        MapExt base = (MapExt) root.get('details')
        assertEquals(['X1'], new ArrayList<String>(base.keySet()))
        assertEquals([id: 'X1', note: 'Note'] as Map<String, Object>, base.get('X1'))
        assertTrue(root.isLoaded('details'))
    }

    /**
     * QUIRK: when the tracked storage hands back no records, the base map the load created via
     * makeMap for the sub-collection property is REMOVED again - the property key vanishes
     * although the load reports success and the loaded flag is set.
     */
    @Test
    void loadMapSubCollectionsRemovesTheBaseWhenNoRecordsArrive() {
        installTrackedStorage([])
        MapExt root = new MapExt(additionalMapModel())

        assertTrue(root.load('details', root, true))

        assertNull(root.get('details'))
        assertTrue(root.isLoaded('details'))
    }

    /**
     * QUIRK: the object-lane load closure re-derives the STORAGE KEY from the record's own
     * discriminator value when the record model carries an enum-less oneOfId flag: the record is
     * put under the discriminator VALUE ('person'), while the loaded sub-collection property
     * 'shape' never receives the record. The tracker itself sees only the shapeSub collection.
     */
    @Test
    void loadObjectSubCollectionsReDerivesThePropertyFromTheRecordDiscriminator() {
        installTrackedStorage([[kind: 'person', firstName: 'Ada']] as List<Map>)
        MapExt root = new MapExt(subDiscriminatorModel())

        assertTrue(root.load('shape', root, true))

        MapExt record = (MapExt) root.get('person')
        assertEquals([kind: 'person', firstName: 'Ada'] as Map<String, Object>, record)
        assertNull(root.get('shape'))
        assertTrue(root.isLoaded('shape'))
    }

    /**
     * QUIRK: the tracked parent reference of loadSubCollection is assembled from the PARENT entity
     * and then MERGED with the FK values found on the current map (this) - the merged map is
     * passed to the entity manager.
     */
    @Test
    void loadSubCollectionMergesParentRefsFromTheCurrentMap() {
        EntityManager entityManager = installTrackedStorage([])

        DslObject rowMeta = multiParentRowMeta(multiParentModel())
        MapExt self = DslTestValues.of(multiParentRowMeta(multiParentModel()), [ownerRef: 'O1'] as Map<String, Object>)
        MapExt parent = DslTestValues.of(multiParentRowMeta(multiParentModel()), [companyRef: 'C2'] as Map<String, Object>)
        List<MapExt> collected = []
        Consumer<MapExt> closure = { MapExt mapExt -> collected.add(mapExt) }

        assertTrue(self.loadSubCollection(rowMeta, true, parent, closure))

        assertTrue(collected.isEmpty())
        ArgumentCaptor<Object> refCaptor = ArgumentCaptor.forClass(Object)
        verify(entityManager).getTrackedSubEntities(eq('rowSub'), refCaptor.capture())
        assertEquals([companyRef: 'C2', ownerRef: 'O1'] as Map<String, Object>, (Map) refCaptor.value)
    }

    /**
     * QUIRK: the untracked query resolves parent FKs by parentIdName first, then by the property
     * id. For multi-FK items no entity-identity fallback happens: a missing value is stored as a
     * null filter entry (companyRef: null). The forked Filters.and wraps all eq entries.
     */
    @Test
    void loadSubCollectionResolvesParentFksByParentIdNameOrPropertyId() {
        // variant A: the parent map carries the parentIdName key 'ownerRef'
        MongoCollection<Document> collectionA = installMongoStorage([])
        DslObject rootMetaA = multiParentModel()
        MapExt rootA = DslTestValues.of(rootMetaA, [code: 'P1', ownerRef: 'O1'] as Map<String, Object>)

        assertTrue(rootA.load('rows', rootA, true))
        assertTrue(rootA.isLoaded('rows'))

        ArgumentCaptor<Bson> filterCaptorA = ArgumentCaptor.forClass(Bson)
        verify(collectionA).find(filterCaptorA.capture())
        assertEquals(['$and': [[owner: 'O1'] as Map<String, Object>, [companyRef: null] as Map<String, Object>]] as Map<String, Object>,
                (Map) filterCaptorA.value)

        // variant B: only the FILED property id key 'owner' is present
        MongoCollection<Document> collectionB = installMongoStorage([])
        MapExt rootB = DslTestValues.of(multiParentModel(), [code: 'P2', owner: 'O2'] as Map<String, Object>)

        assertTrue(rootB.load('rows', rootB, true))

        ArgumentCaptor<Bson> filterCaptorB = ArgumentCaptor.forClass(Bson)
        verify(collectionB).find(filterCaptorB.capture())
        assertEquals(['$and': [[owner: 'O2'] as Map<String, Object>, [companyRef: null] as Map<String, Object>]] as Map<String, Object>,
                (Map) filterCaptorB.value)
    }

    /**
     * QUIRK: for the ONEOF-items lane the load result variable is combined with '&=' WITHOUT an
     * initial assignment (default false), so the whole lane returns FALSE even when every arm
     * loaded successfully. The records are still loaded into the list, both arms are queried and
     * the loaded flag is set. Duplicate ids across arms deduplicate in the list.
     */
    @Test
    void loadSubCollectionsRunEveryOneOfArmForArrayProperties() {
        EntityManager entityManager = installTrackedStorage([[kind: 'person', id: 'P1']] as List<Map>)

        DslObject model = oneOfSubArrayModel()
        MapExt root = new MapExt(model)
        DslOneOf oneOf = (DslOneOf) model.selectOne('nodes').asArray().items

        // observed contract: false return despite successful loads (unassigned-result '&=' quirk)
        assertFalse(root.load('nodes', root, true))

        ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String)
        verify(entityManager, times(2)).getTrackedSubEntities(nameCaptor.capture(), any())
        assertEquals(['personSub', 'orgSub'] as List<String>, nameCaptor.allValues)

        ListExt<MapExt> nodes = (ListExt<MapExt>) root.get('nodes')
        assertEquals(1, nodes.size())
        assertSame((DslObject) oneOf.types[0], nodes.get(0).getModel())
        assertTrue(root.isLoaded('nodes'))
    }

    /**
     * QUIRK: for the map-shaped sub collection on a ONEOF additionalProperties property, the
     * records from EVERY arm are put under their item id WITHOUT dedup - the later arm OVERWRITES
     * the earlier one (last arm wins), observable through the model of the stored record. The
     * load result is combined with '&=' over a never-assigned local (see the arms-array variant)
     * so the method returns false despite successful loads.
     */
    @Test
    void loadMapSubCollectionsLoopOneOfArmsAndOverwriteByItemId() {
        EntityManager entityManager = installTrackedStorage([[kind: 'person', id: 'P1']] as List<Map>)

        DslObject model = additionalMapOneOfModel()
        MapExt root = new MapExt(model)
        DslOneOf oneOf = (DslOneOf) ((DslObject) model.selectOne('details')).additionalProperties

        // observed contract: false return despite successful loads (unassigned-result '&=' quirk)
        assertFalse(root.load('details', root, true))

        ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String)
        verify(entityManager, times(2)).getTrackedSubEntities(nameCaptor.capture(), any())
        assertEquals(['personSub', 'orgSub'] as List<String>, nameCaptor.allValues)

        MapExt base = (MapExt) root.get('details')
        assertEquals(['P1'], new ArrayList<String>(base.keySet()))
        assertSame((DslObject) oneOf.types[1], ((MapExt) base.get('P1')).getModel())
        assertEquals([kind: 'person', id: 'P1'] as Map<String, Object>, base.get('P1'))
        assertTrue(root.isLoaded('details'))
    }

    /**
     * QUIRK: for a OBJECT-level oneOf sub collection, loadObjectSubCollections runs the loop over
     * BOTH arms and every arm's record REPLACES the property value (put, no dedup) - the last arm
     * wins, observable through the stored model. The load result is combined with '&=' over a
     * never-assigned local (see the arms-array variant) so the method returns false despite
     * successful loads.
     */
    @Test
    void loadObjectSubCollectionsLoopOneOfArmsAndOverwriteTheProperty() {
        EntityManager entityManager = installTrackedStorage([[kind: 'person', id: 'P1']] as List<Map>)

        DslObject model = subOneOfObjectModel()
        MapExt root = new MapExt(model)
        DslOneOf oneOf = (DslOneOf) model.selectOne('kind')

        // observed contract: false return despite successful loads (unassigned-result '&=' quirk)
        assertFalse(root.load('kind', root, true))

        ArgumentCaptor<String> nameCaptor = ArgumentCaptor.forClass(String)
        verify(entityManager, times(2)).getTrackedSubEntities(nameCaptor.capture(), any())
        assertEquals(['personSub', 'orgSub'] as List<String>, nameCaptor.allValues)

        MapExt kind = (MapExt) root.get('kind')
        assertSame((DslObject) oneOf.types[1], kind.getModel())
        assertEquals([kind: 'person', id: 'P1'] as Map<String, Object>, kind)
        assertTrue(root.isLoaded('kind'))
    }

    /**
     * QUIRK: when the record model carries a oneOfId property WITHOUT an enum definition, the
     * incoming doc's discriminator value selects the actual record model from the parent's
     * property (selectOne of the VALUE) and the record transforms into that model.
     */
    @Test
    void loadSubCollectionDispatchesRecordsByTheOneOfIdentifierProperty() {
        installTrackedStorage([[kind: 'person', id: 'P1', firstName: 'Ada']] as List<Map>)
        DslObject model = oneOfDispatchModel()
        MapExt root = new MapExt(model)
        DslObject personMeta = ((DslObject) model.selectOne('person')).asObject()

        assertTrue(root.load('records', root, true))

        ListExt<MapExt> records = (ListExt<MapExt>) root.get('records')
        assertEquals(1, records.size())
        assertSame(personMeta, records.get(0).getModel())
        assertEquals([kind: 'person', id: 'P1', firstName: 'Ada'] as Map<String, Object>, records.get(0))
        assertTrue(root.isLoaded('records'))
    }

    // =====================================================================
    // getEntityParentRef (static helper)
    // =====================================================================

    @Test
    void getEntityParentRefReturnsNullWhenModelHasNoParentProperties() {
        assertNull(MapExt.getEntityParentRef([skillId: 'S1'] as Map<String, Object>, DslTestModels.skillModel()))
    }

    @Test
    void getEntityParentRefResolvesSingleParentFromTheParentIdName() {
        DslObject itemMeta = DslTestModels.namedFkItemMeta(DslTestModels.namedFkModel())

        // value under the parentIdName key 'customName'
        assertEquals('K1', MapExt.getEntityParentRef([customName: 'K1'] as Map<String, Object>, itemMeta))
        // no value under the parentIdName key
        assertNull(MapExt.getEntityParentRef([note: 'x'] as Map<String, Object>, itemMeta))
    }

    /**
     * QUIRK: for a plain map the parentIdName key is read first, then the propertyId key is used
     * as a fallback. A plain map carrying just the FK propertyId value resolves through that
     * fallback; only a MapExt entity falls back to its item id.
     */
    @Test
    void getEntityParentRefFallsBackToThePropertyIdKeyOnAPlainMap() {
        DslObject itemMeta = DslTestModels.namedFkItemMeta(DslTestModels.namedFkModel())

        assertEquals('F1', MapExt.getEntityParentRef([fk: 'F1'] as Map<String, Object>, itemMeta))
    }

    @Test
    void getEntityParentRefReadsThePropertyIdKeyWhenNoParentIdNameIsSet() {
        DslObject recursive = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(recursive)

        assertEquals('P9', MapExt.getEntityParentRef([projectRef: 'P9'] as Map<String, Object>, teamMeta))
    }

    /**
     * QUIRK: for a MapExt entity a missing FK key falls back to the entity's own item id, not to
     * the propertyId entry.
     */
    @Test
    void getEntityParentRefFallsBackToTheMapExtItemIdForASingleParent() {
        DslObject recursive = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(recursive)
        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T2'] as Map<String, Object>)

        assertEquals('T2', MapExt.getEntityParentRef(team, teamMeta))
    }

    /**
     * QUIRK: in the multi-parent branch the result key is always the parentIdName (or the
     * propertyId when no parentIdName is set), while the value is read from that key first and
     * from the propertyId as a fallback. A map carrying just the FK propertyId value therefore
     * yields a parentIdName-keyed entry.
     */
    @Test
    void getEntityParentRefKeysMultiParentValuesByParentIdName() {
        DslObject rowMeta = multiParentRowMeta(multiParentModel())

        assertEquals([ownerRef: 'O1'] as Map<String, Object>,
                MapExt.getEntityParentRef([owner: 'O1'] as Map<String, Object>, rowMeta))
        // direct hit under the parentIdName keys passes through verbatim
        assertEquals([ownerRef: 'O1', companyRef: 'C1'] as Map<String, Object>,
                MapExt.getEntityParentRef([ownerRef: 'O1', companyRef: 'C1', note: 'x'] as Map<String, Object>, rowMeta))
    }

    /**
     * QUIRK: for a MapExt entity every missing parent FK falls back to the entity's own item id,
     * keyed by the parentIdName; a present FK value wins over the fallback.
     */
    @Test
    void getEntityParentRefFallsBackToTheMapExtItemIdForMultipleParents() {
        DslObject rootMeta = multiParentModel()
        DslObject rowMeta = multiParentRowMeta(rootMeta)
        MapExt row = DslTestValues.of(rootMeta, [code: 'P2'] as Map<String, Object>)

        assertEquals([:], MapExt.getEntityParentRef(row, rowMeta))

        row.put('ownerRef', 'O1')
        assertEquals([ownerRef: 'O1'] as Map<String, Object>,
                MapExt.getEntityParentRef(row, rowMeta))
    }

    @Test
    void getEntityParentRefSkipsNullValuesInMultiParentMap() {
        DslObject rootMeta = multiParentModel()
        DslObject rowMeta = multiParentRowMeta(rootMeta)

        assertEquals([companyRef: 'C1'] as Map<String, Object>,
                MapExt.getEntityParentRef([ownerRef: null, owner: null, companyRef: 'C1'] as Map<String, Object>, rowMeta))
    }

    /**
     * QUIRK: with multiple parentId properties an entity without FK values yields an EMPTY map;
     * with a single parentId property the equivalent input yields NULL. Asymmetric by structure -
     * pinned so the rewrite keeps it.
     */
    @Test
    void getEntityParentRefReturnsEmptyMapForMultiParentsWhenEntityHasNoValues() {
        DslObject rootMeta = multiParentModel()
        DslObject rowMeta = multiParentRowMeta(rootMeta)

        assertEquals([:] as Map<String, Object>, MapExt.getEntityParentRef([:] as Map<String, Object>, rowMeta))
    }

    // =====================================================================
    // createEmpty / cloneEmptyMap
    // =====================================================================

    @Test
    void createEmptyReturnsAnEmptyMapWithTheSameModel() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        MapExt empty = root.createEmpty()

        assertTrue(empty.isEmpty())
        assertSame(root.getModel(), empty.getModel())
    }

    @Test
    void cloneEmptyMapCopiesLoadedFlagsAndLazyLoadOffButNotContent() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)
        project.initLoaded('teams', true)
        project.setLazyLoadOff(true)

        MapExt clone = project.cloneEmptyMap()

        assertTrue(clone.isEmpty())
        assertTrue(clone.isLoaded('teams'))
        assertTrue(clone.isLazyLoadOff())
        assertTrue(project.isLoaded('teams'))
        project.setLazyLoadOff(false)
    }

    /**
     * Without loaded bookkeeping (no sub collection properties) the clone skips the flags copy
     * and reports every property as loaded, like the original.
     */
    @Test
    void cloneEmptyMapWithoutLoadedBookkeepingReportsEverythingLoaded() {
        DslObject model = DslTestModels.projectModel()
        MapExt project = DslTestValues.of(model, [code: 'P1'] as Map<String, Object>)

        MapExt clone = project.cloneEmptyMap()

        assertTrue(clone.isEmpty())
        assertTrue(clone.getLoaded() == null || clone.getLoaded().length == 0)
        assertTrue(clone.isLoaded('anything'))
        assertFalse(clone.isLazyLoadOff())
    }

    // =====================================================================
    // addMap (path walking + list insertion)
    // =====================================================================

    @Test
    void addMapReturnsFalseForSimplePropertyPaths() {
        MapExt root = new MapExt(DslTestModels.dbNestedSubModel())
        MapExt map = DslTestValues.of(DslTestModels.dbTeamMeta(DslTestModels.dbNestedSubModel()), [teamId: 'T1', name: 'A'] as Map<String, Object>)

        assertFalse(root.addMap('code', map))
        assertTrue(root.isEmpty())
    }

    /**
     * QUIRK: addMap only succeeds for paths whose LAST segment is an array property. When the
     * mid-path list cannot be descended (no matching item id, and the list stays empty), the
     * segment counter overflows and addMap reports false - while still leaving the created
     * structures (here an empty ListExt under 'teams') in place.
     */
    @Test
    void addMapReturnsFalseWhenMidPathListCannotBeDescended() {
        DslObject model = DslTestModels.dbProjectModel()
        MapExt root = new MapExt(model)
        MapExt map = DslTestValues.of(DslTestModels.dbDetailsMeta(model), [id: 'D1'] as Map<String, Object>)

        // 'teams' is empty, its item id cannot be matched against the details map
        assertFalse(root.addMap('teams.name', map))

        // the walk still created and stored an empty ListExt as a side effect
        Object teams = root.get('teams')
        assertTrue(teams instanceof ListExt && ((ListExt<MapExt>) teams).isEmpty())
    }

    @Test
    void addMapAddsFreshItemsAtTheTailList() {
        DslObject model = DslTestModels.dbNestedSubModel()
        MapExt root = new MapExt(model)
        MapExt team = DslTestValues.of(DslTestModels.dbTeamMeta(model), [teamId: 'T1', name: 'A'] as Map<String, Object>)

        assertTrue(root.addMap('teams', team))

        assertEquals(['A'], root.getAt('teams.name'))
        assertEquals(1, ((ListExt<MapExt>) root.get('teams')).size())
    }

    /**
     * QUIRK: an array item whose itemId already exists in the tail list makes addMap return
     * false - the walk descends into the existing item, the segment counter overflows, and no
     * merge or append takes place. Duplicates are REJECTED, not merged.
     */
    @Test
    void addMapRejectsDuplicateItemIdsAtTheTailList() {
        DslObject model = DslTestModels.dbNestedSubModel()
        MapExt root = new MapExt(model)
        MapExt team = DslTestValues.of(DslTestModels.dbTeamMeta(model), [teamId: 'T1', name: 'A'] as Map<String, Object>)
        assertTrue(root.addMap('teams', team))

        MapExt duplicate = DslTestValues.of(DslTestModels.dbTeamMeta(model), [teamId: 'T1', name: 'B'] as Map<String, Object>)
        assertFalse(root.addMap('teams', duplicate))

        ListExt<MapExt> teams = (ListExt<MapExt>) root.get('teams')
        assertEquals(1, teams.size())
        assertEquals('A', ((MapExt) teams.get(0)).string('name'))
    }

    @Test
    void addMapReturnsFalseWhenTheArrayPropertyHoldsAPlainList() {
        DslObject model = DslTestModels.dbNestedSubModel()
        MapExt root = new MapExt(model)
        root.put('teams', [[teamId: 'T1']] as List)
        MapExt team = DslTestValues.of(DslTestModels.dbTeamMeta(model), [teamId: 'T2', name: 'B'] as Map<String, Object>)

        assertFalse(root.addMap('teams', team))
    }

    /**
     * QUIRK: descending through mid-path arrays matches the itemId of the map BEING ADDED - every
     * mid-path array must already contain an item whose id equals that key on the incoming map
     * ('teamId' for the teams level). The incoming map may carry foreign keys that its own model
     * does not define; MapExt instances are stored without revalidation, so the stored item keeps
     * the foreign key.
     */
    @Test
    void addMapDescendsMidPathArraysUsingTheIncomingMapItemId() {
        DslObject model = DslTestModels.dbNestedSubModel()
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DslObject settingsModel = DslTestModels.dbNestedSettingsMeta(teamMeta)
        MapExt root = new MapExt(model)

        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1', name: 'A'] as Map<String, Object>)
        assertTrue(root.addMap('teams', team))

        // the seat carries 'teamId' of the existing team so the mid-path lookup matches
        MapExt seat = DslTestValues.of(DslTestModels.dbNestedSeatMeta(settingsModel), [seatId: 'S1', row: 'T1'] as Map<String, Object>)
        seat.put('teamId', 'T1')

        assertTrue(root.addMap('teams.settings.seats', seat))

        assertEquals(['S1'], root.getAt('teams.settings.seats.seatId'))
        ListExt<MapExt> teams = (ListExt<MapExt>) root.get('teams')
        MapExt createdTeam = (MapExt) teams.get(0)
        ListExt<MapExt> seats = (ListExt<MapExt>) createdTeam.getAt('settings.seats')
        assertEquals(1, seats.size())
        // stored without revalidation - the foreign 'teamId' key leaks into the item
        assertEquals([seatId: 'S1', row: 'T1', teamId: 'T1'] as Map<String, Object>, seats.get(0))
    }

    /**
     * QUIRK: without the mid-path matching key on the incoming map the walk breaks at the first
     * array level and addMap returns false - nothing is created below that level.
     */
    @Test
    void addMapReturnsFalseWhenMidPathIdsDoNotMatch() {
        DslObject model = DslTestModels.dbNestedSubModel()
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DslObject settingsModel = DslTestModels.dbNestedSettingsMeta(teamMeta)
        MapExt root = new MapExt(model)

        MapExt team = DslTestValues.of(teamMeta, [teamId: 'T1', name: 'A'] as Map<String, Object>)
        assertTrue(root.addMap('teams', team))

        // seat has no 'teamId' key -> mid-path lookup against teams breaks the walk
        MapExt seat = DslTestValues.of(DslTestModels.dbNestedSeatMeta(settingsModel), [seatId: 'S2', row: 'T1'] as Map<String, Object>)
        assertFalse(root.addMap('teams.settings.seats', seat))

        // nothing below the teams level was created
        ListExt<MapExt> teams = (ListExt<MapExt>) root.get('teams')
        assertEquals(1, teams.size())
        assertNull(((MapExt) teams.get(0)).getAt('settings.seats'))
    }

    /**
     * QUIRK: for a ONEOF array, addMap takes the FIRST ARM as the item model (used only for
     * itemId sampling), while the RECORD model resolution happens in the list addMap through
     * findType of the record itself - so org records with a person arm precedent still match by
     * their common id property.
     */
    @Test
    void addMapResolvesOneOfItemsForBothArms() {
        DslObject model = oneOfSubArrayModel()
        DslOneOf oneOf = (DslOneOf) model.selectOne('nodes').asArray().items
        MapExt root = new MapExt(model)

        MapExt personNode = DslTestValues.of((DslObject) oneOf.types[0], [kind: 'person', id: 'P9', firstName: 'Ada'] as Map<String, Object>)
        assertTrue(root.addMap('nodes', personNode))

        MapExt orgNode = DslTestValues.of((DslObject) oneOf.types[1], [kind: 'org', id: 'P8', companyName: 'Bee'] as Map<String, Object>)
        assertTrue(root.addMap('nodes', orgNode))

        ListExt<MapExt> nodes = (ListExt<MapExt>) root.get('nodes')
        assertEquals(2, nodes.size())
        assertEquals(['P9', 'P8'], root.getAt('nodes.id'))
        assertSame((DslObject) oneOf.types[1], nodes.get(1).getModel())
        assertEquals('Ada', nodes.get(0).string('firstName'))
        assertEquals('Bee', nodes.get(1).string('companyName'))
    }

    /**
     * QUIRK: composite item ids (multiple itemId properties) are matched as a whole MAP against
     * the list; an existing item with the same composite id blocks the add (false) and keeps the
     * original record.
     */
    @Test
    void addMapMatchesCompositeItemIdsAsAKeyMap() {
        DslObject model = DslTestModels.multiIdModel()
        DslObject rowMeta = DslTestModels.rowsMeta(model)
        MapExt root = new MapExt(model)

        MapExt row = DslTestValues.of(rowMeta, [code: 'R1', role: 'Admin', text: 'x'] as Map<String, Object>)
        assertTrue(root.addMap('rows', row))

        MapExt duplicate = DslTestValues.of(rowMeta, [code: 'R1', role: 'Admin', text: 'y'] as Map<String, Object>)
        assertFalse(root.addMap('rows', duplicate))

        ListExt<MapExt> rows = (ListExt<MapExt>) root.get('rows')
        assertEquals(1, rows.size())
        assertEquals('x', rows.get(0).string('text'))
    }

    /**
     * Helper: non-tracked factory stub over the (forked) MongoCollection query chain. Returns the
     * collection mock for filter capture; records are fed back through the cursor iterator.
     */
    private static MongoCollection<Document> installMongoStorage(List<Document> docs) {
        TransactionContext ctx = mock(TransactionContext)
        EntityManager entityManager = mock(EntityManager)
        when(entityManager.isTrackedSubEntities()).thenReturn(false)
        when(ctx.getEntityManager()).thenReturn(entityManager)

        MongoCollection<Document> collection = mock(MongoCollection)
        when(collection.find(any(Bson))).thenReturn(createFindIterable(docs))

        CoreClientFactory factory = mock(CoreClientFactory)
        when(factory.getEntityMapper()).thenReturn(mock(MapperTraverse))
        when(factory.tctx()).thenReturn(ctx)
        when(factory.getCollection(any(String), any(DslObject))).thenReturn(collection)
        ApplicationEnvironment.setClientFactory(factory)
        return collection
    }

    private static FindIterable<Document> createFindIterable(List<Document> docs) {
        return new FindIterable<Document>() {

            @Override
            MongoCursor<Document> iterator() {
                return new ListMongoCursor(docs)
            }

            @Override
            Document first() {
                return docs.isEmpty() ? null : docs.get(0)
            }

            @Override FindIterable<Document> comment(String comment) { return this }
            @Override FindIterable<Document> projection(Bson projection) { return this }
            @Override FindIterable<Document> collation(Collation collation) { return this }
            @Override FindIterable<Document> modifiers(Bson modifiers) { return this }
            @Override FindIterable<Document> sort(Bson sort) { return this }
            @Override FindIterable<Document> limit(int limit) { return this }
            @Override FindIterable<Document> skip(int skip) { return this }
            @Override FindIterable<Document> hint(Bson hint) { return this }
            @Override FindIterable<Document> distinct() { return this }
            @Override FindIterable<Document> distinctSelect() { return this }
            @Override FindIterable<Document> noLock() { return this }
        }
    }

    @CompileStatic
    private static class ListMongoCursor implements MongoCursor<Document> {
        private final Iterator<Document> delegate;

        ListMongoCursor(List<Document> docs) {
            this.delegate = docs.iterator();
        }

        @Override
        void close() throws IOException {}

        @Override
        boolean hasNext() {
            return delegate.hasNext()
        }

        @Override
        Document next() {
            return delegate.next()
        }
    }

    /**
     * Helper: tracked-entities storage stub for the load machinery - the entity manager hands
     * back the given documents (the same list for every arm/collection) and no Mongo structures
     * are needed. Installs the client factory globally; returns the entity manager mock so tests
     * can capture the parent refs and collection names it receives.
     */
    private static EntityManager installTrackedStorage(List<Map> docs) {
        MapperTraverse mapper = mock(MapperTraverse)
        TransactionContext ctx = mock(TransactionContext)
        EntityManager entityManager = mock(EntityManager)
        when(entityManager.isTrackedSubEntities()).thenReturn(true)
        when(entityManager.getTrackedSubEntities(any(), any())).thenReturn(docs)
        when(ctx.getEntityManager()).thenReturn(entityManager)

        CoreClientFactory factory = mock(CoreClientFactory)
        when(factory.getEntityMapper()).thenReturn(mapper)
        when(factory.tctx()).thenReturn(ctx)
        ApplicationEnvironment.setClientFactory(factory)
        return entityManager
    }

    @AfterEach
    void resetClientFactory() {
        ApplicationEnvironment.setClientFactory(null)
    }

    /**
     * Helper: single-team project tree used by accessor identity tests. Fresh canonical data on
     * every call.
     */
    private static MapExt singleTeamProject() {
        DslObject projectMeta = DslTestModels.projectModel()
        return DslTestValues.project(projectMeta, 'P1', 'Alpha', null, [
                DslTestValues.team(DslTestModels.teamMeta(projectMeta), 'T1', 'Red', [] as List<MapExt>),
        ] as List<MapExt>)
    }

    // =====================================================================
    // MapObject stubs - the meta templates are runtime-compiled by MetaCompiler
    // =====================================================================

    /** Bare MapObject stub: no getters/setters, so the generated meta has an empty property set. */
    static class StubMapObject extends MapObject {
        StubMapObject() {
            super((DslObject) null)
        }

        StubMapObject(DslObject model) {
            super(model)
        }
    }

    /**
     * Native-resolution carrier: getJavaClass looks for stub rootClass.name + '$' + model
     * className, so the nested NativeTestObject is found and instantiated for create().
     */
    static class NativeHolder extends MapObject {
        static class NativeTestObject extends MapObject {
            NativeTestObject() {
                super((DslObject) null)
            }
        }

        NativeHolder(DslObject model) {
            super(model)
        }
    }

    // =====================================================================
    // MapExt-only fixtures - kept LOCAL (not shared through test-support): only this suite
    // exercises these dispatch states of the load machinery and the pinning-sensitive models.
    // =====================================================================

    /** Handle for the OBJECT-level polymorphic 'kind' property fixture. */
    static class ObjectOneOfMeta {
        DslObject root
        DslOneOf kindOneOf  // the DslOneOf node of the 'kind' property - handed to create()/getModel()
        DslObject person    // 'person' arm, discriminator 'kind'
        DslObject org       // 'org' arm, discriminator 'kind'
    }

    /**
     * Root whose 'kind' OBJECT property is a polymorphic oneOf (not an array) - required by
     * MapExt.preparePath, which walks oneOf only on object properties. Arms carry DISJOINT
     * payload properties so wrong-arm selection is visible.
     */
    static ObjectOneOfMeta oneOfObjectModel() {
        DslObject root = from(object([
                code: string().entityId(),
                kind: oneOf([
                        object([
                                kind: string().oneOfId(['person']).required(),
                                name: string(),
                        ]),
                        object([
                                kind: string().oneOfId(['org']).required(),
                                size: int32(),
                        ]),
                ]),
        ])).json(false).build()

        DslOneOf kindOneOf = (DslOneOf) root.selectOne('kind')
        new ObjectOneOfMeta(
                root: root,
                kindOneOf: kindOneOf,
                person: armOf(kindOneOf, 'person'),
                org: armOf(kindOneOf, 'org'))
    }

    private static DslObject armOf(DslOneOf oneOf, String kind) {
        (DslObject) oneOf.types.find { arm -> arm.oneOfIdProperty.enumValues.contains(kind) }
    }

    /**
     * Root whose 'rows' array items carry TWO parent FK properties: 'owner' resolves from a key
     * NAMED 'ownerRef' (parentIdName) falling back to parent[owner], and 'companyRef' has no
     * parentIdName. Needed for the multi-FK branch of MapExt.getEntityParentRef and the FK
     * resolution variants of untracked sub-collection queries.
     */
    static DslObject multiParentModel() {
        from(object([
                code: string().entityId(),
                rows: array(object([
                        owner     : string().parentRef().parentIdName('ownerRef'),
                        companyRef: string().parentRef(),
                        note      : string(),
                ]).sub(collection('rowSub'))),
        ])).json(false).build()
    }

    private static DslObject multiParentRowMeta(DslObject root) {
        (DslObject) root.selectOne('rows').asArray().items
    }

    /** Root whose 'details' OBJECT property itself is a sub-collection (object-level .sub). */
    static DslObject subObjectModel() {
        from(object([
                code   : string().entityId(),
                details: object([detail: string()]).sub(collection('detailSub')),
        ])).json(false).build()
    }

    /**
     * Root where 'details' is a plain object whose additionalProperties item IS a sub-collection:
     * the dispatch state for MapExt.loadMapSubCollections - the property enters
     * subCollectionProperties through the additional flag while details.subCollection stays null.
     */
    static DslObject additionalMapModel() {
        from(object([
                code   : string().entityId(),
                details: object([id: string().itemId(), note: string()])
                        .additionalProperties(object([id: string().itemId(), note: string()])
                                .sub(collection('detailSub'))),
        ])).json(false).build()
    }

    /**
     * Root with additionalPropertiesAny=true: setModel/create must KEEP unknown properties
     * instead of raising MODEL_UNWANTED_PROPERTY_ERROR.
     */
    static DslObject openModel() {
        from(object([
                code: string().entityId(),
        ])).additionalProperties(true).json(false).build()
    }

    /** Minimal model with a single named property and no key definitions. */
    static DslObject plainModel() {
        from(object([
                name: string(),
        ])).json(false).build()
    }

    /**
     * Root where the 'records' array items carry a oneOfId FLAG without enum values, plus object
     * properties named after the discriminator values ('person', 'org'): the state for the
     * loadSubCollection record dispatch by parent.getModel().selectOne(discriminator).
     */
    static DslObject oneOfDispatchModel() {
        from(object([
                code   : string().entityId(),
                records: array(object([
                        kind: string().oneOfId(),
                        id  : string().itemId(),
                ]).sub(collection('recordsSub'))),
                person : object([kind: string().oneOfId(), id: string().itemId(), firstName: string()]),
                org    : object([kind: string().oneOfId(), id: string().itemId(), companyName: string()]),
        ])).json(false).build()
    }

    /** Root with a ONEOF array whose ARMS are sub-collection entities (person/org contexts). */
    static DslObject oneOfSubArrayModel() {
        from(object([
                code : string().entityId(),
                nodes: array(oneOf([
                        object([kind: string().oneOfId(['person']), id: string().itemId(), firstName: string()]).sub(collection('personSub')),
                        object([kind: string().oneOfId(['org']), id: string().itemId(), companyName: string()]).sub(collection('orgSub')),
                ])),
        ])).json(false).build()
    }

    /** additionalMapModel variant where the additionalProperties item is a ONEOF of sub-arms. */
    static DslObject additionalMapOneOfModel() {
        from(object([
                code   : string().entityId(),
                details: object([id: string().itemId(), note: string()])
                        .additionalProperties(oneOf([
                                object([kind: string().oneOfId(['person']), id: string().itemId(), firstName: string()]).sub(collection('personSub')),
                                object([kind: string().oneOfId(['org']), id: string().itemId(), companyName: string()]).sub(collection('orgSub')),
                        ])),
        ])).json(false).build()
    }

    /** Root whose OBJECT-level oneOf 'kind' property has sub-collection ARMS. */
    static DslObject subOneOfObjectModel() {
        from(object([
                code: string().entityId(),
                kind: oneOf([
                        object([kind: string().oneOfId(['person']), id: string().itemId(), firstName: string()]).sub(collection('personSub')),
                        object([kind: string().oneOfId(['org']), id: string().itemId(), companyName: string()]).sub(collection('orgSub')),
                ]),
        ])).json(false).build()
    }

    /**
     * Root where the OBJECT-level sub-collection property 'shape' has an item model with an
     * enum-less oneOfId flag; the state for the loadObjectSubCollections closure re-deriving the
     * storage property name from the record's own discriminator value (person/org props exist on
     * the root for the selectOne dispatch, mirroring the array dispatch fixture). The property
     * name differs from the discriminator values so the re-derivation is observable.
     */
    static DslObject subDiscriminatorModel() {
        from(object([
                code  : string().entityId(),
                shape : object([kind: string().oneOfId(), detail: string()]).sub(collection('shapeSub')),
                person: object([kind: string().oneOfId(), id: string().itemId(), firstName: string()]),
                org   : object([kind: string().oneOfId(), id: string().itemId(), companyName: string()]),
        ])).json(false).build()
    }
}
