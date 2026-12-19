// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Traversable;
import com.mongodb.client.model.WriteModel;

import java.util.Collection;
import java.util.Set;

/**
 * Per-repository manager for the entity cache, tracking changes and committing bulk operations.
 *
 * <p>Created and cached by {@link EntityManager} for each {@link EntityRepository}.
 * Tracks entity originals via deep copy, manages sub-entity tracking, and accumulates
 * bulk write commands for later flush.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface RepositoryManager extends Traversable<MapExt> {

    /**
     * @return repository managed by this manager
     */
    EntityRepository getRepository();

    /**
     * Returns the entity from the cache by id.
     *
     * @param uniqueId entity id
     * @return cached entity, or {@code null} when not present
     */
    MapExt get(Object uniqueId);

    /**
     * Returns the entity projected to the given properties.
     *
     * @param uniqueId   entity id
     * @param projection properties to load
     * @return cached entity with the given projection
     */
    MapExt get(Object uniqueId, Set<String> projection);

    /**
     * @param uniqueId entity id
     * @return set of property names loaded for the entity
     */
    Set<String> projection(Object uniqueId);

    /**
     * Merges additional properties into the projection of an already cached entity.
     *
     * @param uniqueId   entity id
     * @param projection properties to add
     */
    void mergeProjection(Object uniqueId, Set<String> projection);

    /**
     * Checks whether all properties in the new projection are already loaded.
     *
     * @param uniqueId   entity id
     * @param newProjection properties to test
     * @return {@code true} when the new projection is already included
     */
    boolean projectionIncluded(Object uniqueId, Set<String> newProjection);

    /**
     * Returns the persisted (created/updated) entity from the cache.
     *
     * @param uniqueId entity id
     * @return persisted entity, or {@code null}
     */
    MapExt getPersisted(Object uniqueId);

    /**
     * Returns the entity from the cache using the id of the provided entity.
     *
     * @param entity entity whose id to use
     * @return cached entity, or {@code null}
     */
    MapExt cached(MapExt entity);

    /**
     * Returns the original (pre-change) value of the entity from the cache, or {@code null}.
     *
     * @param entity entity to look up
     * @return original entity value, or {@code null}
     */
    MapExt original(MapExt entity);

    /**
     * @param entity entity to test
     * @return {@code true} when the entity is new (not yet persisted)
     */
    boolean isNew(MapExt entity);

    /**
     * @param entity entity to test
     * @return {@code true} when the entity is marked for deletion
     */
    boolean isDeleted(MapExt entity);

    /**
     * Removes the entity from the cache.
     *
     * @param uniqueId entity id
     * @return the evicted entity, or {@code null}
     */
    MapExt evict(Object uniqueId);

    /**
     * Puts the entity into the cache with the given projection.
     *
     * @param entity     entity to cache
     * @param projection properties loaded for the entity
     * @return the cached entity
     */
    MapExt put(MapExt entity, Collection<String> projection);

    /**
     * Starts tracking changes on the entity, saving a deep-copy original.
     *
     * @param entity entity to track
     */
    void trackChanges(MapExt entity);

    /**
     * Marks the entity as new for the next flush.
     *
     * @param entity entity to mark as new
     */
    void trackNew(MapExt entity);

    /**
     * Starts tracking changes on the entity, saving an original limited to the given projection.
     *
     * <p>After calling this method the original version is available to compare new and original
     * values, enabling diff generation for the historical journal and update-size optimisation.</p>
     *
     * @param entity     entity to track
     * @param projection properties to include in the original
     * @return {@code true} when tracking was started
     */
    boolean trackChanges(MapExt entity, Collection<String> projection);

    /**
     * Rolls back all tracked changes for the given entity id.
     *
     * @param entityId entity id whose changes to roll back
     */
    void rollbackTracked(Object entityId);

    /**
     * Commits all accumulated changes to the cache.
     */
    void commit();

    /**
     * Flushes pending operations to a save point without committing.
     */
    void savepoint();

    /**
     * Rolls back uncommitted changes.
     */
    void rollback();

    /**
     * Clears all tracked entities and pending operations.
     */
    void clear();

    /**
     * Adds a bulk write command for later execution during flush.
     *
     * @param action     persistence action (create, update, delete)
     * @param command    database write command
     * @param entity     entity being written
     * @param collection target collection name
     */
    void addBulkCommand(EntityRepository.PersistAction action, WriteModel command, MapExt entity, String collection);

    /**
     * Adds the transaction context to the list of submit-events contexts.
     *
     * @param tctx transaction context to submit events for
     */
    void addSubmitEvents(TransactionContext tctx);

    /**
     * Submits accumulated events for the given transaction context.
     *
     * @param tctx transaction context whose events to submit
     */
    void submitEvents(TransactionContext tctx);

    /**
     * @return {@code true} when cached entities are returned without projection filtering
     */
    boolean isPreloadEntity();

    /**
     * Enables or disables preloading of full cached entities.
     *
     * @param value {@code true} to bypass projections and preload full entities
     */
    void setPreloadEntity(boolean value);

    /**
     * Returns the update column names for the given sub-collection.
     *
     * @param subColName sub-collection name
     * @return update column names
     */
    Set<String> getUpdateColumns(String subColName);
}
