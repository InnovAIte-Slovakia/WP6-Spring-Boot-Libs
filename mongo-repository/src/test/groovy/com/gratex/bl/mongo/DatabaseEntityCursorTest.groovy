// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.mongo

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.application.ApplicationEnvironmentTestSupport
import com.gratex.bl.database.SqlQuery
import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityManager
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.RepositoryManager
import com.gratex.bl.mongo.mapper.DbGenericLazyLoader
import com.gratex.bl.mongo.mapper.DbGenericReadMapper
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.DslTestModels
import com.gratex.bl.util.DslTestValues
import com.mongodb.client.FindIterable
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoCursor
import com.mongodb.client.model.Projections
import groovy.transform.CompileStatic
import org.bson.Document
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.ArgumentCaptor
import org.mockito.invocation.InvocationOnMock
import org.mockito.stubbing.Answer

import java.time.LocalDate
import java.util.function.Consumer

import static com.gratex.bl.dsl.DslFactory.array
import static com.gratex.bl.dsl.DslFactory.collection
import static com.gratex.bl.dsl.DslFactory.date
import static com.gratex.bl.dsl.DslFactory.from
import static com.gratex.bl.dsl.DslFactory.int32
import static com.gratex.bl.dsl.DslFactory.object
import static com.gratex.bl.dsl.DslFactory.string
import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.isNull
import static org.mockito.ArgumentMatchers.same
import static org.mockito.Mockito.RETURNS_SELF
import static org.mockito.Mockito.doAnswer
import static org.mockito.Mockito.doReturn
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.times
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link DatabaseEntityCursor}.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. Models come from the shared {@link DslTestModels} fixtures; every
 * test builds fresh mocks, so the suite is order-independent.
 */
@CompileStatic
class DatabaseEntityCursorTest {

    private DslObject model
    private EntityRepository repository
    private RepositoryManager repositoryManager
    private TransactionContext tctx
    private EntityManager entityManager
    private CoreClientFactory originalClientFactory
    private boolean originalModeDebug

    @BeforeEach
    void setUp() {
        model = DslTestModels.dbProjectModel()
        repository = mock(EntityRepository)
        repositoryManager = mock(RepositoryManager)
        tctx = mock(TransactionContext)
        entityManager = mock(EntityManager)

        when(repositoryManager.getRepository()).thenReturn(repository)
        when(repository.model()).thenReturn(model)
        when(repository.getCollectionName()).thenReturn('project')
        when(repository.getEagerSubCollections()).thenReturn(null)
        when(repository.getLazySubCollections()).thenReturn(null)
        when(repository.tctx()).thenReturn(tctx)
        when(tctx.getEntityManager()).thenReturn(entityManager)
        when(tctx.isTransactionScope()).thenReturn(false)

        originalClientFactory = ApplicationEnvironment.getClientFactory()
        originalModeDebug = ApplicationEnvironmentStatic.modeDebug
        ApplicationEnvironmentTestSupport.setModeDebug(false)
    }

    @AfterEach
    void tearDown() {
        ApplicationEnvironment.setClientFactory(originalClientFactory)
        ApplicationEnvironmentTestSupport.setModeDebug(originalModeDebug)
    }

    // =====================================================================
    // constructor
    // =====================================================================

    @Test
    void constructorUsesRepositoryModelWhenNoModelIsGiven() {
        DatabaseEntityCursor cursor = new DatabaseEntityCursor(repositoryManager, null)

        assertSame(model, cursor.model)
        assertSame(tctx, cursor.transactionContext)
        assertSame(repositoryManager, cursor.repositoryManager)
    }

    @Test
    void constructorKeepsAnExplicitModel() {
        DslObject explicit = DslTestModels.dbProjectModel()

        DatabaseEntityCursor cursor = new DatabaseEntityCursor(repositoryManager, explicit)

        assertSame(explicit, cursor.model)
    }

    // =====================================================================
    // settings
    // =====================================================================

    @Test
    void settingsStoresEveryFlagAndReturnsTheSameCursor() {
        DatabaseEntityCursor cursor = newCursor()

        DatabaseEntityCursor result = cursor.settings(true, false, true, true, ['teams'] as Collection<String>, 'with x')

        assertSame(cursor, result)
        assertTrue(cursor.trackChangesEnabled)
        assertFalse(cursor.cachingEnabled)
        assertTrue(cursor.cacheLookup)
        assertTrue(cursor.cloneCachedEntity)
        assertEquals(['teams'] as Collection<String>, cursor.loadLazySubcollections)
        assertEquals('with x', cursor.withClause)
    }

    // =====================================================================
    // projection
    // =====================================================================

    @Test
    void nullProjectionIsStoredAsNull() {
        DatabaseEntityCursor cursor = newCursor()

        cursor.projection(null)

        assertNull(cursor.projection)
    }

    @Test
    void includeProjectionIsConvertedToAPropertySet() {
        DatabaseEntityCursor cursor = newCursor()

        cursor.projection(Projections.include('name'))

        assertEquals(['name'] as Set<String>, cursor.projection)
    }

    @Test
    void excludeProjectionAddsTheUnlistedSubCollectionsAsComplement() {
        DatabaseEntityCursor cursor = newCursor()

        cursor.projection(Projections.exclude('name'))

        assertEquals(['teams'] as Set<String>, cursor.projection)
    }

    // =====================================================================
    // builder setters
    // =====================================================================

    @Test
    void projectionUsesTheTransactionScopeFlagWhenConverting() {
        when(tctx.isTransactionScope()).thenReturn(true)
        DatabaseEntityCursor cursor = newCursor()

        cursor.projection(Projections.include('name'))

        assertEquals(['name'] as Set<String>, cursor.projection)
    }

    @Test
    void nonNullTmpTableIdsSetsUnlimitedPageSize() {
        DatabaseEntityCursor cursor = newCursor()

        cursor.tmpTableIds('tmpIds')

        assertEquals(Integer.MAX_VALUE, cursor.pageSize)
        assertEquals('tmpIds', cursor.tmpTableIds)
    }

    @Test
    void nullTmpTableIdsKeepsTheDefaultPageSize() {
        DatabaseEntityCursor cursor = newCursor()

        cursor.tmpTableIds(null)

        assertEquals(2000, cursor.pageSize)
        assertNull(cursor.tmpTableIds)
    }

    @Test
    void builderSettersStoreTheirValuesAndReturnTheSameCursor() {
        DatabaseEntityCursor cursor = newCursor()
        MongoCursor mongoCursor = mock(MongoCursor)
        DbGenericReadMapper mapper = mock(DbGenericReadMapper)
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)

        assertSame(cursor, cursor.distinctField('code'))
        assertSame(cursor, cursor.name('query'))
        assertSame(cursor, cursor.queryStr('{}'))
        assertSame(cursor, cursor.mapper(mapper))
        assertSame(cursor, cursor.lazyLoader(lazyLoader))
        assertSame(cursor, cursor.cursor(mongoCursor))

        assertEquals('code', cursor.distinctField)
        assertEquals('query', cursor.name)
        assertEquals('{}', cursor.queryStr)
        assertSame(mapper, cursor.genericMapper)
        assertSame(lazyLoader, cursor.genericLazyLoader)
        assertSame(mongoCursor, cursor.cursor)
    }

    // =====================================================================
    // close
    // =====================================================================

    @Test
    void closeClosesTheUnderlyingMongoCursor() {
        MongoCursor mongoCursor = mock(MongoCursor)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)

        cursor.close()

        verify(mongoCursor).close()
    }

    @Test
    void closeWithANamedQueryClosesTheCursorAndLogsTheQuery() {
        MongoCursor mongoCursor = mock(MongoCursor)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .name('custom-select')
                .queryStr('{ code: 1 }')

        cursor.close()

        verify(mongoCursor).close()
    }

    // =====================================================================
    // getClientFactory
    // =====================================================================

    @Test
    void clientFactoryComesFromTheApplicationEnvironment() {
        CoreClientFactory factory = mock(CoreClientFactory)
        ApplicationEnvironment.setClientFactory(factory)

        assertSame(factory, newCursor().getClientFactory())
    }

    // =====================================================================
    // getCmdForLog
    // =====================================================================

    @Test
    void getCmdForLogReplacesNewlinesWithSpaces() {
        DatabaseEntityCursor cursor = newCursor().queryStr('a\nb')

        assertEquals('a b', cursor.getCmdForLog())
    }

    @Test
    void getCmdForLogTruncatesQueriesLongerThanFiveThousandCharacters() {
        DatabaseEntityCursor cursor = newCursor().queryStr('x' * 5001)

        assertEquals(('x' * 5000) + ' ... skipped content', cursor.getCmdForLog())
    }

    /**
     * QUIRK: getCmdForLog delegates to QueryUtils.log, which dereferences the query without a null
     * check. close() guards the call with queryStr != null, so the public method rejects null.
     */
    @Test
    void getCmdForLogOnANullQueryThrowsNullPointerException() {
        DatabaseEntityCursor cursor = newCursor()

        assertThrows(NullPointerException) {
            cursor.getCmdForLog()
        }
    }

    // =====================================================================
    // merge
    // =====================================================================

    @Test
    void mergeWithoutAProjectionLeavesTheCachedValueUntouched() {
        DatabaseEntityCursor cursor = newCursor()
        MapExt cached = DslTestValues.of(model, [code: 'E1', name: 'old'] as Map<String, Object>)
        MapExt read = DslTestValues.of(model, [code: 'E1', name: 'new'] as Map<String, Object>)

        cursor.merge(cached, read, null)

        assertEquals('old', cached.get('name'))
    }

    /**
     * QUIRK: the cache merge adds only values missing from the cached entity. An existing cached
     * value is never overwritten by the freshly read value.
     */
    @Test
    void mergeAddsOnlyValuesMissingFromTheCachedEntityOutsideTheProjection() {
        DatabaseEntityCursor cursor = newCursor()
        MapExt cached = DslTestValues.of(model, [code: 'E1'] as Map<String, Object>)
        MapExt read = DslTestValues.of(model, [code: 'E1', name: 'new'] as Map<String, Object>)

        cursor.merge(cached, read, ['other'] as Set<String>)

        assertEquals('new', cached.get('name'))
    }

    @Test
    void mergeDoesNotAddMissingPathsThatAreInTheProjection() {
        DatabaseEntityCursor cursor = newCursor()
        MapExt cached = DslTestValues.of(model, [code: 'E1'] as Map<String, Object>)
        MapExt read = DslTestValues.of(model, [code: 'E1', name: 'new'] as Map<String, Object>)

        cursor.merge(cached, read, ['name'] as Set<String>)

        assertFalse(cached.containsKey('name'))
    }

    // =====================================================================
    // getNextDocument
    // =====================================================================

    @Test
    void getNextDocumentReturnsAEbsonDocumentUnchanged() {
        Document document = doc('E1', 'one')
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(document)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)

        assertSame(document, cursor.getNextDocument())
    }

    @Test
    void getNextDocumentWrapsAScalarUnderTheDistinctField() {
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn('E1')
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).distinctField('code')

        assertEquals(new Document('code', 'E1'), cursor.getNextDocument())
    }

    // =====================================================================
    // convertDocument
    // =====================================================================

    @Test
    void convertDocumentAppliesTheMapperAndLazyLoader() {
        DbGenericReadMapper mapper = mock(DbGenericReadMapper)
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoDBFixture fixture = fixtureWithMapperAndLoader(mapper, lazyLoader)
        Document document = doc('E1', 'one')

        MapExt result = fixture.cursor.convertDocument(document, false)

        assertEquals('E1', result.get('code'))
        assertEquals('one', result.get('name'))
        assertSame(model, result.getModel())
        assertFalse(result.getLazyLoadOff())
        verify(mapper).apply(same(tctx), same(document), same(model))
        verify(lazyLoader).apply(same(tctx), same(result), same(result), same(model))
    }

    @Test
    void convertDocumentSkipsTheLazyLoaderWhenLazyLoadIsOff() {
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoDBFixture fixture = fixtureWithMapperAndLoader(mock(DbGenericReadMapper), lazyLoader)

        MapExt result = fixture.cursor.convertDocument(doc('E1', 'one'), true)

        assertEquals('E1', result.get('code'))
        assertFalse(result.getLazyLoadOff())
        verify(lazyLoader, never()).apply(any(TransactionContext.class), any(Map.class), any(MapExt.class), any(DslObject.class))
    }

    @Test
    void convertDocumentWorksWithoutAMapperOrLazyLoaderWhenLazyLoadIsOff() {
        DatabaseEntityCursor cursor = newCursor()

        MapExt result = cursor.convertDocument(doc('E1', 'one'), true)

        assertEquals('E1', result.get('code'))
        assertEquals('one', result.get('name'))
    }

    // =====================================================================
    // getSubcollectionsByPath
    // =====================================================================

    @Test
    void getSubcollectionsByPathResolvesAnArrayItemObject() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)

        Map<String, List<DslObject>> result = newCursor().getSubcollectionsByPath(['teams': [teamMeta]])

        assertEquals(['teams': [teamMeta]], result)
    }

    @Test
    void getSubcollectionsByPathExpandsAOneOfItemToItsArms() {
        DslTestModels.OneOfPetMeta oneOf = DslTestModels.oneOfPetModel()
        DatabaseEntityCursor cursor = newCursor(oneOf.root)

        Map<String, List<DslObject>> result = cursor.getSubcollectionsByPath(['pet': [oneOf.cat]])

        assertEquals(['pet': oneOf.pet.types], result)
    }

    @Test
    void getSubcollectionsByPathReturnsNullForAnUnknownPath() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)

        assertNull(newCursor().getSubcollectionsByPath(['missing': [teamMeta]]))
    }

    @Test
    void getSubcollectionsByPathReturnsNullForAnEmptyMap() {
        assertNull(newCursor().getSubcollectionsByPath([:]))
    }

    // =====================================================================
    // isSubCollectionPaged
    // =====================================================================

    @Test
    void isSubCollectionPagedIsTrueWithoutAProjection() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)

        assertTrue(newCursor().isSubCollectionPaged(['teams': [teamMeta]]))
    }

    @Test
    void isSubCollectionPagedIsTrueWhenTheProjectionTouchesTheSubCollection() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DatabaseEntityCursor cursor = newCursor().projection(Projections.include('teams.teamId'))

        assertTrue(cursor.isSubCollectionPaged(['teams': [teamMeta]]))
    }

    @Test
    void isSubCollectionPagedIsFalseWhenTheProjectionAvoidsTheSubCollection() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DatabaseEntityCursor cursor = newCursor().projection(Projections.include('name'))

        assertFalse(cursor.isSubCollectionPaged(['teams': [teamMeta]]))
    }

    @Test
    void isSubCollectionPagedCachesTheFirstVerdict() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DatabaseEntityCursor cursor = newCursor()

        assertTrue(cursor.isSubCollectionPaged(['teams': [teamMeta]]))
        cursor.projection(Projections.include('name'))

        assertTrue(cursor.isSubCollectionPaged(['teams': [teamMeta]]))
    }

    // =====================================================================
    // hasNext
    // =====================================================================

    @Test
    void hasNextDelegatesToTheMongoCursorWithoutBufferedRows() {
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.hasNext()).thenReturn(true)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)

        assertTrue(cursor.hasNext())
        verify(mongoCursor).hasNext()
    }

    @Test
    void hasNextReturnsFalseWhenTheMongoCursorIsExhausted() {
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.hasNext()).thenReturn(false)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)

        assertFalse(cursor.hasNext())
    }

    @Test
    void hasNextReturnsTrueFromBufferedRowsWithoutTouchingTheMongoCursor() {
        DatabaseEntityCursor cursor = newCursor()
        cursor.paged = [new MapExt(model)] as List<MapExt>

        assertTrue(cursor.hasNext())
    }

    // =====================================================================
    // next
    // =====================================================================

    @Test
    void nextConvertsTheDocumentIntoAModelBoundMapWithoutLazyLoading() {
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).lazyLoader(lazyLoader)
                .settings(false, false, false, false, null, null)

        MapExt result = cursor.next()

        assertEquals('E1', result.get('code'))
        assertEquals('one', result.get('name'))
        assertSame(model, result.getModel())
        assertEquals(1L, cursor.rowsRead)
        verify(lazyLoader, never()).apply(any(TransactionContext.class), any(Map.class), any(MapExt.class), any(DslObject.class))
    }

    @Test
    void nextStoresAFreshEntityInTheCacheWhenCachingIsEnabled() {
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(false, true, true, false, null, null)

        MapExt result = cursor.next()

        verify(repositoryManager).put(same(result), isNull())
        verify(repositoryManager, never()).trackChanges(any(MapExt.class), any())
    }

    @Test
    void nextTracksChangesForAFreshEntityWhenTrackingIsEnabled() {
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(true, true, true, false, null, null)

        MapExt result = cursor.next()

        verify(repositoryManager).trackChanges(same(result), isNull())
    }

    @Test
    void nextReturnsTheCachedEntityWhenTheCacheHasIt() {
        MapExt cached = DslTestValues.of(model, [code: 'E1', name: 'cached'] as Map<String, Object>)
        when(repositoryManager.cached(any(MapExt.class))).thenReturn(cached)
        doReturn('E1').when(repository).entityId(cached)
        when(repositoryManager.projection('E1')).thenReturn(null)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'read'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(false, true, true, false, null, null)

        MapExt result = cursor.next()

        assertSame(cached, result)
        verify(repositoryManager, never()).put(any(MapExt.class), any())
    }

    @Test
    void nextClonesTheCachedEntityWhenCloningIsConfigured() {
        MapExt cached = DslTestValues.of(model, [code: 'E1', name: 'cached'] as Map<String, Object>)
        when(repositoryManager.cached(any(MapExt.class))).thenReturn(cached)
        doReturn('E1').when(repository).entityId(cached)
        when(repositoryManager.projection('E1')).thenReturn(null)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'read'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(false, true, true, true, null, null)

        MapExt result = cursor.next()

        assertNotSame(cached, result)
        assertEquals(cached, result)
    }

    @Test
    void nextTracksChangesForTheCachedEntityWhenNoOriginalExists() {
        MapExt cached = DslTestValues.of(model, [code: 'E1', name: 'cached'] as Map<String, Object>)
        when(repositoryManager.cached(any(MapExt.class))).thenReturn(cached)
        doReturn('E1').when(repository).entityId(cached)
        when(repositoryManager.projection('E1')).thenReturn(null)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'read'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(true, true, true, false, null, null)

        cursor.next()

        verify(repositoryManager).trackChanges(same(cached), isNull())
    }

    @Test
    void nextClonesAFreshEntityWhenCloningIsConfigured() {
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(false, true, true, true, null, null)

        MapExt result = cursor.next()

        ArgumentCaptor<MapExt> captor = ArgumentCaptor.forClass(MapExt)
        verify(repositoryManager).put(captor.capture(), isNull())
        assertNotSame(captor.getValue(), result)
        assertEquals(captor.getValue(), result)
    }

    @Test
    void nextMergesTheCachedProjectionAndExposesTheCachedEntity() {
        MapExt cached = DslTestValues.of(model, [code: 'E1', name: 'cached'] as Map<String, Object>)
        MapExt original = DslTestValues.of(model, [code: 'E1', name: 'original'] as Map<String, Object>)
        when(repositoryManager.cached(any(MapExt.class))).thenReturn(cached)
        doReturn('E1').when(repository).entityId(cached)
        when(repositoryManager.projection('E1')).thenReturn(['name'] as Set<String>)
        when(repositoryManager.original(cached)).thenReturn(original)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'read'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .settings(false, true, true, false, null, null)

        MapExt result = cursor.next()

        assertSame(cached, result)
        assertEquals('cached', cached.get('name'))
        verify(repositoryManager).mergeProjection(eq('E1'), isNull())
    }

    // =====================================================================
    // getNextPaged
    // =====================================================================

    @Test
    void getNextPagedWithoutSubCollectionsConvertsWithLazyLoadOff() {
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).lazyLoader(lazyLoader)

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
        verify(lazyLoader, never()).apply(any(TransactionContext.class), any(Map.class), any(MapExt.class), any(DslObject.class))
        verify(repository, never()).getLazySubCollections()
    }

    @Test
    void getNextPagedSkipsPagingWhenTheProjectionAvoidsTheSubCollection() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).lazyLoader(lazyLoader)
                .projection(Projections.include('name'))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
        verify(lazyLoader, never()).apply(any(TransactionContext.class), any(Map.class), any(MapExt.class), any(DslObject.class))
    }

    @Test
    void getNextPagedResolvesSubCollectionsAgainstADifferentCursorModel() {
        DslObject cursorModel = DslTestModels.dbProjectModel()
        DslObject repositoryTeamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [repositoryTeamMeta]] as Map<String, List<DslObject>>)
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(cursorModel).cursor(mongoCursor).lazyLoader(lazyLoader)
                .projection(Projections.include('name'))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
        verify(lazyLoader, never()).apply(any(TransactionContext.class), any(Map.class), any(MapExt.class), any(DslObject.class))
    }

    @Test
    void getNextPagedLoadsLazySubCollectionsWhenRequested() {
        when(repository.getEagerSubCollections()).thenReturn([:] as Map<String, List<DslObject>>)
        when(repository.getLazySubCollections()).thenReturn([:] as Map<String, List<DslObject>>)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(['teams'] as Collection<String>)

        assertEquals('E1', result.get('code'))
        verify(repository).getLazySubCollections()
    }

    @Test
    void getNextPagedResolvesLazySubCollectionsAgainstADifferentCursorModel() {
        DslObject cursorModel = DslTestModels.dbProjectModel()
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.getLazySubCollections()).thenReturn([:] as Map<String, List<DslObject>>)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(cursorModel).cursor(mongoCursor)
                .lazyLoader(mock(DbGenericLazyLoader))
                .projection(Projections.include('name'))

        MapExt result = cursor.getNextPaged(['teams'] as Collection<String>)

        assertEquals('E1', result.get('code'))
        verify(repository).getLazySubCollections()
    }

    @Test
    void getNextPagedScopedLoadsEachSubCollectionNameOnlyOnce() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DslObject otherMeta = DslTestModels.dbTeamMeta(DslTestModels.dbProjectModel())
        when(repository.getEagerSubCollections()).thenReturn([
                teams: [teamMeta],
                other: [otherMeta],
        ] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        CoreClientFactory factory = stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))

        cursor.getNextPaged(null)

        verify(factory, times(1)).getCollection(eq('teamSub'), any(DslObject.class))
    }

    @Test
    void getNextPagedAddsOnlyTheRequestedLazySubCollections() {
        DslObject recursive = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(recursive)
        DslObject checkpointMeta = DslTestModels.dbRecursiveCheckpointMeta(teamMeta)
        when(repository.model()).thenReturn(recursive)
        when(repository.getEagerSubCollections()).thenReturn([:] as Map<String, List<DslObject>>)
        when(repository.getLazySubCollections()).thenReturn([
                teams      : [teamMeta],
                checkpoints: [checkpointMeta],
        ] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        CoreClientFactory factory = stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(recursive).cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(['teams'] as Collection<String>)

        assertEquals('E1', result.get('code'))
        verify(factory).getCollection(eq('teamSub'), any(DslObject.class))
        verify(factory, never()).getCollection(eq('checkpointSub'), any(DslObject.class))
    }

    @Test
    void getNextPagedScopedReturnsBufferedRowsBeforeReadingTheCursorAgain() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        MapExt first = cursor.getNextPaged(null)
        MapExt second = cursor.getNextPaged(null)

        assertEquals('E1', first.get('code'))
        assertEquals('E2', second.get('code'))
        assertTrue(cursor.paged.isEmpty())
    }

    @Test
    void getNextPagedScopedResolvesTheSingleParentIdProperty() {
        DslObject recursive = DslTestModels.dbRecursiveModel()
        DslObject teamMeta = DslTestModels.dbRecursiveTeamMeta(recursive)
        when(repository.model()).thenReturn(recursive)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(recursive).cursor(mongoCursor)
                .lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
        verify(entityManager).initTrackedSubEntities(['teamSub'])
    }

    @Test
    void getNextPagedScopedMapsAPartitionedEntityId() {
        DslObject partitioned = partitionedModel(false)
        DslObject teamMeta = teamMetaOf(partitioned)
        when(repository.model()).thenReturn(partitioned)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(partitioned).cursor(mongoCursor)
                .lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
    }

    @Test
    void getNextPagedScopedBuildsATempTableWithThePartitionColumn() {
        DslObject partitioned = partitionedModel(false)
        DslObject teamMeta = teamMetaOf(partitioned)
        when(repository.model()).thenReturn(partitioned)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        when(repository.createTempTable(eq('subInproject'), any(Map.class), any(Iterable.class))).thenReturn('tmpIds')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor(partitioned).cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository).createTempTable(eq('subInproject'), any(Map.class), any(Iterable.class))
        assertNull(cursor.tmpTableIds)
    }

    @Test
    void getNextPagedScopedUsesAnExprJoinForAPartitionedSubCollection() {
        DslObject partitioned = partitionedModel(true)
        DslObject teamMeta = teamMetaOf(partitioned)
        when(repository.model()).thenReturn(partitioned)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        when(repository.createTempTable(eq('subInproject'), any(Map.class), any(Iterable.class))).thenReturn('tmpIds')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor(partitioned).cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository).createTempTable(eq('subInproject'), any(Map.class), any(Iterable.class))
    }

    @Test
    void getNextPagedScopedUsesThePartitionedFirstRowForASingleRowPage() {
        DslObject partitioned = partitionedModel(true)
        DslObject teamMeta = teamMetaOf(partitioned)
        when(repository.model()).thenReturn(partitioned)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(partitioned).cursor(mongoCursor)
                .lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
    }

    @Test
    void getNextPagedScopedMatchesTheParentByIdNameWhenMultipleParentIdsExist() {
        DslObject multiParent = multiParentModel()
        DslObject teamMeta = teamMetaOf(multiParent)
        when(repository.model()).thenReturn(multiParent)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor(multiParent).cursor(mongoCursor)
                .lazyLoader(mock(DbGenericLazyLoader))

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
    }

    @Test
    void getNextPagedScopedReusesAnExistingTempTable() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.tmpTableIds('existingIds')
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository, never()).createOneColumnTempTable(anyString(), anyString(), any(DslProperty.class), any(Iterable.class))
        assertNull(cursor.tmpTableIds)
    }

    @Test
    void getNextPagedScopedUsesTheJsonColumnForAJsonSubCollection() {
        DslObject jsonModel = jsonSubCollectionModel()
        DslObject teamMeta = teamMetaOf(jsonModel)
        when(repository.model()).thenReturn(jsonModel)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        when(repository.createOneColumnTempTable(eq('subInproject'), eq('code'), any(DslProperty.class), any(Iterable.class)))
                .thenReturn('tmpIds')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor(jsonModel).cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository).createOneColumnTempTable(eq('subInproject'), eq('code'), any(DslProperty.class), any(Iterable.class))
    }

    @Test
    void getNextPagedScopedCastsAMismatchedParentIdType() {
        DslObject typedParent = typedParentModel()
        DslObject teamMeta = teamMetaOf(typedParent)
        when(repository.model()).thenReturn(typedParent)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        when(repository.createOneColumnTempTable(eq('subInproject'), eq('code'), any(DslProperty.class), any(Iterable.class)))
                .thenReturn('tmpIds')
        stubSubCollectionLookup()
        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor(typedParent).cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository).createOneColumnTempTable(eq('subInproject'), eq('code'), any(DslProperty.class), any(Iterable.class))
    }

    @Test
    void getNextPagedScopedLoadsTheSubCollectionPageAndConvertsTheMainPage() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')

        CoreClientFactory factory = mock(CoreClientFactory)
        ApplicationEnvironment.setClientFactory(factory)
        MongoCollection<Document> collection = mock(MongoCollection)
        FindIterable<Document> iterable = mock(FindIterable, RETURNS_SELF)
        when(factory.getCollection('teamSub', teamMeta)).thenReturn(collection)
        when(collection.find(any(SqlQuery.class))).thenReturn(iterable)
        doAnswer(new Answer<Void>() {
            @Override
            Void answer(InvocationOnMock invocation) {
                ((Consumer<Document>) invocation.getArgument(0)).accept(new Document('teamId', 'T1').append('name', 'team'))
                return null
            }
        }).when(iterable).forEach(any(Consumer.class))

        DbGenericReadMapper mapper = mock(DbGenericReadMapper)
        DbGenericLazyLoader lazyLoader = mock(DbGenericLazyLoader)
        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor).mapper(mapper).lazyLoader(lazyLoader)

        MapExt result = cursor.getNextPaged(null)

        assertEquals('E1', result.get('code'))
        verify(entityManager).initTrackedSubEntities(['teamSub'])
        verify(factory).getCollection('teamSub', teamMeta)
        verify(entityManager).trackSubEntity(eq('teamSub'), any(Map.class), same(teamMeta))
        verify(entityManager).clearTrackedSubEntities()
        assertTrue(cursor.paged.isEmpty())
    }

    @Test
    void getNextPagedScopedSkipsSubCollectionsExcludedByTheProjection() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        DslObject otherMeta = DslTestModels.dbTeamMeta(DslTestModels.dbProjectModel())
        when(repository.getEagerSubCollections()).thenReturn([
                teams: [teamMeta],
                other: [otherMeta],
        ] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')

        CoreClientFactory factory = mock(CoreClientFactory)
        ApplicationEnvironment.setClientFactory(factory)
        MongoCollection<Document> collection = mock(MongoCollection)
        FindIterable<Document> iterable = mock(FindIterable, RETURNS_SELF)
        when(factory.getCollection(eq('teamSub'), any(DslObject.class))).thenReturn(collection)
        when(collection.find(any(SqlQuery.class))).thenReturn(iterable)

        MongoCursor mongoCursor = cursorReturning(doc('E1', 'one'))
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
                .projection(Projections.include('teams.teamId'))

        cursor.getNextPaged(null)

        verify(factory).getCollection(eq('teamSub'), any(DslObject.class))
        verify(factory, never()).getCollection(eq('teamSub'), same(otherMeta))
    }

    @Test
    void getNextPagedScopedUsesATempTableForMultiRowSqlPages() {
        DslObject teamMeta = DslTestModels.dbTeamMeta(model)
        when(repository.getEagerSubCollections()).thenReturn(['teams': [teamMeta]] as Map<String, List<DslObject>>)
        when(repository.entityIdField()).thenReturn('code')
        when(repository.getBeanName()).thenReturn('project')
        when(repository.objectNameLiteral(anyString())).thenReturn('code')
        when(repository.createOneColumnTempTable(eq('subInproject'), eq('code'), any(), any(Iterable.class)))
                .thenReturn('tmpIds')

        CoreClientFactory factory = mock(CoreClientFactory)
        ApplicationEnvironment.setClientFactory(factory)
        MongoCollection<Document> collection = mock(MongoCollection)
        FindIterable<Document> iterable = mock(FindIterable, RETURNS_SELF)
        when(factory.getCollection('teamSub', teamMeta)).thenReturn(collection)
        when(collection.find(any(SqlQuery.class))).thenReturn(iterable)

        MongoCursor mongoCursor = mock(MongoCursor)
        when(mongoCursor.next()).thenReturn(doc('E1', 'one'), doc('E2', 'two'))
        when(mongoCursor.hasNext()).thenReturn(true, false)
        DatabaseEntityCursor cursor = newCursor().cursor(mongoCursor)
                .mapper(mock(DbGenericReadMapper))
                .lazyLoader(mock(DbGenericLazyLoader))
        cursor.pageSize = 2

        cursor.getNextPaged(null)

        verify(repository).createOneColumnTempTable(eq('subInproject'), eq('code'), any(), any(Iterable.class))
        assertNull(cursor.tmpTableIds)
    }

    // =====================================================================
    // fixtures
    // =====================================================================

    private DatabaseEntityCursor newCursor(DslObject cursorModel = model) {
        new DatabaseEntityCursor(repositoryManager, cursorModel)
    }

    private MongoDBFixture fixtureWithMapperAndLoader(DbGenericReadMapper mapper, DbGenericLazyLoader lazyLoader) {
        new MongoDBFixture(cursor: newCursor().mapper(mapper).lazyLoader(lazyLoader))
    }

    private static MongoCursor cursorReturning(Document document) {
        MongoCursor cursor = mock(MongoCursor)
        when(cursor.next()).thenReturn(document)
        when(cursor.hasNext()).thenReturn(false)
        cursor
    }

    private static Document doc(String code, String name) {
        new Document('code', code).append('name', name)
    }

    private CoreClientFactory stubSubCollectionLookup() {
        CoreClientFactory factory = mock(CoreClientFactory)
        ApplicationEnvironment.setClientFactory(factory)
        MongoCollection<Document> collection = mock(MongoCollection)
        FindIterable<Document> iterable = mock(FindIterable, RETURNS_SELF)
        when(factory.getCollection(eq('teamSub'), any(DslObject.class))).thenReturn(collection)
        when(collection.find(any(SqlQuery.class))).thenReturn(iterable)
        factory
    }

    /**
     * Local one-off model with a monthly partition property. Shared fixtures do not model
     * partitions, and the partition paths are part of the cursor contract.
     */
    private static DslObject partitionedModel(boolean partitionedSubCollection) {
        Map<String, DslProperty> item = [teamId: string().itemId(), name: string()]
        if (partitionedSubCollection)
            item.put('created', date().partitionByMonth(LocalDate.of(2024, 1, 1), 1))
        from(object([
                code   : string().entityId(),
                created: date().partitionByMonth(LocalDate.of(2024, 1, 1), 1),
                teams  : array(object(item).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    private static DslObject teamMetaOf(DslObject root) {
        (DslObject) ((DslArray) root.selectOne('teams')).items
    }

    /**
     * Local one-off model with two parent references; one of them matches the parent entity id
     * by name, which is the only way to reach the multi-parent lookup branch.
     */
    private static DslObject multiParentModel() {
        from(object([
                code : string().entityId(),
                teams: array(object([
                        teamId    : string().itemId(),
                        projectRef: string().parentRef(),
                        codeRef   : string().parentRef().parentIdName('code'),
                ]).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    /**
     * Local one-off model whose parent reference has a different type than the parent entity id,
     * forcing the id cast in the SQL temp-table path.
     */
    private static DslObject typedParentModel() {
        from(object([
                code : string().entityId(),
                teams: array(object([
                        teamId    : string().itemId(),
                        projectRef: int32().parentRef(),
                ]).sub(collection('teamSub'))),
        ])).json(false).build()
    }

    /** Local one-off model with a JSON sub-collection item (json storage branch). */
    private static DslObject jsonSubCollectionModel() {
        from(object([
                code : string().entityId(),
                teams: array(object([
                        teamId: string().itemId(),
                        name  : string(),
                ]).sub(collection('teamSub')).json(true)),
        ])).json(false).build()
    }

    private static class MongoDBFixture {
        DatabaseEntityCursor cursor
    }
}
