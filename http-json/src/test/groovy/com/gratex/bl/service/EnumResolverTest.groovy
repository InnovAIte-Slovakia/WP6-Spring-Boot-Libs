// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.service

import com.gratex.bl.application.ApplicationEnvironment.SchemaEnumMode
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.TypedEnumCache
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumCacheRepository
import com.gratex.bl.meta.MapObject
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.EnumResolver.EnumResolverValue
import com.gratex.bl.service.EnumResolver.ValidOnResult
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.junit.jupiter.api.Test
import org.mockito.InOrder
import org.mockito.invocation.InvocationOnMock
import org.mockito.stubbing.Answer

import java.time.LocalDate
import java.time.temporal.Temporal
import java.util.concurrent.Callable
import java.util.function.Function

import static com.gratex.bl.dsl.DslFactory.*
import static org.junit.jupiter.api.Assertions.*
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.Mockito.*

/**
 * Characterization (pinning) tests for {@link EnumResolver}, written as the safety net for the
 * Groovy-to-Java rewrite of the class.
 *
 * Every test pins the OBSERVED contract of the current implementation. QUIRK-marked tests document
 * non-obvious but established behaviors that must survive the rewrite unchanged; they are not bug
 * claims and may only change together with a deliberate production behavior change.
 *
 * Organised in member order. Collaborators are mocked with Mockito, matching the style of the
 * existing pinning suites in this repository. The recursive
 * {@code applyRecord} path is pinned through a real {@code ObjectTraverse} run over a minimal
 * nested model, including the {@code ListExt} item conversion and the nested-array property-name
 * truncation.
 */
@CompileStatic
class EnumResolverTest {

    // =====================================================================
    // constructor and pending-resolution state
    // =====================================================================

    @Test
    void constructorStoresSchemaModeAndTransactionContext() {
        TransactionContext tctx = mock(TransactionContext)

        EnumResolver resolver = new EnumResolver(SchemaEnumMode.object, tctx)

        assertSame(SchemaEnumMode.object, resolver.schemaEnumMode)
        assertSame(tctx, resolver.transactionContext)
    }

    @Test
    void newResolverStartsWithNoPendingResolution() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertTrue(resolver.toResolve.isEmpty())
    }

    // =====================================================================
    // initResolveData
    // =====================================================================

    @Test
    void initResolveDataCreatesAndStoresMissingList() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        List<EnumResolverValue> data = resolver.initResolveData('country')

        assertNotNull(data)
        assertTrue(data.isEmpty())
        assertSame(data, resolver.toResolve.get('country'))
    }

    @Test
    void initResolveDataReturnsTheSameListForARepeatedName() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        List<EnumResolverValue> first = resolver.initResolveData('country')
        first.add(EnumResolverValue.builder().build())

        List<EnumResolverValue> second = resolver.initResolveData('country')

        assertSame(first, second)
        assertEquals(1, second.size())
    }

    @Test
    void initResolveDataKeepsNamesIndependent() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        List<EnumResolverValue> first = resolver.initResolveData('country')
        first.add(EnumResolverValue.builder().build())
        List<EnumResolverValue> second = resolver.initResolveData('team')

        assertNotSame(first, second)
        assertTrue(second.isEmpty())
        assertEquals(2, resolver.toResolve.size())
    }

    // =====================================================================
    // partialResolveId
    // =====================================================================

    @Test
    void partialResolveIdReturnsCurrentValueWhenRepositoryHasNoSelectEntity() {
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        DslReference ref = new DslReference()
        ref.repository = mock(EntityRepository)

        Object id = newResolver(SchemaEnumMode.object).partialResolveId(ctx, ref)

        assertEquals('CZ', id)
    }

    @Test
    void partialResolveIdIsNullWhenSelectEntityIsConfigured() {
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        DslReference ref = new DslReference()
        ref.repository = mock(EntityRepository)
        ref.selectEntity = selectEntityFunction()

        Object id = newResolver(SchemaEnumMode.object).partialResolveId(ctx, ref)

        assertNull(id)
    }

    @Test
    void partialResolveIdIsNullWithoutRepository() {
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        DslReference ref = new DslReference()

        Object id = newResolver(SchemaEnumMode.object).partialResolveId(ctx, ref)

        assertNull(id)
    }

    // =====================================================================
    // partialResolveValidOn
    // =====================================================================

    @Test
    void partialResolveValidOnDelegatesToContextWhenValidOnIsConfigured() {
        RuleContext ctx = mock(RuleContext)
        LocalDate validOn = LocalDate.of(2024, 1, 15)
        doReturn(validOn).when(ctx).safeCallValidOn(any())
        DslReference ref = new DslReference()
        ref.validOn = { RuleContext ignored -> validOn } as Function<RuleContext, Temporal>

        Temporal result = newResolver(SchemaEnumMode.object).partialResolveValidOn(ctx, ref)

        assertSame(validOn, result)
        verify(ctx).safeCallValidOn(eq(ref))
    }

    @Test
    void partialResolveValidOnIsNullAndDoesNotCallContextWithoutValidOn() {
        RuleContext ctx = mock(RuleContext)
        DslReference ref = new DslReference()

        Temporal result = newResolver(SchemaEnumMode.object).partialResolveValidOn(ctx, ref)

        assertNull(result)
        verify(ctx, never()).safeCallValidOn(any())
    }

    // =====================================================================
    // partialResolveEntity
    // =====================================================================

    @Test
    void partialResolveEntityUsesSelectEntityWhenConfigured() {
        RuleContext ctx = mock(RuleContext)
        MapExt selected = new MapExt(null)
        doReturn(selected).when(ctx).safeCallSelectEntity(any())
        DslReference ref = new DslReference()
        ref.selectEntity = selectEntityFunction()

        MapExt result = newResolver(SchemaEnumMode.object).partialResolveEntity(ctx, ref)

        assertSame(selected, result)
        verify(ctx).safeCallSelectEntity(eq(ref))
    }

    @Test
    void partialResolveEntityFallsBackToDataLookup() {
        RuleContext ctx = mock(RuleContext)
        doReturn('A').when(ctx).getValue()
        DslReference ref = new DslReference().data([['code': 'A', 'name': 'Alpha']] as List<Map>)

        MapExt result = newResolver(SchemaEnumMode.object).partialResolveEntity(ctx, ref)

        assertNotNull(result)
        assertEquals('A', result.get('code'))
        assertEquals('Alpha', result.get('name'))
        verify(ctx, never()).safeCallSelectEntity(any())
    }

    @Test
    void partialResolveEntityReturnsNullWhenDataHasNoMatch() {
        RuleContext ctx = mock(RuleContext)
        doReturn('missing').when(ctx).getValue()
        DslReference ref = new DslReference().data([['code': 'A', 'name': 'Alpha']] as List<Map>)

        MapExt result = newResolver(SchemaEnumMode.object).partialResolveEntity(ctx, ref)

        assertNull(result)
    }

    @Test
    void partialResolveEntityPrefersSelectEntityOverData() {
        RuleContext ctx = mock(RuleContext)
        MapExt selected = new MapExt(null)
        doReturn(selected).when(ctx).safeCallSelectEntity(any())
        DslReference ref = new DslReference().data([['code': 'A', 'name': 'Alpha']] as List<Map>)
        ref.selectEntity = selectEntityFunction()

        MapExt result = newResolver(SchemaEnumMode.object).partialResolveEntity(ctx, ref)

        assertSame(selected, result)
    }

    @Test
    void partialResolveEntityIsNullWithoutSelectEntityOrData() {
        RuleContext ctx = mock(RuleContext)
        DslReference ref = new DslReference()

        MapExt result = newResolver(SchemaEnumMode.object).partialResolveEntity(ctx, ref)

        assertNull(result)
    }

    // =====================================================================
    // resolveEnum
    // =====================================================================

    @Test
    void resolveEnumIgnoresNonPropertyMetadata() {
        RuleContext ctx = mock(RuleContext)
        doReturn(new DslObject()).when(ctx).getMeta()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        assertTrue(resolver.toResolve.isEmpty())
    }

    @Test
    void resolveEnumIgnoresPropertyWithoutReference() {
        RuleContext ctx = mock(RuleContext)
        doReturn(string()).when(ctx).getMeta()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        assertTrue(resolver.toResolve.isEmpty())
    }

    /**
     * QUIRK: when a reference is marked {@code overrideResolve} without an explicit resolve list,
     * the first {@code resolvedProperties} read returns null while caching an empty map, so the
     * resolver silently records nothing for this reference.
     */
    @Test
    void resolveEnumSkipsWhenResolvedPropertiesAreUnavailable() {
        RuleContext ctx = mock(RuleContext)
        DslReference ref = new DslReference(overrideResolve: true)
        doReturn(string().ref(ref)).when(ctx).getMeta()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        assertTrue(resolver.toResolve.isEmpty())
    }

    @Test
    void resolveEnumAddsScalarValueUnderMapParent() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        doReturn(meta).when(ctx).getMeta()
        doReturn(parent).when(ctx).getParent()
        doReturn('country').when(ctx).getName()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('countryRepo')
        assertEquals(1, values.size())
        EnumResolverValue value = values.first()
        assertFalse(value.isArray())
        assertEquals('CZ', value.entityId)
        assertNull(value.validOn)
        assertNull(value.refEntity)
        assertSame(parent, value.parent)
        assertEquals('country', value.parentProperty)
        assertSame(meta, value.meta)
        assertNull(value.entityIdList)
        assertNull(value.refEntityList)
    }

    @Test
    void resolveEnumSkipsMapValueUnderMapParent() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        RuleContext ctx = mock(RuleContext)
        doReturn(new MapExt(null)).when(ctx).getValue()
        doReturn(meta).when(ctx).getMeta()
        doReturn(parent).when(ctx).getParent()
        doReturn('country').when(ctx).getName()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('countryRepo')
        assertNotNull(values)
        assertTrue(values.isEmpty())
    }

    @Test
    void resolveEnumCollectsEntityIdsForScalarArray() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt holder = new MapExt(objectModel([countries: array(string())]))
        List<String> parentList = ['CZ', 'SK']
        Object[] current = ['CZ']
        RuleContext ctx = mock(RuleContext)
        doAnswer({ InvocationOnMock ignored -> current[0] } as Answer).when(ctx).getValue()
        doAnswer({ InvocationOnMock invocation ->
            current[0] = invocation.getArgument(0)
            return null
        } as Answer).when(ctx).setValue(any())
        doReturn(meta).when(ctx).getMeta()
        doReturn(parentList).when(ctx).getParent()
        doReturn(holder).when(ctx).parent(2)
        doReturn('countries').when(ctx).name(1)
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('countryRepo')
        assertEquals(1, values.size())
        EnumResolverValue value = values.first()
        assertTrue(value.isArray())
        assertEquals(['CZ', 'SK'], value.entityIdList)
        assertNull(value.refEntityList)
        assertNull(value.entityId)
        assertSame(holder, value.parent)
        assertEquals('countries', value.parentProperty)
        assertEquals('CZ', current[0])
        verify(ctx, times(3)).setValue(any())
    }

    @Test
    void resolveEnumSkipsArrayWhenValueIsNotFirstItem() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt holder = new MapExt(objectModel([countries: array(string())]))
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        doReturn(meta).when(ctx).getMeta()
        doReturn(['SK', 'CZ']).when(ctx).getParent()
        doReturn(holder).when(ctx).parent(2)
        doReturn('countries').when(ctx).name(1)
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('countryRepo')
        assertNotNull(values)
        assertTrue(values.isEmpty())
        verify(ctx, never()).setValue(any())
    }

    @Test
    void resolveEnumCollectsRefEntitiesForArray() {
        DslObject refModel = objectModel([code: string().entityId(), name: string()])
        DslReference ref = referenceOf([name: string()])
        ref.selectEntity = selectEntityFunction()
        DslProperty meta = string().ref(ref)
        MapExt holder = new MapExt(objectModel([countries: array(string())]))
        List<String> parentList = ['CZ', 'SK']
        Object[] current = ['CZ']
        RuleContext ctx = mock(RuleContext)
        doAnswer({ InvocationOnMock ignored -> current[0] } as Answer).when(ctx).getValue()
        doAnswer({ InvocationOnMock invocation ->
            current[0] = invocation.getArgument(0)
            return null
        } as Answer).when(ctx).setValue(any())
        doAnswer({ InvocationOnMock ignored ->
            MapExt selected = new MapExt(refModel)
            selected.put('code', current[0])
            return selected
        } as Answer).when(ctx).safeCallSelectEntity(any())
        doReturn(meta).when(ctx).getMeta()
        doReturn(parentList).when(ctx).getParent()
        doReturn(holder).when(ctx).parent(2)
        doReturn('countries').when(ctx).name(1)
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('data')
        assertEquals(1, values.size())
        EnumResolverValue value = values.first()
        assertTrue(value.isArray())
        assertNull(value.entityIdList)
        assertEquals(['CZ', 'SK'], value.refEntityList*.get('code'))
        assertEquals('CZ', current[0])
    }

    @Test
    void resolveEnumCollectsArrayWithoutIdsOrRefEntities() {
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt holder = new MapExt(objectModel([countries: array(string())]))
        List<String> parentList = ['CZ']
        Object[] current = ['CZ']
        RuleContext ctx = mock(RuleContext)
        doAnswer({ InvocationOnMock ignored -> current[0] } as Answer).when(ctx).getValue()
        doAnswer({ InvocationOnMock invocation ->
            current[0] = invocation.getArgument(0)
            return null
        } as Answer).when(ctx).setValue(any())
        doReturn(meta).when(ctx).getMeta()
        doReturn(parentList).when(ctx).getParent()
        doReturn(holder).when(ctx).parent(2)
        doReturn('countries').when(ctx).name(1)
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('data')
        assertEquals(1, values.size())
        EnumResolverValue value = values.first()
        assertTrue(value.isArray())
        assertNull(value.entityIdList)
        assertNull(value.refEntityList)
        assertEquals('CZ', current[0])
    }

    @Test
    void resolveEnumStoresNoValuesForUnsupportedParent() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        doReturn(meta).when(ctx).getMeta()
        doReturn('not-a-parent').when(ctx).getParent()
        doReturn('country').when(ctx).getName()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        resolver.resolveEnum(ctx)

        List<EnumResolverValue> values = resolver.toResolve.get('countryRepo')
        assertNotNull(values)
        assertTrue(values.isEmpty())
    }

    @Test
    void resolveEnumThrowsForEmptyListParent() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('countryRepo').when(repo).getBeanName()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        RuleContext ctx = mock(RuleContext)
        doReturn('CZ').when(ctx).getValue()
        doReturn(meta).when(ctx).getMeta()
        doReturn([]).when(ctx).getParent()
        doReturn('country').when(ctx).getName()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertThrows(NoSuchElementException) {
            resolver.resolveEnum(ctx)
        }
        assertNotNull(resolver.toResolve.get('countryRepo'))
    }

    // =====================================================================
    // withEnumResolverInProgress
    // =====================================================================

    @Test
    void withEnumResolverInProgressReturnsClosureResultAndResetsFlag() {
        TransactionContext tctx = mock(TransactionContext)
        Callable<Object> closure = { -> 'result' } as Callable<Object>

        Object result = newResolver(SchemaEnumMode.object).withEnumResolverInProgress(tctx, closure)

        assertEquals('result', result)
        InOrder order = inOrder(tctx)
        order.verify(tctx).set('enumResolverInProgress', true)
        order.verify(tctx).set('enumResolverInProgress', false)
    }

    @Test
    void withEnumResolverInProgressResetsFlagWhenClosureThrows() {
        TransactionContext tctx = mock(TransactionContext)
        RuntimeException failure = new IllegalStateException('boom')
        Callable<Object> closure = { -> throw failure } as Callable<Object>

        RuntimeException thrown = assertThrows(IllegalStateException) {
            newResolver(SchemaEnumMode.object).withEnumResolverInProgress(tctx, closure)
        }

        assertSame(failure, thrown)
        verify(tctx).set('enumResolverInProgress', false)
    }

    // =====================================================================
    // addToValidOnSet
    // =====================================================================

    @Test
    void addToValidOnSetCreatesResultAndAddsTheEntityId() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        Map<Temporal, Map<DslReference, ValidOnResult>> validOnSet = [:]
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        DslReference ref = new DslReference()

        resolver.addToValidOnSet(validOnSet, validOn, ref, 'A')

        Map<DslReference, ValidOnResult> byRef = validOnSet.get(validOn)
        assertEquals(1, byRef.size())
        assertSame(ref, byRef.keySet().first())
        assertEquals(['A'] as Set, byRef.get(ref).ids)
    }

    @Test
    void addToValidOnSetGroupsIdsByValidOnDate() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        Map<Temporal, Map<DslReference, ValidOnResult>> validOnSet = [:]
        LocalDate firstDate = LocalDate.of(2024, 1, 1)
        LocalDate secondDate = LocalDate.of(2024, 2, 1)
        DslReference ref = new DslReference()

        resolver.addToValidOnSet(validOnSet, firstDate, ref, 'A')
        resolver.addToValidOnSet(validOnSet, secondDate, ref, 'B')

        assertEquals(2, validOnSet.size())
        assertEquals(['A'] as Set, validOnSet.get(firstDate).get(ref).ids)
        assertEquals(['B'] as Set, validOnSet.get(secondDate).get(ref).ids)
    }

    @Test
    void addToValidOnSetReusesResultForTheSameFilterIdentity() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        Map<Temporal, Map<DslReference, ValidOnResult>> validOnSet = [:]
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        Function<Temporal, Bson> filter = { Temporal ignored -> null } as Function<Temporal, Bson>
        DslReference first = new DslReference()
        first.filterByValidOn = filter
        DslReference second = new DslReference()
        second.filterByValidOn = filter

        resolver.addToValidOnSet(validOnSet, validOn, first, 'A')
        resolver.addToValidOnSet(validOnSet, validOn, second, 'B')

        Map<DslReference, ValidOnResult> byRef = validOnSet.get(validOn)
        assertEquals(1, byRef.size())
        assertSame(first, byRef.keySet().first())
        assertEquals(['A', 'B'] as Set, byRef.get(first).ids)
    }

    @Test
    void addToValidOnSetKeepsSeparateResultsForDifferentFilters() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        Map<Temporal, Map<DslReference, ValidOnResult>> validOnSet = [:]
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        DslReference first = new DslReference()
        first.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>
        DslReference second = new DslReference()
        second.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>

        resolver.addToValidOnSet(validOnSet, validOn, first, 'A')
        resolver.addToValidOnSet(validOnSet, validOn, second, 'B')

        Map<DslReference, ValidOnResult> byRef = validOnSet.get(validOn)
        assertEquals(2, byRef.size())
        assertEquals(['A'] as Set, byRef.get(first).ids)
        assertEquals(['B'] as Set, byRef.get(second).ids)
    }

    // =====================================================================
    // isRecursiveProp
    // =====================================================================

    @Test
    void isRecursivePropIsTrueForReferenceProperty() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertTrue(resolver.isRecursiveProp(string().ref(new DslReference())))
    }

    @Test
    void isRecursivePropIsFalseForScalarPropertyWithoutReference() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertFalse(resolver.isRecursiveProp(string()))
    }

    @Test
    void isRecursivePropOfAnArrayDelegatesToItsItemModel() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertTrue(resolver.isRecursiveProp(array(string().ref(new DslReference()))))
        assertFalse(resolver.isRecursiveProp(array(string())))
        assertTrue(resolver.isRecursiveProp(array(array(string().ref(new DslReference())))))
        assertTrue(resolver.isRecursiveProp(array(objectModel([code: string()]))))
    }

    @Test
    void isRecursivePropIsTrueForObjectAndFalseForOneOfOrNull() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)

        assertTrue(resolver.isRecursiveProp(objectModel([code: string()])))
        assertFalse(resolver.isRecursiveProp(new DslOneOf()))
        assertFalse(resolver.isRecursiveProp(null))
    }

    // =====================================================================
    // apply
    // =====================================================================

    @Test
    void applyDoesNothingWhenNothingIsPending() {
        TransactionContext tctx = mock(TransactionContext)
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.object, tctx)

        resolver.apply()

        verifyNoInteractions(tctx)
    }

    @Test
    void applySkipsEmptyResolutionGroup() {
        TransactionContext tctx = mock(TransactionContext)
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.object, tctx)
        resolver.toResolve.put('group', [])

        resolver.apply()

        verifyNoInteractions(tctx)
    }

    @Test
    void applyAppliesPreResolvedRecordInUnderscoreMode() {
        TransactionContext tctx = mock(TransactionContext)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        MapExt record = new MapExt(null)
        record.put('code', 'A')
        record.put('name', 'Alpha')
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .refEntity(record)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, tctx)
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertEquals('Alpha', parent.get('country_name'))
        InOrder order = inOrder(tctx)
        order.verify(tctx).set('enumResolverInProgress', true)
        order.verify(tctx).set('enumResolverInProgress', false)
    }

    @Test
    void applyProcessesPreResolvedArrayInUnderscoreMode() {
        TransactionContext tctx = mock(TransactionContext)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        MapExt first = new MapExt(null)
        first.put('code', 'A')
        first.put('name', 'Alpha')
        MapExt second = new MapExt(null)
        second.put('code', 'B')
        second.put('name', 'Beta')
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .refEntityList([first, second])
                .parent(parent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, tctx)
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertEquals(['Alpha', 'Beta'], parent.get('items_name'))
    }

    @Test
    void applyResolvesSingleIdThroughEnumCache() {
        EnumCacheRepository repo = mock(EnumCacheRepository)
        TypedEnumCache<MapExt> cache = mock(TypedEnumCache)
        doReturn(cache).when(repo).cache()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .entityId('A')
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt record = new MapExt(null)
        record.put('code', 'A')
        record.put('name', 'Alpha')
        doReturn(record).when(cache).find(any(EnumSet), eq('A'))

        resolver.apply()

        assertEquals('Alpha', parent.get('country_name'))
        verify(cache).find(any(EnumSet), eq('A'))
    }

    @Test
    void applyResolvesIdListThroughEnumCache() {
        EnumCacheRepository repo = mock(EnumCacheRepository)
        TypedEnumCache<MapExt> cache = mock(TypedEnumCache)
        doReturn(cache).when(repo).cache()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .entityIdList(['A', 'B'] as List<Object>)
                .parent(parent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt first = new MapExt(null)
        first.put('name', 'Alpha')
        MapExt second = new MapExt(null)
        second.put('name', 'Beta')
        doReturn(['A': first, 'B': second] as Map<Object, MapExt>)
                .when(cache).get(any(EnumSet), any(Set))

        resolver.apply()

        assertEquals(['Alpha', 'Beta'], parent.get('items_name'))
    }

    @Test
    void applySkipsCacheLookupWithoutId() {
        EnumCacheRepository repo = mock(EnumCacheRepository)
        TypedEnumCache<MapExt> cache = mock(TypedEnumCache)
        doReturn(cache).when(repo).cache()
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertTrue(parent.isEmpty())
        verify(cache, never()).find(any(EnumSet), any())
    }

    @Test
    void applySkipsCachedArrayWithoutIds() {
        EnumCacheRepository repo = mock(EnumCacheRepository)
        TypedEnumCache<MapExt> cache = mock(TypedEnumCache)
        DslReference ref = referenceOf([name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .parent(parent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertTrue(parent.isEmpty())
        verify(cache, never()).get(any(EnumSet), any(Set))
    }

    @Test
    void applyFetchesSingleIdFromRepositoryWhenCacheIsNotUsed() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('code').when(repo).entityIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .entityId('A')
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt record = new MapExt(ref.model)
        record.put('_id', 'database-id')
        record.put('code', 'A')
        record.put('name', 'Alpha')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([record]).when(finder).toArray()
        doReturn('A').when(repo).entityId(record)

        resolver.apply()

        assertFalse(record.containsKey('_id'))
        assertEquals('Alpha', parent.get('country_name'))
        verify(finder).validityFilter(false)
    }

    @Test
    void applyUsesSubMapForIdListFromRepository() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('code').when(repo).entityIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .entityIdList(['A', 'B'] as List<Object>)
                .parent(parent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt first = new MapExt(ref.model)
        first.put('code', 'A')
        first.put('name', 'Alpha')
        MapExt second = new MapExt(ref.model)
        second.put('code', 'B')
        second.put('name', 'Beta')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([first, second]).when(finder).toArray()
        doReturn('A').when(repo).entityId(first)
        doReturn('B').when(repo).entityId(second)

        resolver.apply()

        assertEquals(['Alpha', 'Beta'], parent.get('items_name'))
    }

    @Test
    void applySkipsRepositoryLookupWithoutIdsOrValidOn() {
        EntityRepository repo = mock(EntityRepository)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertTrue(parent.isEmpty())
        verify(repo, never()).findByEntityIds(any())
    }

    /**
     * QUIRK: a reference with {@code overrideResolve} and no explicit resolve list returns null
     * from the first {@code resolvedProperties} read (caching an empty map), so the projection
     * loop skips the resolved-property branch for that call.
     */
    @Test
    void applySkipsProjectionWhenResolvedPropertiesAreUnavailable() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('code').when(repo).entityIdField()
        DslReference ref = new DslReference(overrideResolve: true)
        ref.repository = repo
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])

        resolver.apply()

        assertTrue(parent.isEmpty())
        verify(repo, never()).findByEntityIds(any())
    }

    @Test
    void applySkipsRepositoryArrayWithoutEntityIdList() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('code').when(repo).entityIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt plainParent = new MapExt(objectModel([country: string()]))
        MapExt arrayParent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue plain = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('B')
                .parent(plainParent)
                .parentProperty('country')
                .build()
        EnumResolverValue array = EnumResolverValue.builder()
                .isArray(true)
                .meta(string().ref(ref))
                .parent(arrayParent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [plain, array])
        MapExt record = recordOf(ref.model, 'B', 'Beta')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([record]).when(finder).toArray()
        doReturn('B').when(repo).entityId(record)

        resolver.apply()

        assertEquals('Beta', plainParent.get('country_name'))
        assertTrue(arrayParent.isEmpty())
    }

    @Test
    void applyResolvesValidOnThroughVersionedRepository() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .entityId('A')
                .validOn(validOn)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt record = new MapExt(ref.model)
        record.put('code', 'A')
        record.put('name', 'Alpha')
        doReturn(['A': record] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', parent.get('country_name'))
        verify(repo).findEntityByGroupId(any(Collection), eq(validOn), eq(ref), any(Bson))
    }

    @Test
    void applySkipsValidOnResultWhenNoRecordsAreReturned() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .entityId('A')
                .validOn(validOn)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        doReturn([:] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertTrue(parent.isEmpty())
    }

    @Test
    void applyResolvesValidOnArrayThroughVersionedRepository() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .entityIdList(['A', 'B'] as List<Object>)
                .validOn(validOn)
                .parent(parent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt first = recordOf(ref.model, 'A', 'Alpha')
        MapExt second = recordOf(ref.model, 'B', 'Beta')
        doReturn(['A': first, 'B': second] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals(['Alpha', 'Beta'], parent.get('items_name'))
        verify(repo).findEntityByGroupId(eq(['A', 'B'] as Set<Object>), eq(validOn), eq(ref), any(Bson))
    }

    @Test
    void applyMatchesValidOnResultForTheSecondFilter() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference firstRef = referenceOf([name: string()], [code: string().entityId(), name: string()])
        firstRef.repository = repo
        firstRef.entityIdField = 'code'
        firstRef.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>
        DslReference secondRef = referenceOf([name: string()], [code: string().entityId(), name: string()])
        secondRef.repository = repo
        secondRef.entityIdField = 'code'
        secondRef.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>
        MapExt firstParent = new MapExt(objectModel([country: string()]))
        MapExt secondParent = new MapExt(objectModel([team: string()]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue first = EnumResolverValue.builder()
                .meta(string().ref(firstRef))
                .entityId('A')
                .validOn(validOn)
                .parent(firstParent)
                .parentProperty('country')
                .build()
        EnumResolverValue second = EnumResolverValue.builder()
                .meta(string().ref(secondRef))
                .entityId('B')
                .validOn(validOn)
                .parent(secondParent)
                .parentProperty('team')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [first, second])
        MapExt firstRecord = recordOf(firstRef.model, 'A', 'Alpha')
        MapExt secondRecord = recordOf(secondRef.model, 'B', 'Beta')
        doReturn(['A': firstRecord, 'B': secondRecord] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', firstParent.get('country_name'))
        assertEquals('Beta', secondParent.get('team_name'))
    }

    @Test
    void applyMixesIdLookupAndValidOnLookupInOneGroup() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt datedParent = new MapExt(objectModel([country: string()]))
        MapExt plainParent = new MapExt(objectModel([team: string()]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue dated = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('A')
                .validOn(validOn)
                .parent(datedParent)
                .parentProperty('country')
                .build()
        EnumResolverValue plain = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('B')
                .parent(plainParent)
                .parentProperty('team')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [dated, plain])
        MapExt datedRecord = recordOf(ref.model, 'A', 'Alpha')
        MapExt plainRecord = recordOf(ref.model, 'B', 'Beta')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([plainRecord]).when(finder).toArray()
        doReturn('B').when(repo).entityId(plainRecord)
        doReturn(['A': datedRecord] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', datedParent.get('country_name'))
        assertEquals('Beta', plainParent.get('team_name'))
        verify(repo).findByEntityIds(any())
        verify(repo).findEntityByGroupId(any(Collection), eq(validOn), eq(ref), any(Bson))
    }

    @Test
    void applyBypassesCacheForVersionedCacheRepository() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository,
                withSettings().extraInterfaces(EnumCacheRepository))
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('A')
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([record]).when(finder).toArray()
        doReturn('A').when(repo).entityId(record)

        resolver.apply()

        assertEquals('Alpha', parent.get('country_name'))
    }

    @Test
    void applySkipsRepositoryEntryWithoutEntityId() {
        EntityRepository repo = mock(EntityRepository)
        doReturn('code').when(repo).entityIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt idParent = new MapExt(objectModel([country: string()]))
        MapExt emptyParent = new MapExt(objectModel([team: string()]))
        EnumResolverValue withId = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('B')
                .parent(idParent)
                .parentProperty('country')
                .build()
        EnumResolverValue withoutId = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .parent(emptyParent)
                .parentProperty('team')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [withId, withoutId])
        MapExt record = recordOf(ref.model, 'B', 'Beta')
        EntityFinder finder = mock(EntityFinder)
        doReturn(finder).when(repo).findByEntityIds(any())
        doReturn(finder).when(finder).projection(any())
        doReturn(finder).when(finder).validityFilter(false)
        doReturn([record]).when(finder).toArray()
        doReturn('B').when(repo).entityId(record)

        resolver.apply()

        assertEquals('Beta', idParent.get('country_name'))
        assertTrue(emptyParent.isEmpty())
    }

    @Test
    void applySkipsValidOnResultWithoutEntityId() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt parent = new MapExt(objectModel([country: string()]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .validOn(validOn)
                .parent(parent)
                .parentProperty('country')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [value])
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        doReturn(['X': record] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertTrue(parent.isEmpty())
        verify(repo).findEntityByGroupId(any(Collection), eq(validOn), any(DslReference), any(Bson))
    }

    @Test
    void applyFinishesValidOnLoopWithoutMatchForAnUnregisteredFilter() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference registeredRef = referenceOf([name: string()], [code: string().entityId(), name: string()])
        registeredRef.repository = repo
        registeredRef.entityIdField = 'code'
        registeredRef.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>
        DslReference unregisteredRef = referenceOf([name: string()], [code: string().entityId(), name: string()])
        unregisteredRef.repository = repo
        unregisteredRef.entityIdField = 'code'
        unregisteredRef.filterByValidOn = { Temporal ignored -> null } as Function<Temporal, Bson>
        MapExt plainParent = new MapExt(objectModel([country: string()]))
        MapExt arrayParent = new MapExt(objectModel([items: array(string())]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue plain = EnumResolverValue.builder()
                .meta(string().ref(registeredRef))
                .entityId('A')
                .validOn(validOn)
                .parent(plainParent)
                .parentProperty('country')
                .build()
        EnumResolverValue array = EnumResolverValue.builder()
                .isArray(true)
                .meta(string().ref(unregisteredRef))
                .validOn(validOn)
                .parent(arrayParent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [plain, array])
        MapExt record = recordOf(registeredRef.model, 'A', 'Alpha')
        doReturn(['A': record] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', plainParent.get('country_name'))
        assertTrue(arrayParent.isEmpty())
    }

    @Test
    void applySkipsValidOnResultForAnUnregisteredDate() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt plainParent = new MapExt(objectModel([country: string()]))
        MapExt arrayParent = new MapExt(objectModel([items: array(string())]))
        LocalDate registeredDate = LocalDate.of(2024, 1, 1)
        LocalDate unregisteredDate = LocalDate.of(2024, 6, 1)
        EnumResolverValue plain = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('A')
                .validOn(registeredDate)
                .parent(plainParent)
                .parentProperty('country')
                .build()
        EnumResolverValue array = EnumResolverValue.builder()
                .isArray(true)
                .meta(string().ref(ref))
                .validOn(unregisteredDate)
                .parent(arrayParent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [plain, array])
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        doReturn(['A': record] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', plainParent.get('country_name'))
        assertTrue(arrayParent.isEmpty())
    }

    @Test
    void applySkipsValidOnArrayWithoutEntityIdList() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('code').when(repo).entityIdField()
        doReturn('groupId').when(repo).versionGroupIdField()
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        MapExt plainParent = new MapExt(objectModel([country: string()]))
        MapExt arrayParent = new MapExt(objectModel([items: array(string())]))
        LocalDate validOn = LocalDate.of(2024, 1, 1)
        EnumResolverValue plain = EnumResolverValue.builder()
                .meta(string().ref(ref))
                .entityId('A')
                .validOn(validOn)
                .parent(plainParent)
                .parentProperty('country')
                .build()
        EnumResolverValue array = EnumResolverValue.builder()
                .isArray(true)
                .meta(string().ref(ref))
                .validOn(validOn)
                .parent(arrayParent)
                .parentProperty('items')
                .build()
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.underscore, mock(TransactionContext))
        resolver.toResolve.put('group', [plain, array])
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        doReturn(['A': record] as Map<Object, MapExt>).when(repo)
                .findEntityByGroupId(any(Collection), any(Temporal), any(DslReference), any(Bson))

        resolver.apply()

        assertEquals('Alpha', plainParent.get('country_name'))
        assertTrue(arrayParent.isEmpty())
    }

    // =====================================================================
    // applyRecord
    // =====================================================================

    @Test
    void applyRecordUnderscoreWritesPrefixedValues() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = new MapExt(null)
        record.put('name', 'Alpha')

        resolver.applyRecord(value, record)

        assertEquals('Alpha', parent.get('country_name'))
    }

    @Test
    void applyRecordUnderscoreWritesDottedNames() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf(['label.code': string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = new MapExt(null)
        MapExt label = new MapExt(null)
        label.put('code', 'L1')
        record.put('label', label)

        resolver.applyRecord(value, record)

        assertEquals('L1', parent.get('country_label_code'))
    }

    @Test
    void applyRecordUnderscoreSkipsFalsyValues() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string(), count: int32(), ratio: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = new MapExt(null)
        record.put('name', '')
        record.put('count', 0)
        record.put('ratio', Double.NaN)

        resolver.applyRecord(value, record)

        assertFalse(parent.containsKey('country_name'))
        assertFalse(parent.containsKey('country_count'))
        assertFalse(parent.containsKey('country_ratio'))
    }

    @Test
    void applyRecordUnderscoreDoesNothingWithoutRecord() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()

        resolver.applyRecord(value, null)

        assertTrue(parent.isEmpty())
    }

    @Test
    void applyRecordUnderscoreDoesNothingForEmptyRecord() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()

        resolver.applyRecord(value, new MapExt(null))

        assertTrue(parent.isEmpty())
    }

    @Test
    void applyRecordObjectWritesResolvedObject() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = recordOf(ref.model, 'A', 'Alpha')

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals([code: 'A', name: 'Alpha'] as Map, resolved)
        assertSame(ref.model, resolved.getModel())
    }

    @Test
    void applyRecordObjectUsesParentValueWhenRecordIsMissing() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        parent.put('country', 'A')
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()

        resolver.applyRecord(value, null)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals([code: 'A'] as Map, resolved)
    }

    @Test
    void applyRecordObjectUsesVersionGroupFieldWhenVersionedRecordIsMissing() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('groupId').when(repo).versionGroupIdField()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        parent.put('country', 'G-123')
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()

        resolver.applyRecord(value, null)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals([groupId: 'G-123'] as Map, resolved)
    }

    @Test
    void applyRecordObjectWritesVersionGroupForVersionedReference() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('groupId').when(repo).versionGroupIdField()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        record.put('groupId', 'G')

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals([code: 'A', groupId: 'G', name: 'Alpha'] as Map, resolved)
    }

    @Test
    void applyRecordObjectOmitsMissingVersionGroup() {
        EntityVersionedRepository repo = mock(EntityVersionedRepository)
        doReturn('groupId').when(repo).versionGroupIdField()
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.repository = repo
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = recordOf(ref.model, 'A', 'Alpha')
        record.put('groupId', null)

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals([code: 'A', name: 'Alpha'] as Map, resolved)
    }

    @Test
    void applyRecordObjectConvertsListExtItems() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslArray itemsModel = array(string())
        DslObject model = objectModel([code: string().entityId(), items: itemsModel])
        DslReference ref = new DslReference()
        ref.selectModel = model
        ref.entityIdField = 'code'
        ref.resolvedProperties = (['items': itemsModel] as Map<String, DslModelItem>)
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        DslObject itemModel = objectModel([code: string().itemId()])
        MapObject nativeItem = new MapObject(itemModel)
        nativeItem.putAll(['code': 'X'] as Map<String, Object>)
        MapExt plainItem = new MapExt(itemModel)
        plainItem.put('code', 'Y')
        ListExt<MapExt> items = new ListExt<MapExt>(itemsModel)
        items.add(nativeItem)
        items.add(plainItem)
        MapExt record = new MapExt(model)
        record.put('code', 'A')
        record.put('items', items)

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        List converted = (List) resolved.get('items')
        assertEquals(2, converted.size())
        assertFalse(converted.get(0) instanceof MapObject)
        assertNotSame(nativeItem, converted.get(0))
        assertSame(plainItem, converted.get(1))
        assertTrue(resolver.toResolve.isEmpty())
    }

    @Test
    void applyRecordObjectResolvesRecursiveModelProperties() {
        TransactionContext tctx = mock(TransactionContext)
        EnumResolver resolver = new EnumResolver(SchemaEnumMode.object, tctx)
        DslProperty note = string().ref(new DslReference())
        note.ref.resolvedProperties = (['label': string()] as Map<String, DslModelItem>)
        DslObject detailsModel = objectModel([note: note])
        DslObject auditModel = objectModel([note: string()])
        DslObject model = objectModel([code: string().entityId(), details: detailsModel, audit: auditModel])
        DslReference ref = new DslReference()
        ref.selectModel = model
        ref.entityIdField = 'code'
        ref.resolvedProperties = (['details': detailsModel, 'audit': auditModel] as Map<String, DslModelItem>)
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt details = new MapExt(detailsModel)
        details.put('note', 'x')
        MapExt audit = new MapExt(auditModel)
        audit.put('note', 'y')
        MapExt record = new MapExt(model)
        record.put('code', 'A')
        record.put('details', details)
        record.put('audit', audit)
        Map<String, List<EnumResolverValue>> before = resolver.toResolve

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        assertEquals('A', resolved.get('code'))
        MapExt resolvedDetails = (MapExt) resolved.get('details')
        assertEquals('x', resolvedDetails.get('note'))
        MapExt resolvedAudit = (MapExt) resolved.get('audit')
        assertEquals('y', resolvedAudit.get('note'))
        // the recursive traversal reaches details.note, resets the queue and runs its own pass
        assertNotSame(before, resolver.toResolve)
        assertTrue(before.isEmpty())
        assertNotNull(resolver.toResolve.get('data'))
        verify(tctx, times(1)).set('enumResolverInProgress', true)
        verify(tctx, times(1)).set('enumResolverInProgress', false)
    }

    @Test
    void applyRecordObjectTruncatesNestedArrayResolvedPropertyName() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslArray itemsModel = array(objectModel([code: string().itemId()]))
        DslObject model = objectModel([code: string().entityId(), items: itemsModel])
        DslReference ref = new DslReference()
        ref.selectModel = model
        ref.entityIdField = 'code'
        ref.resolvedProperties = (['items.#.code': string()] as Map<String, DslModelItem>)
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt item = new MapExt(itemsModel.items.asObject())
        item.put('code', 'X')
        List itemList = [item]
        MapExt record = new MapExt(model)
        record.put('code', 'A')
        record.put('items', itemList)

        resolver.applyRecord(value, record)

        MapExt resolved = (MapExt) parent.get('country')
        assertSame(itemList, resolved.get('items'))
        assertTrue(resolver.toResolve.isEmpty())
    }

    @Test
    void applyRecordDoesNothingForUnknownMode() {
        EnumResolver resolver = new EnumResolver((SchemaEnumMode) null, mock(TransactionContext))
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([country: string()]))
        EnumResolverValue value = EnumResolverValue.builder()
                .meta(meta)
                .parent(parent)
                .parentProperty('country')
                .build()
        MapExt record = new MapExt(null)
        record.put('name', 'Alpha')

        resolver.applyRecord(value, record)

        assertTrue(parent.isEmpty())
    }

    // =====================================================================
    // processEnumList
    // =====================================================================

    @Test
    void processEnumListUnderscoreCollectsValues() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string(), 'label.code': string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .parent(parent)
                .parentProperty('items')
                .build()
        Map<Object, MapExt> records = new LinkedHashMap<>()
        MapExt first = new MapExt(null)
        first.put('name', 'Alpha')
        first.put('label.code', 'L1')
        records.put('A', first)
        MapExt second = new MapExt(null)
        second.put('name', 'Beta')
        second.put('label.code', 'L2')
        records.put('B', second)

        resolver.processEnumList(records, value)

        assertEquals(['Alpha', 'Beta'], parent.get('items_name'))
        assertEquals(['L1', 'L2'], parent.get('items_label_code'))
    }

    @Test
    void processEnumListUnderscoreWritesEmptyListsForNoRecords() {
        EnumResolver resolver = newResolver(SchemaEnumMode.underscore)
        DslReference ref = referenceOf([name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .parent(parent)
                .parentProperty('items')
                .build()

        resolver.processEnumList([:] as Map<Object, MapExt>, value)

        assertEquals([], parent.get('items_name'))
    }

    @Test
    void processEnumListObjectBuildsListOfResolvedObjects() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        ref.entityIdField = 'code'
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .parent(parent)
                .parentProperty('items')
                .build()
        Map<Object, MapExt> records = new LinkedHashMap<>()
        records.put('A', recordOf(ref.model, 'A', 'Alpha'))
        records.put('B', recordOf(ref.model, 'B', 'Beta'))

        resolver.processEnumList(records, value)

        ListExt<MapExt> resolved = (ListExt<MapExt>) parent.get('items')
        assertEquals(2, resolved.size())
        assertEquals([code: 'A', name: 'Alpha'] as Map, resolved.get(0))
        assertEquals([code: 'B', name: 'Beta'] as Map, resolved.get(1))
        assertSame(parent, value.parent)
    }

    @Test
    void processEnumListObjectWritesEmptyListForNoRecords() {
        EnumResolver resolver = newResolver(SchemaEnumMode.object)
        DslReference ref = referenceOf([name: string()], [code: string().entityId(), name: string()])
        DslProperty meta = string().ref(ref)
        MapExt parent = new MapExt(objectModel([items: array(string())]))
        EnumResolverValue value = EnumResolverValue.builder()
                .isArray(true)
                .meta(meta)
                .parent(parent)
                .parentProperty('items')
                .build()

        resolver.processEnumList([:] as Map<Object, MapExt>, value)

        ListExt<MapExt> resolved = (ListExt<MapExt>) parent.get('items')
        assertTrue(resolved.isEmpty())
        assertSame(parent, value.parent)
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    // These fixtures are one-off for this suite: they build the minimal DSL models and
    // EnumResolverValue instances needed to reach a branch, and no other suite uses them.

    private static EnumResolver newResolver(SchemaEnumMode mode) {
        new EnumResolver(mode, mock(TransactionContext))
    }

    private static DslObject objectModel(Map<String, ? extends DslModelItem> properties) {
        object(properties).build()
    }

    private static DslReference referenceOf(Map<String, ? extends DslModelItem> resolvedProperties,
                                            Map<String, ? extends DslModelItem> model = null) {
        DslReference ref = new DslReference()
        if (model != null)
            ref.selectModel = objectModel(model)
        ref.resolvedProperties = new LinkedHashMap<String, DslModelItem>(resolvedProperties)
        return ref
    }

    private static Function<RuleContext, Map> selectEntityFunction() {
        { RuleContext ignored -> [:] as Map } as Function<RuleContext, Map>
    }

    private static MapExt recordOf(DslObject model, String code, String name) {
        MapExt record = new MapExt(model)
        record.put('code', code)
        record.put('name', name)
        return record
    }
}
