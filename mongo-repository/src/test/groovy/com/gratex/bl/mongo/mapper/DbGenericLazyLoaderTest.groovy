// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.mongo.mapper

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Test

import java.util.function.Function

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.anyBoolean
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.same
import static org.mockito.Mockito.*

/**
 * Characterization tests for {@link DbGenericLazyLoader}: the empty-object handling in
 * applyProperties and the pre-order closure that lazily loads nested sub-collections.
 */
@CompileStatic
class DbGenericLazyLoaderTest {

    // =====================================================================
    // getMaxItemsLimit
    // =====================================================================

    /**
     * QUIRK: the Groovy truthiness check treats 0 as absent but any negative value as present.
     */
    @Test
    void getMaxItemsLimitUsesZeroAsFallbackAndKeepsNegativeValues() {
        int original = ApplicationEnvironment.getLimitMaxItems()
        try {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(99)

            assertEquals(5, DbGenericLazyLoader.getMaxItemsLimit(5).intValue())
            assertEquals(99, DbGenericLazyLoader.getMaxItemsLimit(0).intValue())
            assertEquals(-3, DbGenericLazyLoader.getMaxItemsLimit(-3).intValue())
        } finally {
            ApplicationEnvironmentTestSupport.setLimitMaxItems(original)
        }
    }

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    void constructorEnablesPreOrderClosureEvaluation() {
        DbGenericLazyLoader loader = new DbGenericLazyLoader(simpleModel())

        assertTrue(loader.isPreOrderClosureEval())
        assertNotNull(loader.getClosure())
    }

    // =====================================================================
    // applyProperties: empty object materialization
    // =====================================================================

    @Test
    void absentObjectPropertyIsNotMaterialized() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    /**
     * QUIRK: only objects created by this loader are removed after the visit. An empty object that
     * already exists in the input is left untouched.
     */
    @Test
    void presentEmptyObjectPropertyIsKept() {
        DslObject model = simpleModel()
        DslObject detailsMeta = objectMeta(model, 'details')
        MapExt details = new MapExt(detailsMeta)
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', details)
        }

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        assertTrue(entity.containsKey('details'))
        assertSame(details, entity.get('details'))
        assertTrue(details.isEmpty())
    }

    @Test
    void presentNonEmptyObjectPropertyIsKept() {
        DslObject model = simpleModel()
        DslObject detailsMeta = objectMeta(model, 'details')
        MapExt details = new MapExt(detailsMeta).tap {
            put('id', 'D1')
            put('note', 'n')
        }
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('details', details)
        }

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        assertEquals([id: 'D1', note: 'n'] as Map<String, Object>, entity.get('details'))
        assertSame(details, entity.get('details'))
    }

    @Test
    void absentScalarAndArrayPropertiesAreNotMaterialized() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        assertFalse(entity.containsKey('name'))
        assertFalse(entity.containsKey('tags'))
        assertFalse(entity.containsKey('details'))
    }

    @Test
    void createdEmptyObjectIsKeptWhenTheClosurePopulatesIt() {
        DslObject model = simpleModel()
        DslObject detailsMeta = objectMeta(model, 'details')
        MapExt replacement = new MapExt(detailsMeta).tap { put('id', 'D1') }
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }
        DbGenericLazyLoader loader = new DbGenericLazyLoader(model)
        loader.closure({ RuleContext c ->
            c.path == '$.details' ? replacement : null
        } as Function<RuleContext, Object>)

        loader.apply((TransactionContext) null, entity, entity)

        assertSame(replacement, entity.get('details'))
    }

    /**
     * QUIRK: the addKeys cleanup casts whatever is stored under the materialized key to MapExt.
     * A closure that replaces the empty object with a scalar therefore fails the traversal.
     */
    @Test
    void replacingTheCreatedObjectWithAScalarIsRejected() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }
        DbGenericLazyLoader loader = new DbGenericLazyLoader(model)
        loader.closure({ RuleContext c ->
            c.path == '$.details' ? 'scalar' : null
        } as Function<RuleContext, Object>)

        assertThrows(ClassCastException) {
            loader.apply((TransactionContext) null, entity, entity)
        }
    }

    /**
     * QUIRK: enabling removeNull makes super.applyProperties drop the temporarily created empty
     * object, and the addKeys cleanup then dereferences the missing key.
     */
    @Test
    void removeNullTurnsTheEmptyObjectCleanupIntoANullPointerException() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }
        DbGenericLazyLoader loader = new DbGenericLazyLoader(model)
        loader.removeNull()

        assertThrows(NullPointerException) {
            loader.apply((TransactionContext) null, entity, entity)
        }
    }

    @Test
    void applyPropertiesOnAPlainMapDoesNotCreateObjects() {
        DslObject model = simpleModel()
        Map<String, Object> entity = new LinkedHashMap<String, Object>()
        entity.put('code', 'P1')

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, new MapExt(model))

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    @Test
    void applyPropertiesWithoutNodeDoesNotCreateObjects() {
        DslObject model = simpleModel()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }
        DbGenericLazyLoader loader = new DbGenericLazyLoader(model)
        CoreRuleContext ctx = new CoreRuleContext()
        ctx.push(entity, null, model, '$')

        loader.applyProperties(ctx, entity, null)

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    @Test
    void applyPropertiesWithoutObjectPropertiesDoesNotCreateObjects() {
        DslObject model = object().additionalProperties().json(false).build()
        MapExt entity = new MapExt(model).tap { put('code', 'P1') }
        DbGenericLazyLoader loader = new DbGenericLazyLoader(model)
        CoreRuleContext ctx = new CoreRuleContext()
        ctx.push(entity, null, model, '$')

        loader.applyProperties(ctx, entity, model)

        assertEquals([code: 'P1'] as Map<String, Object>, entity)
    }

    // =====================================================================
    // lazy-load closure
    // =====================================================================

    @Test
    void nestedObjectIsLoadedIntoTheNearestSubCollectionParent() {
        DslObject model = nestedSubModel()
        DslObject teamMeta = arrayItem(model, 'teams')
        DslObject settingsMeta = objectMeta(teamMeta, 'settings')
        MapExt settings = spy(new MapExt(settingsMeta).tap { put('detail', 'd') })
        MapExt team = new MapExt(teamMeta).tap {
            put('teamId', 'T1')
            put('settings', settings)
        }
        ListExt<MapExt> teams = new ListExt<MapExt>(arrayMeta(model, 'teams'))
        teams.add(team)
        MapExt entity = new MapExt(model).tap {
            put('code', 'P1')
            put('teams', teams)
        }
        doNothing().when(settings).load(any(MapExt.class), anyBoolean())

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        // the lazy loader never allows a storage lookup, only tracked sub entities are applied
        verify(settings).load(same(team), eq(false))
    }

    @Test
    void lazyLoadIsSkippedWhenTheValueHasLazyLoadOff() {
        DslObject model = nestedSubModel()
        DslObject teamMeta = arrayItem(model, 'teams')
        DslObject settingsMeta = objectMeta(teamMeta, 'settings')
        MapExt settings = spy(new MapExt(settingsMeta).tap { put('detail', 'd') })
        settings.setLazyLoadOff(true)
        MapExt team = new MapExt(teamMeta).tap { put('teamId', 'T1'); put('settings', settings) }
        ListExt<MapExt> teams = new ListExt<MapExt>(arrayMeta(model, 'teams'))
        teams.add(team)
        MapExt entity = new MapExt(model).tap { put('code', 'P1'); put('teams', teams) }
        doNothing().when(settings).load(any(MapExt.class), anyBoolean())

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        verify(settings, never()).load(any(MapExt.class), anyBoolean())
    }

    @Test
    void lazyLoadIsSkippedWhenTheValueHasNoLoadedState() {
        DslObject model = nestedSubModel()
        DslObject teamMeta = arrayItem(model, 'teams')
        DslObject settingsMeta = objectMeta(teamMeta, 'settings')
        MapExt settings = spy(new MapExt(settingsMeta).tap { put('detail', 'd') })
        doReturn(null).when(settings).getLoaded()
        MapExt team = new MapExt(teamMeta).tap { put('teamId', 'T1'); put('settings', settings) }
        ListExt<MapExt> teams = new ListExt<MapExt>(arrayMeta(model, 'teams'))
        teams.add(team)
        MapExt entity = new MapExt(model).tap { put('code', 'P1'); put('teams', teams) }
        doNothing().when(settings).load(any(MapExt.class), anyBoolean())

        new DbGenericLazyLoader(model).apply((TransactionContext) null, entity, entity)

        verify(settings, never()).load(any(MapExt.class), anyBoolean())
    }

    @Test
    void lazyLoadIsSkippedWithoutASubCollectionParent() {
        DslObject model = nestedSubModel()
        DslObject teamMeta = arrayItem(model, 'teams')
        DslObject settingsMeta = objectMeta(teamMeta, 'settings')
        MapExt settings = spy(new MapExt(settingsMeta).tap { put('detail', 'd') })
        MapExt root = new MapExt(model)
        ListExt<MapExt> teams = new ListExt<MapExt>(arrayMeta(model, 'teams'))
        CoreRuleContext ctx = new CoreRuleContext()
        ctx.push(root, null, model, '$')
        ctx.push(teams, null, arrayMeta(model, 'teams'), 'teams')
        ctx.push(settings, null, settingsMeta, '[0]')
        doNothing().when(settings).load(any(MapExt.class), anyBoolean())

        Object result = new DbGenericLazyLoader(model).getClosure().apply(ctx)

        assertNull(result)
        verify(settings, never()).load(any(MapExt.class), anyBoolean())
    }

    @Test
    void closureIgnoresNonMapExtValueAndNullMetadata() {
        DslObject model = nestedSubModel()
        DslObject teamMeta = arrayItem(model, 'teams')
        DslObject settingsMeta = objectMeta(teamMeta, 'settings')
        Function<RuleContext, Object> closure = new DbGenericLazyLoader(model).getClosure()

        CoreRuleContext scalarCtx = new CoreRuleContext()
        scalarCtx.push('scalar', null, settingsMeta, 'value')
        assertNull(closure.apply(scalarCtx))

        CoreRuleContext nullMetaCtx = new CoreRuleContext()
        nullMetaCtx.push(new MapExt(settingsMeta), null, null, 'value')
        assertNull(closure.apply(nullMetaCtx))
    }

    @Test
    void closureAcceptsOneOfMetadata() {
        DslOneOf oneOf = (DslOneOf) object([
                node: oneOf([
                        object([kind: string().oneOfId(['a']).required()]),
                ]),
        ]).json(false).build().selectOne('node')
        Function<RuleContext, Object> closure = new DbGenericLazyLoader(
                object([code: string().entityId()]).json(false).build()).getClosure()
        CoreRuleContext ctx = new CoreRuleContext()
        ctx.push(new MapExt(null), null, oneOf, 'node')

        assertNull(closure.apply(ctx))
    }

    // =====================================================================
    // fixtures
    // =====================================================================

    private static DslObject simpleModel() {
        return object([
                code   : string().entityId(),
                name   : string(),
                details: object([
                        id  : string().itemId(),
                        note: string(),
                ]),
                tags   : array(string()),
        ]).json(false).build()
    }

    private static DslObject nestedSubModel() {
        return object([
                code : string().entityId(),
                name : string(),
                teams: array(object([
                        teamId    : string().itemId(),
                        name      : string(),
                        projectRef: string().parentRef(),
                        settings  : object([
                                detail : string(),
                                teamRef: string().parentRef(),
                                seats  : array(object([
                                        seatId: string().itemId(),
                                        row   : string().parentRef(),
                                        label : string(),
                                ]).sub(collection('seatSub'))),
                        ]),
                ]).sub(collection('teamSub'))),
        ]).json(false).build()
    }

    private static DslObject objectMeta(DslObject parent, String property) {
        return ((DslObject) parent.selectOne(property)).asObject()
    }

    private static DslArray arrayMeta(DslObject parent, String property) {
        return ((DslArray) parent.selectOne(property)).asArray()
    }

    private static DslObject arrayItem(DslObject parent, String property) {
        return arrayMeta(parent, property).items.asObject()
    }
}
