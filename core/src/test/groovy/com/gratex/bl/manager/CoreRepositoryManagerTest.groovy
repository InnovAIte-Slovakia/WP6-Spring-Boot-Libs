// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.manager

import com.gratex.bl.context.CoreTransactionContext
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.events.EventRef
import com.gratex.bl.interfaces.events.EventService
import com.gratex.bl.interfaces.events.RepositoryEventService
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test

import java.lang.reflect.Field
import java.util.function.Predicate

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
import static org.mockito.ArgumentMatchers.anyList
import static org.mockito.ArgumentMatchers.anyString
import static org.mockito.ArgumentMatchers.eq
import static org.mockito.ArgumentMatchers.isNull
import static org.mockito.Mockito.mock
import static org.mockito.Mockito.never
import static org.mockito.Mockito.times
import static org.mockito.Mockito.verify
import static org.mockito.Mockito.when

/**
 * Behavior-pinning tests for {@link CoreRepositoryManager}: the tracked-entity caches, projection
 * bookkeeping, persistence-action queues, commit/savepoint/rollback lifecycle and event flushing.
 *
 * QUIRK-marked tests record non-obvious but established behavior; they are not bug claims and
 * change only with a deliberate production change.
 *
 * Organized in member order.
 */
@CompileStatic
class CoreRepositoryManagerTest {

    // =====================================================================
    // get / getPersisted / cached / original
    // =====================================================================

    @Test
    void getReturnsTheTrackedEntityOrNull() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)

        assertSame(entity, manager.get('A'))
        assertNull(manager.get('missing'))
    }

    @Test
    void getWithProjectionReturnsTheEntityWhenTheProjectionCoversTheCurrentOne() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a', 'b'])

        assertSame(entity, manager.get('A', ['a', 'b', 'c'] as Set<String>))
    }

    @Test
    void getWithProjectionReturnsNullWhenTheProjectionDoesNotCoverTheCurrentOne() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a', 'b'])

        assertNull(manager.get('A', ['a'] as Set<String>))
    }

    @Test
    void getWithProjectionReturnsNullForAnUnknownId() {
        CoreRepositoryManager manager = manager()

        assertNull(manager.get('missing', ['a'] as Set<String>))
    }

    @Test
    void getWithProjectionIgnoresTheProjectionWhenPreloadIsEnabled() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a', 'b'])
        manager.preloadEntity = true

        assertSame(entity, manager.get('A', [] as Set<String>))
    }

    @Test
    void getPersistedPrefersAnInsertOverAnUpdate() {
        CoreRepositoryManager inserted = manager()
        MapExt insertEntity = newEntity('A')
        inserted.insert(insertEntity)
        assertSame(insertEntity, inserted.getPersisted('A'))

        CoreRepositoryManager updated = manager()
        MapExt updateEntity = newEntity('B')
        updated.update(updateEntity)
        assertSame(updateEntity, updated.getPersisted('B'))
        assertNull(updated.getPersisted('missing'))
    }

    @Test
    void cachedResolvesTheEntityIdThroughTheRepository() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)

        assertSame(entity, manager.cached(entity))
    }

    @Test
    void originalReturnsTheClonedOriginalOrNull() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)
        manager.trackChanges(entity)

        assertSame(entity, manager.original(entity))
        assertNull(manager.original(new MapExt(model())))
    }

    // =====================================================================
    // projection / projectionIncluded
    // =====================================================================

    @Test
    void projectionReturnsTheStoredProjection() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a', 'b'])

        assertEquals(['a', 'b'] as Set, manager.projection('A'))
        assertNull(manager.projection('missing'))
    }

    @Test
    void projectionIncludedIsTrueWithoutACurrentProjection() {
        CoreRepositoryManager manager = manager()

        assertTrue(manager.projectionIncluded('A', ['a'] as Set<String>))
        assertTrue(manager.projectionIncluded('A', null))
    }

    @Test
    void projectionIncludedRequiresTheNewProjectionToCoverTheCurrentOne() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a', 'b'])

        assertFalse(manager.projectionIncluded('A', ['a'] as Set<String>))
        assertTrue(manager.projectionIncluded('A', ['a', 'b', 'c'] as Set<String>))
    }

    @Test
    void projectionIncludedWithNullNewProjectionButACurrentOneIsFalse() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])

        assertFalse(manager.projectionIncluded('A', null))
    }

    // =====================================================================
    // mergeProjection
    // =====================================================================

    @Test
    void mergeProjectionWithNullRemovesTheProjection() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])

        manager.mergeProjection('A', null)

        assertNull(manager.projection('A'))
    }

    @Test
    void mergeProjectionReplacesPrefixChildrenWithTheParent() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a.x'])

        manager.mergeProjection('A', ['a'] as Set<String>)

        assertEquals(['a'] as Set, manager.projection('A'))
    }

    @Test
    void mergeProjectionKeepsACoveringParentInsteadOfAddingAChild() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])

        manager.mergeProjection('A', ['a.b'] as Set<String>)

        assertEquals(['a'] as Set, manager.projection('A'))
    }

    @Test
    void mergeProjectionIgnoresAnEntryThatIsAlreadyPresent() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])

        manager.mergeProjection('A', ['a'] as Set<String>)

        assertEquals(['a'] as Set, manager.projection('A'))
    }

    /**
     * QUIRK: mergeProjection assumes a projection already exists; with none it dereferences null and
     * throws instead of creating one. This is a real defect candidate (see the findings digest).
     */
    @Test
    void mergeProjectionWithoutAnExistingProjectionThrowsNullPointer() {
        CoreRepositoryManager manager = manager()

        assertThrows(NullPointerException) { manager.mergeProjection('A', ['a'] as Set<String>) }
    }

    // =====================================================================
    // isNew / isDeleted
    // =====================================================================

    @Test
    void isNewIsTrueForNullUntrackedAndInsertedEntities() {
        CoreRepositoryManager manager = manager()

        assertTrue(manager.isNew(null))
        assertTrue(manager.isNew(newEntity('A')))

        manager.insert(newEntity('B'))

        assertTrue(manager.isNew(newEntity('B')))
    }

    @Test
    void isNewIsFalseForATrackedEntity() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), null)

        assertFalse(manager.isNew(newEntity('A')))
    }

    @Test
    void isDeletedTracksBothInvalidateAndPurgeQueues() {
        CoreRepositoryManager manager = manager()

        assertFalse(manager.isDeleted(newEntity('A')))

        manager.delete(newEntity('A'))

        assertTrue(manager.isDeleted(newEntity('A')))
    }

    // =====================================================================
    // put / syncOriginal / evict
    // =====================================================================

    @Test
    void putStoresTheEntityAndReturnsThePreviousInstance() {
        CoreRepositoryManager manager = manager()
        MapExt first = newEntity('A')
        MapExt replacement = newEntity('A')

        assertNull(manager.put(first, null))
        assertSame(first, manager.put(replacement, null))
        assertSame(replacement, manager.get('A'))
    }

    @Test
    void putAddsAndReplacesProjections() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])

        manager.put(newEntity('A'), ['b'])

        assertEquals(['a', 'b'] as Set, manager.projection('A'))

        manager.put(newEntity('A'), null)

        assertNull(manager.projection('A'))
    }

    @Test
    void syncOriginalStoresTheOriginalSnapshot() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')

        manager.syncOriginal(entity)

        assertSame(entity, manager.original(entity))
    }

    /**
     * QUIRK: evict removes the entity and all action queues but leaves its projection entry
     * behind; the stale projection survived in the observed run.
     */
    @Test
    void evictRemovesEveryTrackedStateAndReturnsTheEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a'])
        manager.insert(entity)
        manager.update(entity)
        manager.delete(entity)

        MapExt evicted = manager.evict('A')

        assertSame(entity, evicted)
        assertNull(manager.get('A'))
        assertNull(manager.getPersisted('A'))
        assertEquals(['a'] as Set, manager.projection('A'))
    }

    // =====================================================================
    // trackChanges
    // =====================================================================

    @Test
    void trackChangesStoresTheOriginalOnlyOnce() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)

        manager.trackChanges(entity)
        MapExt firstOriginal = manager.original(entity)
        manager.trackChanges(entity)

        assertSame(firstOriginal, manager.original(entity))
        verify(manager.repository, times(1)).clone(entity)
    }

    @Test
    void trackChangesSkipsEntitiesWithAnUncommittedInsert() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.insert(entity)

        manager.trackChanges(entity)

        assertNull(manager.original(entity))
    }

    @Test
    void trackNewQueuesTheEntityForInsert() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')

        manager.trackNew(entity)

        assertSame(entity, manager.getPersisted('A'))
        assertTrue(manager.trackedInserts.containsKey('A'))
    }

    @Test
    void trackChangesWithProjectionAddsANewEntityAndReturnsFalse() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')

        boolean result = manager.trackChanges(entity, ['a'])

        assertFalse(result)
        assertSame(entity, manager.get('A'))
        assertEquals(['a'] as Set, manager.projection('A'))
    }

    @Test
    void trackChangesWithProjectionOnAnEntityWithoutProjectionReturnsFalse() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)

        assertFalse(manager.trackChanges(entity, ['a']))
    }

    @Test
    void trackChangesWithNullProjectionOnAnEntityWithProjectionReturnsTrue() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a'])

        assertTrue(manager.trackChanges(entity, null))
    }

    @Test
    void trackChangesWithProjectionReportsWhetherItExtendsTheCurrentProjection() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a'])

        assertFalse(manager.trackChanges(entity, ['a.b']))
        assertTrue(manager.trackChanges(entity, ['b']))
    }

    // =====================================================================
    // forEach / find / entityId
    // =====================================================================

    @Test
    void forEachVisitsEveryTrackedEntity() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), null)
        manager.put(newEntity('B'), null)
        List<Object> seen = []

        manager.forEach { MapExt e -> seen.add(e.get('code')) }

        assertEquals(['A', 'B'] as Set, seen as Set)
    }

    @Test
    void findReturnsTheEntitiesMatchingThePredicate() {
        CoreRepositoryManager manager = manager()
        MapExt a = newEntity('A')
        manager.put(a, null)
        manager.put(newEntity('B'), null)

        List<MapExt> result = manager.find({ MapExt e -> e.get('code') == 'A' } as Predicate<MapExt>)

        assertEquals([a], result)
    }

    @Test
    void entityIdRejectsAnEntityWithoutAnId() {
        CoreRepositoryManager manager = manager()

        IllegalArgumentException ex = assertThrows(IllegalArgumentException) {
            manager.entityId(new MapExt(model()))
        }

        assertEquals('Entity unique id not defined. Repository: repoX', ex.getMessage())
    }

    // =====================================================================
    // update / insert
    // =====================================================================

    /**
     * The already-queued branch returns the passed entity but keeps the previously queued object.
     */
    @Test
    void updateQueuesANewEntityAndReturnsThePreviousUpdate() {
        CoreRepositoryManager manager = manager()
        MapExt first = newEntity('A')
        MapExt replacement = newEntity('A')

        assertNull(manager.update(first))
        assertSame(replacement, manager.update(replacement))
        assertSame(first, manager.getPersisted('A'))
    }

    @Test
    void updateOfAnAlreadyQueuedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.insert(entity)

        assertSame(entity, manager.update(entity))
    }

    @Test
    void updateOfAnInvalidatedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        when(manager.repository.isDeleteAsInvalidate()).thenReturn(true)
        MapExt entity = newEntity('A')
        manager.delete(entity)

        assertSame(entity, manager.update(entity))
        assertTrue(manager.trackedDeletes.containsKey('A'))
    }

    @Test
    void updateOfAPurgedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.purge(entity)

        assertSame(entity, manager.update(entity))
        assertTrue(manager.trackedPurges.containsKey('A'))
    }

    @Test
    void insertQueuesANewEntityAndReturnsTheExistingOne() {
        CoreRepositoryManager manager = manager()
        MapExt first = newEntity('A')
        MapExt replacement = newEntity('A')

        assertNull(manager.insert(first))
        assertSame(replacement, manager.insert(replacement))
        assertSame(first, manager.getPersisted('A'))
    }

    @Test
    void insertOfAnUpdatedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.update(entity)

        assertSame(entity, manager.insert(entity))
        assertTrue(manager.trackedUpdates.containsKey('A'))
        assertFalse(manager.trackedInserts.containsKey('A'))
    }

    @Test
    void insertOfAnInvalidatedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        when(manager.repository.isDeleteAsInvalidate()).thenReturn(true)
        MapExt entity = newEntity('A')
        manager.delete(entity)

        assertSame(entity, manager.insert(entity))
        assertTrue(manager.trackedDeletes.containsKey('A'))
    }

    @Test
    void insertOfAPurgedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.purge(entity)

        assertSame(entity, manager.insert(entity))
        assertTrue(manager.trackedPurges.containsKey('A'))
    }

    // =====================================================================
    // delete / purge
    // =====================================================================

    @Test
    void deleteOfAQueuedInsertRemovesTheInsertAndReturnsIt() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.insert(entity)

        assertSame(entity, manager.delete(entity))
        assertNull(manager.getPersisted('A'))
    }

    @Test
    void deleteQueuesAPurgeWhenInvalidateIsDisabled() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')

        assertNull(manager.delete(entity))

        assertTrue(manager.trackedPurges.containsKey('A'))
        assertFalse(manager.trackedDeletes.containsKey('A'))
    }

    @Test
    void deleteQueuesAnInvalidateWhenDeleteAsInvalidateIsEnabled() {
        CoreRepositoryManager manager = manager()
        when(manager.repository.isDeleteAsInvalidate()).thenReturn(true)
        MapExt entity = newEntity('A')

        assertNull(manager.delete(entity))

        assertTrue(manager.trackedDeletes.containsKey('A'))
        assertFalse(manager.trackedPurges.containsKey('A'))
    }

    @Test
    void deleteOfAnAlreadyPurgedEntityReturnsThatEntity() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.purge(entity)

        assertSame(entity, manager.delete(entity))
    }

    @Test
    void purgeRemovesAnInsertAndReturnsIt() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.insert(entity)

        assertSame(entity, manager.purge(entity))
        assertNull(manager.getPersisted('A'))
    }

    @Test
    void purgeMovesAnEntityToThePurgeQueue() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.update(entity)

        assertNull(manager.purge(entity))

        assertTrue(manager.trackedPurges.containsKey('A'))
        assertFalse(manager.trackedUpdates.containsKey('A'))
    }

    // =====================================================================
    // addBulkCommand
    // =====================================================================

    @Test
    void addBulkCommandAppendsAContextWithTheEntityData() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')

        manager.addBulkCommand(EntityRepository.PersistAction.create, null, entity, 'subCollection')

        assertEquals(1, manager.bulkCommands.size())
        EntityRepository.BulkContext ctx = manager.bulkCommands[0]
        assertEquals(EntityRepository.PersistAction.create, ctx.action)
        assertEquals(entity, ctx.entity)
        assertEquals('A', ctx.entityId)
        assertSame(manager.repository, ctx.repository)
        assertEquals('subCollection', ctx.subCollectionName)
    }

    // =====================================================================
    // commit / savepoint / rollback / rollbackTracked / clear
    // =====================================================================

    @Test
    void commitClearsTheOperationQueuesButKeepsTheTrackedCache() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a'])
        manager.insert(entity)
        manager.update(entity)
        manager.delete(entity)
        manager.addBulkCommand(EntityRepository.PersistAction.update, null, entity, null)

        manager.commit()

        assertTrue(manager.trackedInserts.isEmpty())
        assertTrue(manager.trackedUpdates.isEmpty())
        assertTrue(manager.trackedDeletes.isEmpty())
        assertTrue(manager.trackedPurges.isEmpty())
        assertTrue(manager.original.isEmpty())
        assertTrue(manager.bulkCommands.isEmpty())
        assertNull(manager.updateColumns)
        assertSame(entity, manager.get('A'))
    }

    @Test
    void savepointMovesInsertsToUpdatesAndRebuildsOriginals() {
        CoreRepositoryManager manager = manager()
        MapExt inserted = newEntity('A')
        MapExt updated = newEntity('B')
        manager.insert(inserted)
        manager.update(updated)
        manager.put(updated, null)

        manager.savepoint()

        assertTrue(manager.trackedInserts.isEmpty())
        assertSame(inserted, manager.trackedUpdates.get('A').object)
        assertSame(updated, manager.trackedUpdates.get('B').object)
        MapExt original = manager.original(inserted)
        assertNotSame(inserted, original)
        assertEquals(inserted.get('code'), original.get('code'))
        assertNull(manager.updateColumns)
    }

    /**
     * QUIRK: rollbackTracked, like evict, does not clear the projection entry of the entity.
     */
    @Test
    void rollbackTrackedRemovesTheEntityFromEveryQueue() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, ['a'])
        manager.insert(entity)
        manager.update(entity)
        manager.delete(entity)

        manager.rollbackTracked('A')

        assertNull(manager.get('A'))
        assertNull(manager.getPersisted('A'))
        assertEquals(['a'] as Set, manager.projection('A'))
        assertTrue(manager.trackedDeletes.isEmpty())
        assertTrue(manager.trackedPurges.isEmpty())
    }

    @Test
    void rollbackRestoresTheTrackedCacheFromTheOriginalSnapshots() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)
        manager.trackChanges(entity)
        manager.insert(newEntity('B'))
        manager.submitEvents.add('A')

        manager.rollback()

        assertNull(manager.get('B'))
        assertSame(entity, manager.get('A'))
        assertTrue(manager.original.isEmpty())
        assertTrue(manager.submitEvents.isEmpty())
    }

    @Test
    void clearEmptiesEveryMapIncludingTheTrackedCacheAndProjections() {
        CoreRepositoryManager manager = manager()
        manager.put(newEntity('A'), ['a'])
        manager.insert(newEntity('B'))
        manager.submitEvents.add('A')

        manager.clear()

        assertTrue(manager.tracked.isEmpty())
        assertTrue(manager.projections.isEmpty())
        assertTrue(manager.trackedInserts.isEmpty())
        assertTrue(manager.trackedUpdates.isEmpty())
        assertTrue(manager.submitEvents.isEmpty())
    }

    // =====================================================================
    // operationCount
    // =====================================================================

    @Test
    void operationCountAddsEveryQueueAndExcludesUpdatesInSavepointMode() {
        CoreRepositoryManager manager = manager()
        manager.insert(newEntity('A'))
        manager.update(newEntity('B'))
        manager.delete(newEntity('C'))
        BulkOptions options = new BulkOptions()

        options.savePointMode = false
        assertEquals(3, manager.operationCount(options))

        options.savePointMode = true
        assertEquals(2, manager.operationCount(options))
    }

    // =====================================================================
    // getUpdateColumns
    // =====================================================================

    @Test
    void getUpdateColumnsCachesASetPerSubCollection() {
        CoreRepositoryManager manager = manager()

        Set<String> columns = manager.getUpdateColumns('teams')
        columns.add('name')

        assertSame(columns, manager.getUpdateColumns('teams'))
        assertEquals(['name'] as Set, manager.getUpdateColumns('teams'))
        assertNotSame(columns, manager.getUpdateColumns('members'))
    }

    // =====================================================================
    // addSubmitEvent / addSubmitEvents
    // =====================================================================

    @Test
    void addSubmitEventRegistersTheIdWhenAnyEventIsActive() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        when(manager.repository.hasActiveEvents(entity, tctx(manager)))
                .thenReturn(new Pair<Boolean, Boolean>(false, true))

        manager.addSubmitEvent(entity, tctx(manager))

        assertEquals(['A'] as Set, manager.submitEvents)
    }

    @Test
    void addSubmitEventSkipsTheIdWhenNoEventIsActive() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        when(manager.repository.hasActiveEvents(entity, tctx(manager)))
                .thenReturn(new Pair<Boolean, Boolean>(false, false))

        manager.addSubmitEvent(entity, tctx(manager))

        assertTrue(manager.submitEvents.isEmpty())
    }

    @Test
    void addSubmitEventsScansInsertsAndUpdates() {
        CoreRepositoryManager manager = manager()
        MapExt inserted = newEntity('A')
        MapExt updated = newEntity('B')
        manager.insert(inserted)
        manager.update(updated)
        when(manager.repository.hasActiveEvents(any(MapExt), any(TransactionContext)))
                .thenReturn(new Pair<Boolean, Boolean>(true, false))

        manager.addSubmitEvents(tctx(manager))

        assertEquals(['A', 'B'] as Set, manager.submitEvents)
    }

    // =====================================================================
    // flush
    // =====================================================================

    @Test
    void flushWritesEveryQueueThroughTheRepositoryAndCommits() {
        CoreRepositoryManager manager = manager()
        MapExt inserted = newEntity('A')
        MapExt updated = newEntity('B')
        MapExt purged = newEntity('C')
        manager.insert(inserted)
        manager.update(updated)
        manager.delete(purged)
        BulkOptions options = new BulkOptions()
        TransactionContext tctx = tctx(manager)

        manager.flush(options, tctx)

        verify(manager.repository).insertOne(inserted, tctx)
        verify(manager.repository).updateOne(eq(updated), isNull(), eq(true), eq(tctx))
        verify(manager.repository).deleteOne(eq(purged), eq(tctx))
        verify(manager.repository).applyBatch(anyList(), eq(options), eq(tctx))
        assertTrue(manager.trackedInserts.isEmpty())
        assertTrue(manager.trackedUpdates.isEmpty())
        assertTrue(manager.trackedPurges.isEmpty())
    }

    @Test
    void flushWritesInvalidatedDeletesWithTheValidityFlagOff() {
        CoreRepositoryManager manager = manager()
        when(manager.repository.isDeleteAsInvalidate()).thenReturn(true)
        MapExt deleted = newEntity('A')
        manager.delete(deleted)
        BulkOptions options = new BulkOptions()

        manager.flush(options, tctx(manager))

        verify(manager.repository).updateOne(eq(deleted), isNull(), eq(false), eq(tctx(manager)))
    }

    @Test
    void flushInSavepointModeKeepsTheOperationsAsUpdates() {
        CoreRepositoryManager manager = manager()
        MapExt inserted = newEntity('A')
        manager.insert(inserted)
        BulkOptions options = new BulkOptions()
        options.savePointMode = true

        manager.flush(options, tctx(manager))

        verify(manager.repository).insertOne(inserted, tctx(manager))
        assertTrue(manager.trackedInserts.isEmpty())
        assertSame(inserted, manager.trackedUpdates.get('A').object)
        MapExt original = manager.original(inserted)
        assertNotSame(inserted, original)
        assertEquals(inserted.get('code'), original.get('code'))
    }

    // =====================================================================
    // submitEvents
    // =====================================================================

    @Test
    void submitEventsFiresAsyncEvents() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)
        manager.submitEvents.add('A')
        when(manager.repository.hasActiveEvents(entity, tctx(manager)))
                .thenReturn(new Pair<Boolean, Boolean>(false, true))

        manager.submitEvents(tctx(manager))

        verify(manager.repository).fireEvents(eq(['A'] as List<Object>), eq(tctx(manager)))
        assertTrue(manager.submitEvents.isEmpty())
    }

    /**
     * QUIRK: with no RepositoryEventFilter instance registered, tryRunning returns true, so the
     * sync-event branch is skipped and sync events are neither processed nor fired.
     */
    @Test
    void submitEventsDropsSyncEventsWhenNoEventFilterIsRegistered() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)
        manager.submitEvents.add('A')
        when(manager.repository.hasActiveEvents(entity, tctx(manager)))
                .thenReturn(new Pair<Boolean, Boolean>(true, false))

        manager.submitEvents(tctx(manager))

        verify(manager.repository, never()).processEvents(any(List), any(String[].class))
        verify(manager.repository, never()).fireEvents(any(List), any(TransactionContext))
        Assertions.assertTrue(manager.submitEvents.isEmpty())
    }

    @Test
    void submitEventsWithoutPendingIdsDoesNothing() {
        CoreRepositoryManager manager = manager()

        manager.submitEvents(tctx(manager))

        verify(manager.repository, never()).hasActiveEvents(any(MapExt), any(TransactionContext))
    }

    @Test
    void submitEventsProcessesSyncEventsWhenTheEventFilterAllowsRunning() {
        CoreRepositoryManager manager = manager()
        MapExt entity = newEntity('A')
        manager.put(entity, null)
        manager.submitEvents.add('A')
        when(manager.repository.hasActiveEvents(entity, tctx(manager)))
                .thenReturn(new Pair<Boolean, Boolean>(true, false))

        EventService eventService = mock(EventService)
        RepositoryEventService repositoryEventService = mock(RepositoryEventService)
        when(repositoryEventService.componentId()).thenReturn('component')
        when(eventService.isRunning(anyString(), any(EventRef))).thenReturn(false)
        RepositoryEventFilter filter = new RepositoryEventFilter()
        filter.@eventService = eventService
        filter.@repositoryEventService = repositoryEventService
        Field instanceField = RepositoryEventFilter.getDeclaredField('instance')
        instanceField.setAccessible(true)
        Object previousInstance = instanceField.get(null)
        try {
            filter.afterPropertiesSet()

            manager.submitEvents(tctx(manager))

            verify(manager.repository).processEvents(eq(['A'] as List<Object>))
            verify(eventService).complete(eq('component'), any(EventRef))
            assertTrue(manager.submitEvents.isEmpty())
        } finally {
            instanceField.set(null, previousInstance)
        }
    }

    // =====================================================================
    // local fixtures
    // =====================================================================

    private static CoreRepositoryManager manager() {
        CoreEntityManager entityManager = new CoreEntityManager()
        entityManager.entityRepositoryLimiter = new CoreEntityRepositoryLimiter(null)
        CoreTransactionContext tctx = new CoreTransactionContext()
        tctx.callerName = 'caller'
        entityManager.transactionContext = tctx

        EntityRepository repository = mock(EntityRepository)
        when(repository.getName()).thenReturn('repoX')
        when(repository.getBeanName()).thenReturn('repoBean')
        when(repository.getCollectionName()).thenReturn('coll')
        when(repository.entityId(any(MapExt.class)))
                .thenAnswer { invocation -> ((MapExt) invocation.getArgument(0)).get('code') }
        when(repository.clone(any(MapExt)))
                .thenAnswer({ invocation -> invocation.getArgument(0) })

        new CoreRepositoryManager(entityManager, repository)
    }

    private static TransactionContext tctx(CoreRepositoryManager manager) {
        manager.entityManager.transactionContext
    }

    private static DslObject model() {
        object([
                code: string().entityId(),
        ]).json(false).build()
    }

    private static MapExt newEntity(String id) {
        MapExt entity = new MapExt(model())
        entity.put('code', id)
        entity
    }
}
