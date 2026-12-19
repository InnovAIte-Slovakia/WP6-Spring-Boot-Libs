// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.DynamicContext;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Traversable;
import com.mongodb.client.ClientSession;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;

// https://docs.oracle.com/javaee/7/api/javax/persistence/EntityManager.html

/**
 * Transaction scoped entity manager over the entity cache.
 *
 * <p>Write operations ({@link #insert}, {@link #update}, {@link #delete}, {@link #purge}) only
 * append to an internal queue; physical writes are executed later by {@link #flush()} when the
 * transaction is flushed. Read operations such as {@link #find} see the entities cached for the
 * current transaction context.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface EntityManager extends Traversable<MapExt> {

    /**
     * Returns the repository manager of the given repository, creating it on first use.
     *
     * @param repo repository to manage
     * @return repository manager of that repository
     */
    RepositoryManager repositoryManager(EntityRepository repo);

    /**
     * Queues an insert of the entity of the context.
     *
     * <p>The operation is not persisted immediately; it is written when the transaction is
     * flushed.</p>
     *
     * @param ctx entity context
     */
    void insert(EntityContext ctx);

    /**
     * Queues an update of the entity of the context.
     *
     * <p>The operation is not persisted immediately; it is written when the transaction is
     * flushed.</p>
     *
     * @param ctx entity context
     */
    void update(EntityContext ctx);

    /**
     * Queues a business delete of the entity of the context, i.e. closes its validity interval.
     *
     * <p>The operation is not persisted immediately; it is written when the transaction is
     * flushed.</p>
     *
     * @param ctx entity context
     */
    void delete(EntityContext ctx);

    /**
     * Queues a physical removal of the entity of the context from the database.
     *
     * <p>The operation is not persisted immediately; it is written when the transaction is
     * flushed.</p>
     *
     * @param ctx entity context
     */
    void purge(EntityContext ctx);

    /**
     * Searches the entities cached in the current transaction context that match the filter.
     *
     * @param repo   repository to search
     * @param filter BSON filter, or {@code null} to match all cached entities
     * @return matching entities; an empty list when none match
     */
    List<MapExt> find(EntityRepository repo, Object filter);

    /**
     * Discards the uncommitted state after a rollback.
     *
     * @param e exception that caused the rollback
     */
    void rollback(Exception e);

    /**
     * Flushes all unsaved writes to the database and clears the cache.
     */
    void flush();

    /**
     * Flushes all unsaved writes to the database but keeps the cache, so the flushed state becomes
     * the new baseline.
     */
    void savepoint();

    /**
     * Runs the closure in bulk mode with the given options.
     *
     * @param options bulk options of the scope
     * @param closure code executed in bulk mode
     * @param <T>     result type
     * @return closure result
     */
    <T> T bulk(BulkOptions options, Callable<T> closure);

    /**
     * Runs the closure inside a transaction scope and flushes the pending writes afterward.
     *
     * @param bulkMode {@code true} to run in bulk mode
     * @param closure  code executed in the transaction scope
     * @param <X>      result type
     * @return closure result
     */
    <X> X withTransaction(boolean bulkMode, Callable<X> closure);

    /**
     * @return bulk options of the current scope, or {@code null} when bulk mode is not enabled
     */
    BulkOptions getBulkOptions();

    /**
     * @return {@code true} when the transaction runs in bulk mode
     */
    boolean isBulkMode();

    /**
     * Clears unsaved operations in case of an exception to prepare the manager for the next usage.
     */
    void clear();

    /**
     * Runs the closure in a client scope with the given isolation level.
     *
     * @param isolationLevel isolation level of the scope
     * @param closure        code executed in the scope
     * @param <V>            result type
     * @return closure result
     */
    <V> V withScope(int isolationLevel, Function<ClientSession, V> closure);

    /**
     * Looks for a snapshot of the entity in another repository manager backed by the same
     * collection and, when found, registers it as the original state of the target repository.
     *
     * @param targetRepo repository whose manager should receive the original state
     * @param entity     entity to look up
     * @return original entity snapshot when one was found, otherwise {@code null}
     */
    MapExt trackOriginalEntityByCollection(EntityRepository targetRepo, MapExt entity);

    /**
     * @return {@code true} when a transaction scope is active on the current thread
     */
    boolean isTransactionScope();

    /**
     * Marks whether a transaction scope is active on the current thread.
     *
     * @param enable {@code true} to mark the scope as active
     */
    void setTransactionScope(boolean enable);

    /**
     * @return cache scoped on the primary entity
     */
    DynamicContext getCache();

    /**
     * Replaces the entity cache with a new empty instance; called internally.
     */
    void initCache();

    /**
     * Submits the events gathered for the given transaction context.
     *
     * @param tctx transaction context
     */
    void submitEvents(TransactionContext tctx);

    /**
     * @return {@code true} when sub-entity tracking is enabled
     */
    boolean isTrackedSubEntities();

    /**
     * Enables sub-entity tracking and pre-creates an empty parent-reference map for each eagerly
     * tracked collection.
     *
     * @param eagerSubCollections collections to start tracking eagerly
     */
    void initTrackedSubEntities(Collection<String> eagerSubCollections);

    /**
     * Adds a sub-entity to the tracking structure of its collection, grouped by the parent reference
     * resolved from the entity and model.
     *
     * @param collection sub-entity collection name
     * @param entity     sub-entity to track
     * @param model      model used to resolve the parent reference
     */
    void trackSubEntity(String collection, Map entity, DslObject model);

    /**
     * Disables sub-entity tracking and drops all tracked sub-entities.
     */
    void clearTrackedSubEntities();

    /**
     * Returns the tracked sub-entities of the given collection and parent reference.
     *
     * @param collection sub-entity collection name
     * @param parentRef  parent reference the sub-entities belong to
     * @return tracked sub-entities; {@code null} when tracking is disabled or the collection is not
     * tracked, an empty list when the parent has no tracked sub-entities
     */
    List<Map> getTrackedSubEntities(String collection, Object parentRef);

    /**
     * @return exception that escaped the last transaction block, or {@code null} when the last
     * transaction succeeded
     */
    Throwable getLastTransactionError();

    /**
     * @return {@code true} when repository managers created by this manager bypass projections and
     * return full cached entities
     */
    boolean isPreloadEntity();

    /**
     * Sets the preload flag propagated to repository managers created afterward.
     *
     * @param value {@code true} to bypass projections and preload full entities
     */
    void setPreloadEntity(boolean value);

    /**
     * @return client session associated with this manager, or {@code null} when none is set
     */
    ClientSession getSession();

    /**
     * Associates a client session with this manager.
     *
     * @param session session to use, or {@code null} to clear it
     */
    void setSession(ClientSession session);
}
