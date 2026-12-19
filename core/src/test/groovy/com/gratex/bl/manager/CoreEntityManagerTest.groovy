// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.manager

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.CoreTransactionContext
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.CoreClientFactory
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.DslTestModels
import com.gratex.bl.utils.Pair
import com.gratex.bl.utils.filters.BsonPredicate
import com.mongodb.client.ClientSession
import groovy.transform.CompileStatic
import org.bson.types.ObjectId
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.invocation.InvocationOnMock
import org.springframework.context.ApplicationContext

import java.util.concurrent.Callable
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

import static org.junit.jupiter.api.Assertions.assertEquals
import static org.junit.jupiter.api.Assertions.assertFalse
import static org.junit.jupiter.api.Assertions.assertNotNull
import static org.junit.jupiter.api.Assertions.assertNotSame
import static org.junit.jupiter.api.Assertions.assertNull
import static org.junit.jupiter.api.Assertions.assertSame
import static org.junit.jupiter.api.Assertions.assertThrows
import static org.junit.jupiter.api.Assertions.assertTrue
import static org.mockito.ArgumentMatchers.any
import static org.mockito.ArgumentMatchers.anyInt
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.isNull
import static org.mockito.Mockito.doAnswer
import static org.mockito.Mockito.doThrow
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link CoreEntityManager}: repository-manager bookkeeping, cache and
 * sub-entity indexes, CRUD delegation, transaction scope, flush/rollback/savepoint lifecycle,
 * bulk mode and event dispatch.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order. Collaborators that the manager only delegates to are mocked; the
 * repository manager itself is real so the post-state is observable through its public caches.
 */
@CompileStatic
class CoreEntityManagerTest {

    private BsonPredicate previousPredicate
    private CoreClientFactory previousClientFactory
    private CoreClientFactory clientFactory

    @BeforeEach
    void installCollaborators() {
        previousPredicate = CoreEntityManager.bsonPredicate
        CoreEntityManager.bsonPredicate = mock(BsonPredicate)

        previousClientFactory = ApplicationEnvironment.clientFactory
        clientFactory = mock(CoreClientFactory)
        when(clientFactory.withTransaction(isNull(), anyInt(), any())).thenAnswer { invocation ->
            ((Function<ClientSession, Object>) invocation.getArgument(2)).apply(null)
        }
        when(clientFactory.withScope(isNull(), anyInt(), any())).thenAnswer { invocation ->
            ((Function<ClientSession, Object>) invocation.getArgument(2)).apply(mock(ClientSession))
        }
        ApplicationEnvironment.setClientFactory(clientFactory)
    }

    @AfterEach
    void restoreCollaborators() {
        CoreEntityManager.bsonPredicate = previousPredicate
        ApplicationEnvironment.setClientFactory(previousClientFactory)
    }

    // =====================================================================
    // construction and defaults
    // =====================================================================

    @Test
    void newManagerStartsWithEmptyState() {
        CoreEntityManager manager = new CoreEntityManager()

        assertFalse(manager.transactionScope)
        assertEquals(0, manager.scopeDepth)
        assertFalse(manager.preloadEntity)
        assertTrue(manager.repositories.isEmpty())
        assertNull(manager.subCollections)
        assertNull(manager.bulkOptions)
        assertNull(manager.transactionContext)
        assertNull(manager.lastTransactionError)
        assertNull(manager.session)
        assertNull(manager.entityRepositoryLimiter)
        assertNotNull(manager.cache)
        assertFalse(manager.isBulkMode())
        assertFalse(manager.isTrackedSubEntities())
        assertFalse(manager.isTransactionScope())
    }

    @Test
    void constructorWithTransactionContextCreatesADisabledLimiterWithoutAnApplicationContext() {
        CoreTransactionContext tctx = new CoreTransactionContext()

        CoreEntityManager manager = new CoreEntityManager(tctx)

        assertSame(tctx, manager.transactionContext)
        assertNotNull(manager.entityRepositoryLimiter)
        assertFalse(manager.entityRepositoryLimiter.isBUseLimiter())
    }

    @Test
    void constructorWithTransactionContextBuildsTheLimiterFromTheConfiguredBean() {
        CoreTransactionContext tctx = new CoreTransactionContext()
        ApplicationContext applicationContext = mock(ApplicationContext)
        when(applicationContext.getBean(CoreEntityRepositoryLimiterConfig))
                .thenReturn(new CoreEntityRepositoryLimiterConfig())
        tctx.setApplicationContext(applicationContext)

        CoreEntityManager manager = new CoreEntityManager(tctx)

        assertTrue(manager.entityRepositoryLimiter.isBUseLimiter())
    }

    // =====================================================================
    // initCache / transactionScope
    // =====================================================================

    @Test
    void initCacheReplacesTheCacheWithAFreshInstance() {
        CoreEntityManager manager = manager()
        Object previous = manager.cache
        manager.cache.set('key', 'value')

        manager.initCache()

        assertNotSame(previous, manager.cache)
        assertTrue(manager.cache.extensions().isEmpty())
    }

    @Test
    void transactionScopeFlagCanBeToggled() {
        CoreEntityManager manager = manager()

        manager.setTransactionScope(true)

        assertTrue(manager.isTransactionScope())
    }

    // =====================================================================
    // repositoryManager
    // =====================================================================

    @Test
    void repositoryManagerCreatesAndCachesOneManagerPerRepositoryName() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')

        CoreRepositoryManager first = manager.repositoryManager(repository)
        CoreRepositoryManager second = manager.repositoryManager(repoMock('repoA'))

        assertSame(first, second)
        assertSame(repository, first.repository)
        assertEquals(1, manager.repositories.size())
    }

    @Test
    void repositoryManagerCreatesSeparateManagersForDifferentRepositories() {
        CoreEntityManager manager = manager()

        CoreRepositoryManager first = manager.repositoryManager(repoMock('repoA'))
        CoreRepositoryManager second = manager.repositoryManager(repoMock('repoB'))

        assertNotSame(first, second)
        assertEquals(2, manager.repositories.size())
    }

    @Test
    void repositoryManagerPropagatesThePreloadFlag() {
        CoreEntityManager manager = manager()
        manager.preloadEntity = true

        CoreRepositoryManager created = manager.repositoryManager(repoMock('repoA'))

        assertTrue(created.preloadEntity)
    }

    // =====================================================================
    // trackOriginalEntityByCollection
    // =====================================================================

    @Test
    void trackOriginalEntityByCollectionCopiesTheOriginalFromASharedCollection() {
        CoreEntityManager manager = manager()
        EntityRepository source = repoMock('repoA', 'shared')
        EntityRepository target = repoMock('repoB', 'shared')
        MapExt entity = entity('A')
        manager.repositoryManager(source).syncOriginal(entity)

        MapExt original = manager.trackOriginalEntityByCollection(target, entity)

        assertSame(entity, original)
        assertSame(entity, manager.repositoryManager(target).original(entity))
    }

    @Test
    void trackOriginalEntityByCollectionReturnsNullWhenNoOriginalIsTracked() {
        CoreEntityManager manager = manager()
        EntityRepository source = repoMock('repoA', 'shared')
        EntityRepository target = repoMock('repoB', 'shared')
        MapExt entity = entity('A')
        manager.repositoryManager(source).put(entity, null)

        assertNull(manager.trackOriginalEntityByCollection(target, entity))
        assertFalse(manager.repositories.containsKey('repoB'))
    }

    @Test
    void trackOriginalEntityByCollectionIgnoresRepositoriesOfAnotherCollection() {
        CoreEntityManager manager = manager()
        EntityRepository source = repoMock('repoA', 'collA')
        EntityRepository target = repoMock('repoB', 'collB')
        MapExt entity = entity('A')
        manager.repositoryManager(source).syncOriginal(entity)

        assertNull(manager.trackOriginalEntityByCollection(target, entity))
    }

    // =====================================================================
    // forEach / find
    // =====================================================================

    @Test
    void forEachVisitsEveryTrackedEntity() {
        CoreEntityManager manager = manager()
        manager.repositoryManager(repoMock('repoA')).put(entity('A'), null)
        manager.repositoryManager(repoMock('repoB')).put(entity('B'), null)
        List<String> seen = []

        manager.forEach({ MapExt e -> seen.add((String) e.get('code')) } as Consumer<MapExt>)

        assertEquals(['A', 'B'] as Set, seen as Set)
    }

    @Test
    void findWithoutFilterReturnsEveryTrackedEntity() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        manager.repositoryManager(repository).put(entity('A'), null)
        manager.repositoryManager(repository).put(entity('B'), null)

        List<MapExt> result = manager.find(repository, null)

        assertEquals(['A', 'B'] as Set, result.collect { MapExt e -> e.get('code') } as Set)
    }

    @Test
    void findReturnsAnEmptyListForAnUnknownRepository() {
        CoreEntityManager manager = manager()

        assertTrue(manager.find(repoMock('repoA'), null).isEmpty())
    }

    @Test
    void findAppliesTheBsonPredicateToTheTrackedEntities() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        manager.repositoryManager(repository).put(entity('A'), null)
        Predicate<MapExt> predicate = { MapExt e -> e.get('code') == 'B' } as Predicate<MapExt>
        when(CoreEntityManager.bsonPredicate.create('filter')).thenReturn(predicate)

        List<MapExt> result = manager.find(repository, 'filter')

        assertTrue(result.isEmpty())
        verify(CoreEntityManager.bsonPredicate).create('filter')
    }

    @Test
    void findLoadsTheBsonPredicateFromTheApplicationContextWhenNotCached() {
        CoreEntityManager.bsonPredicate = null
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        manager.repositoryManager(repository).put(entity('A'), null)
        BsonPredicate predicate = mock(BsonPredicate)
        when(predicate.create(any())).thenReturn({ MapExt e -> true } as Predicate<MapExt>)
        ApplicationContext applicationContext = mock(ApplicationContext)
        when(applicationContext.getBean(BsonPredicate)).thenReturn(predicate)
        manager.transactionContext.setApplicationContext(applicationContext)

        List<MapExt> result = manager.find(repository, 'filter')

        assertEquals(1, result.size())
        assertSame(predicate, CoreEntityManager.bsonPredicate)
    }

    // =====================================================================
    // insert / update / delete / purge
    // =====================================================================

    @Test
    void insertQueuesTheRootEntityOfTheContext() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        MapExt root = entity('A')
        EntityContext ctx = entityContext(repository, entity('B'), root)

        manager.insert(ctx)

        CoreRepositoryManager repositoryManager = manager.repositoryManager(repository)
        assertSame(root, repositoryManager.getPersisted('A'))
        assertNull(repositoryManager.getPersisted('B'))
    }

    @Test
    void updateQueuesTheContextEntityWhenThereIsNoRootEntity() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        MapExt entity = entity('A')

        manager.update(entityContext(repository, entity))

        assertSame(entity, manager.repositoryManager(repository).trackedUpdates.get('A').object)
    }

    @Test
    void deleteQueuesTheContextEntityForPurge() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')

        manager.delete(entityContext(repository, entity('A')))

        assertTrue(manager.repositoryManager(repository).trackedPurges.containsKey('A'))
    }

    @Test
    void purgeQueuesTheContextEntityForPurge() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')

        manager.purge(entityContext(repository, entity('A')))

        assertTrue(manager.repositoryManager(repository).trackedPurges.containsKey('A'))
    }

    // =====================================================================
    // operationCount
    // =====================================================================

    @Test
    void operationCountSumsEveryRepositoryQueue() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager first = manager.repositoryManager(repoMock('repoA'))
        CoreRepositoryManager second = manager.repositoryManager(repoMock('repoB'))
        first.insert(entity('A'))
        first.insert(entity('B'))
        second.update(entity('C'))
        manager.bulkOptions = new BulkOptions()

        assertEquals(3, manager.operationCount())

        manager.bulkOptions.savePointMode = true

        assertEquals(2, manager.operationCount())
    }

    /**
     * QUIRK: with a tracked repository and no bulk options the delegate dereferences the missing
     * options, so the public count operation surfaces a NullPointerException instead of a value.
     */
    @Test
    void operationCountWithoutBulkOptionsThrowsNullPointer() {
        CoreEntityManager manager = manager()
        manager.repositoryManager(repoMock('repoA')).insert(entity('A'))

        assertThrows(NullPointerException) { manager.operationCount() }
    }

    // =====================================================================
    // writeAll
    // =====================================================================

    @Test
    void writeAllDoesNothingOutsideTheOutermostScope() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))

        manager.writeAll()

        assertEquals(1, repositoryManager.trackedInserts.size())
        assertNull(manager.bulkOptions)
    }

    @Test
    void writeAllFlushesWithoutBulkOptionsInTheOutermostScope() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        manager.scopeDepth = 1

        manager.writeAll()

        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertEquals(1, manager.bulkOptions.bulkSize)
    }

    @Test
    void writeAllKeepsOperationsBelowTheBulkSize() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        manager.scopeDepth = 1
        manager.bulkOptions = new BulkOptions(bulkSize: 5)

        manager.writeAll()

        assertEquals(1, repositoryManager.trackedInserts.size())
    }

    @Test
    void writeAllFlushesWhenTheOperationCountReachesTheBulkSize() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        manager.scopeDepth = 1
        manager.bulkOptions = new BulkOptions(bulkSize: 1)

        manager.writeAll()

        assertTrue(repositoryManager.trackedInserts.isEmpty())
    }

    // =====================================================================
    // rollback / clear
    // =====================================================================

    @Test
    void rollbackClearsTheLimiterAndRollsBackEveryRepository() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        manager.initTrackedSubEntities(['items'])
        CoreEntityRepositoryLimiter limiter = new CoreEntityRepositoryLimiter(null)
        manager.entityRepositoryLimiter = limiter
        limiter.entityCounts.put('shared', 1)

        manager.rollback(new RuntimeException('boom'))

        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertTrue(limiter.entityCounts.isEmpty())
        assertFalse(manager.isTrackedSubEntities())
    }

    @Test
    void rollbackOnAStaleCheckErrorDropsTheRepositoriesWithoutRollingThemBack() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))

        manager.rollback(new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR))

        assertTrue(manager.repositories.isEmpty())
        assertEquals(1, repositoryManager.trackedInserts.size())
    }

    @Test
    void rollbackOnAnotherFrameworkErrorStillRollsBackTheRepositories() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))

        manager.rollback(new FrameworkException(InfrastructureExceptions.DB_WRITE_ERROR))

        assertFalse(manager.repositories.isEmpty())
        assertTrue(repositoryManager.trackedInserts.isEmpty())
    }

    @Test
    void clearDropsEveryRepositoryAndTrackedSubEntity() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        manager.initTrackedSubEntities(['items'])

        manager.clear()

        assertTrue(manager.repositories.isEmpty())
        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertFalse(manager.isTrackedSubEntities())
    }

    // =====================================================================
    // flushTransaction / withScope
    // =====================================================================

    @Test
    void flushTransactionWritesEveryRepositoryUntilItIsEmpty() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repository)
        MapExt entity = entity('A')
        repositoryManager.insert(entity)
        manager.bulkOptions = new BulkOptions()

        manager.flushTransaction()

        verify(repository).insertOne(entity, manager.transactionContext)
        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertEquals(0, manager.operationCount())
    }

    @Test
    void withScopeDelegatesToTheClientFactoryWithTheIsolationLevel() {
        CoreEntityManager manager = manager()
        Integer isolationLevel = null
        doAnswer({ invocation ->
            isolationLevel = (Integer) ((InvocationOnMock) invocation).getArgument(1)
            ((Function<ClientSession, String>) ((InvocationOnMock) invocation)
                    .getArgument(2)).apply(mock(ClientSession))
        }).when(clientFactory).withScope(isNull(), anyInt(), any())

        String result = manager.withScope(7, { ClientSession session -> 'scoped' } as Function<ClientSession, String>)

        assertEquals('scoped', result)
        assertEquals(7, isolationLevel)
    }

    // =====================================================================
    // handleCommit / handleCompensation
    // =====================================================================

    @Test
    void handleCommitInvokesTheCommitHandlerWithTheTransactionContext() {
        CoreEntityManager manager = manager()
        TransactionContext received = null
        manager.bulkOptions = new BulkOptions(
                commitHandler: { TransactionContext tctx -> received = tctx } as Consumer<TransactionContext>)

        manager.handleCommit()

        assertSame(manager.transactionContext, received)
    }

    @Test
    void handleCommitWithoutAHandlerLeavesTheOptionsUntouched() {
        CoreEntityManager manager = manager()
        BulkOptions options = new BulkOptions()
        manager.bulkOptions = options

        manager.handleCommit()

        assertSame(options, manager.bulkOptions)
        assertNull(options.commitHandler)
    }

    @Test
    void handleCompensationSkipsTheClientWhenNoHandlerIsConfigured() {
        CoreEntityManager manager = manager()

        manager.handleCompensation(new RuntimeException('orig'))

        manager.bulkOptions = new BulkOptions()
        manager.handleCompensation(new RuntimeException('orig'))

        verify(clientFactory, never()).withTransaction(isNull(), anyInt(), any())
    }

    @Test
    void handleCompensationRunsTheHandlerInsideATransaction() {
        CoreEntityManager manager = manager()
        TransactionContext received = null
        manager.bulkOptions = new BulkOptions(
                compensationHandler: { TransactionContext tctx -> received = tctx } as Consumer<TransactionContext>)

        manager.handleCompensation(null)

        assertSame(manager.transactionContext, received)
    }

    @Test
    void handleCompensationWrapsANonRetryableFailure() {
        CoreEntityManager manager = manager()
        RuntimeException failure = new IllegalStateException('compensation failed')
        manager.bulkOptions = new BulkOptions(
                compensationHandler: { TransactionContext tctx -> throw failure } as Consumer<TransactionContext>)
        doThrow(failure).when(clientFactory).withTransaction(isNull(), anyInt(), any())

        FrameworkException ex = assertThrows(FrameworkException) {
            manager.handleCompensation(failure)
        }

        assertEquals(InfrastructureExceptions.DB_COMPENSATION_ERROR.code, ex.code)
        assertSame(failure, ex.cause)
    }

    // =====================================================================
    // savepoint / flush
    // =====================================================================

    @Test
    void savepointMovesQueuedInsertsToUpdatesAndClearsTheFlag() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        MapExt entity = entity('A')
        repositoryManager.insert(entity)

        manager.savepoint()

        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertSame(entity, repositoryManager.trackedUpdates.get('A').object)
        assertNotNull(repositoryManager.original.get('A'))
        assertFalse(manager.bulkOptions.savePointMode)
        assertEquals(1, manager.bulkOptions.bulkSize)
    }

    @Test
    void flushWritesQueuedOperationsAndClearsTheRepositories() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repository)
        MapExt entity = entity('A')
        repositoryManager.insert(entity)

        manager.flush()

        verify(repository).insertOne(entity, manager.transactionContext)
        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertTrue(manager.repositories.isEmpty())
        assertEquals(1, manager.bulkOptions.bulkSize)
    }

    @Test
    void flushRethrowsAFrameworkExceptionAfterClearingTheRepositories() {
        CoreEntityManager manager = manager()
        manager.repositoryManager(repoMock('repoA')).insert(entity('A'))
        FrameworkException failure = new FrameworkException(ApplicationExceptions.STALE_CHECK_ERROR)
        doThrow(failure).when(clientFactory).withTransaction(isNull(), anyInt(), any())

        FrameworkException thrown = assertThrows(FrameworkException) { manager.flush() }

        assertSame(failure, thrown)
        assertTrue(manager.repositories.isEmpty())
    }

    @Test
    void flushWrapsANonRetryableFailureIntoAWriteError() {
        CoreEntityManager manager = manager()
        IllegalStateException failure = new IllegalStateException('write failed')
        doThrow(failure).when(clientFactory).withTransaction(isNull(), anyInt(), any())

        FrameworkException ex = assertThrows(FrameworkException) { manager.flush() }

        assertEquals(InfrastructureExceptions.DB_WRITE_ERROR.code, ex.code)
        assertSame(failure, ex.cause)
    }

    // =====================================================================
    // bulkMode / bulk / withTransaction
    // =====================================================================

    @Test
    void bulkModeStoresTheOptions() {
        CoreEntityManager manager = manager()
        BulkOptions options = new BulkOptions()

        manager.bulkMode(options)

        assertSame(options, manager.bulkOptions)
        assertTrue(manager.isBulkMode())
    }

    @Test
    void bulkRunsTheClosureInBulkModeAndResetsTheOptions() {
        CoreEntityManager manager = manager()
        BulkOptions options = new BulkOptions()

        String result = manager.bulk(options,
                { manager.bulkOptions == options ? 'done' : 'wrong' } as Callable<String>)

        assertEquals('done', result)
        assertNull(manager.bulkOptions)
        assertFalse(manager.isBulkMode())
    }

    @Test
    void withTransactionOpensTheOutermostScopeAndFlushesOnExit() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        List<Boolean> scopes = []
        List<Integer> depths = []
        ObjectId transactionId = null

        String result = manager.withTransaction(false, {
            scopes.add(manager.transactionScope)
            depths.add(manager.scopeDepth)
            transactionId = manager.transactionContext.transactionId
            repositoryManager.insert(entity('A'))
            'result'
        } as Callable<String>)

        assertEquals('result', result)
        assertEquals([true], scopes)
        assertEquals([1], depths)
        assertNotNull(transactionId)
        assertEquals(transactionId, manager.transactionContext.transactionId)
        assertFalse(manager.transactionScope)
        assertEquals(0, manager.scopeDepth)
        assertTrue(repositoryManager.trackedInserts.isEmpty())
        assertTrue(manager.repositories.isEmpty())
    }

    @Test
    void withTransactionIncreasesTheScopeDepthForNestedCalls() {
        CoreEntityManager manager = manager()
        List<Integer> depths = []
        List<BulkOptions> bulkOptionsAfterInner = []

        manager.withTransaction(false, {
            depths.add(manager.scopeDepth)
            manager.withTransaction(false, {
                depths.add(manager.scopeDepth)
                'inner'
            } as Callable<String>)
            bulkOptionsAfterInner.add(manager.bulkOptions)
            'outer'
        } as Callable<String>)

        assertEquals([1, 2], depths)
        assertNull(bulkOptionsAfterInner[0])
        assertEquals(0, manager.scopeDepth)
    }

    @Test
    void withTransactionRecordsTheErrorAndRollsBackTheOutermostScope() {
        CoreEntityManager manager = manager()
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repoMock('repoA'))
        repositoryManager.insert(entity('A'))
        RuntimeException failure = new IllegalStateException('closure failed')

        RuntimeException thrown = assertThrows(RuntimeException) {
            manager.withTransaction(false, { throw failure } as Callable<String>)
        }

        assertSame(failure, thrown)
        assertSame(failure, manager.lastTransactionError)
        assertEquals(0, manager.scopeDepth)
        assertFalse(manager.transactionScope)
        assertTrue(repositoryManager.trackedInserts.isEmpty())
    }

    // =====================================================================
    // addSubmitEvents / submitEvents
    // =====================================================================

    @Test
    void addSubmitEventsDelegatesToEveryRepositoryManager() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repository)
        repositoryManager.insert(entity('A'))
        when(repository.hasActiveEvents(any(MapExt), any(TransactionContext)))
                .thenReturn(new Pair<Boolean, Boolean>(false, true))

        manager.addSubmitEvents(manager.transactionContext)

        assertEquals(['A'] as Set, repositoryManager.submitEvents)
    }

    @Test
    void submitEventsDelegatesToEveryRepositoryManager() {
        CoreEntityManager manager = manager()
        EntityRepository repository = repoMock('repoA')
        CoreRepositoryManager repositoryManager = manager.repositoryManager(repository)
        repositoryManager.put(entity('A'), null)
        repositoryManager.submitEvents.add('A')
        when(repository.hasActiveEvents(any(MapExt), any(TransactionContext)))
                .thenReturn(new Pair<Boolean, Boolean>(false, true))

        manager.submitEvents(manager.transactionContext)

        verify(repository).fireEvents(eq(['A'] as List<Object>), eq(manager.transactionContext))
        assertTrue(repositoryManager.submitEvents.isEmpty())
    }

    // =====================================================================
    // tracked sub-entities
    // =====================================================================

    @Test
    void trackSubEntityIndexesEntitiesByTheirParentReference() {
        CoreEntityManager manager = manager()
        DslObject root = DslTestModels.namedFkModel()
        DslObject itemMeta = DslTestModels.namedFkItemMeta(root)
        Map<String, Object> entity = [customName: 'P1', fk: 'ignored', note: 'n'] as Map<String, Object>

        manager.trackSubEntity('items', entity, itemMeta)

        assertTrue(manager.isTrackedSubEntities())
        assertEquals([entity], manager.getTrackedSubEntities('items', 'P1'))
        assertEquals([], manager.getTrackedSubEntities('items', 'other'))
        assertNull(manager.getTrackedSubEntities('unknown', 'P1'))
    }

    @Test
    void trackSubEntityAppendsToTheBucketOfTheSameParent() {
        CoreEntityManager manager = manager()
        DslObject root = DslTestModels.namedFkModel()
        DslObject itemMeta = DslTestModels.namedFkItemMeta(root)
        Map<String, Object> first = [customName: 'P1', note: 'first'] as Map<String, Object>
        Map<String, Object> second = [customName: 'P1', note: 'second'] as Map<String, Object>

        manager.trackSubEntity('items', first, itemMeta)
        manager.trackSubEntity('items', second, itemMeta)

        assertEquals([first, second], manager.getTrackedSubEntities('items', 'P1'))
    }

    @Test
    void initTrackedSubEntitiesPreparesEmptyBuckets() {
        CoreEntityManager manager = manager()

        manager.initTrackedSubEntities(['items'])

        assertTrue(manager.isTrackedSubEntities())
        assertEquals([], manager.getTrackedSubEntities('items', 'P1'))
        assertNull(manager.getTrackedSubEntities('unknown', 'P1'))
    }

    @Test
    void clearTrackedSubEntitiesDropsTheIndex() {
        CoreEntityManager manager = manager()
        manager.initTrackedSubEntities(['items'])

        manager.clearTrackedSubEntities()

        assertFalse(manager.isTrackedSubEntities())
        assertNull(manager.getTrackedSubEntities('items', 'P1'))
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static CoreEntityManager manager() {
        CoreTransactionContext tctx = new CoreTransactionContext()
        tctx.callerName = 'caller'
        CoreEntityManager manager = new CoreEntityManager()
        manager.transactionContext = tctx
        manager.entityRepositoryLimiter = new CoreEntityRepositoryLimiter(null)
        manager
    }

    private static EntityRepository repoMock(String name, String collection = 'coll') {
        EntityRepository repository = mock(EntityRepository)
        when(repository.getName()).thenReturn(name)
        when(repository.getCollectionName()).thenReturn(collection)
        when(repository.getBeanName()).thenReturn(name + 'Bean')
        when(repository.entityId(any(MapExt))).thenAnswer { invocation ->
            ((MapExt) invocation.getArgument(0)).get('code')
        }
        when(repository.hasActiveEvents(any(MapExt), any(TransactionContext)))
                .thenReturn(new Pair<Boolean, Boolean>(false, false))
        repository
    }

    private static EntityContext entityContext(EntityRepository repository, MapExt entity, MapExt root = null) {
        EntityContext ctx = mock(EntityContext)
        when(ctx.getRepository()).thenReturn(repository)
        when(ctx.getEntity()).thenReturn(entity)
        when(ctx.getRootEntity()).thenReturn(root)
        ctx
    }

    private static MapExt entity(String id) {
        MapExt entity = new MapExt(DslTestModels.projectModel())
        entity.put('code', id)
        entity
    }
}
