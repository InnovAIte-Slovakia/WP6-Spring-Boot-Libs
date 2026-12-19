// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.manager;

import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.BulkOptions;
import com.gratex.bl.interfaces.persistence.EntityManager;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.persistence.RepositoryManager;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.util.CloneUtils;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.utils.Pair;
import com.mongodb.client.model.WriteModel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Per repository tracking manager of one transaction: keeps the tracked/original entity caches,
 * projections and bulk commands, and drives commit, savepoint and rollback of a single repository.
 *
 * <p>{@code PMD.TooManyMethods} and {@code PMD.CyclomaticComplexity} are suppressed because the
 * class implements the whole {@link RepositoryManager} contract and aggregates the tracking state
 * of one repository; splitting it further would only spread one cohesive unit of state across
 * artificial collaborators.</p>
 */
@SuppressWarnings({"PMD.TooManyMethods", "PMD.CyclomaticComplexity"})
@Getter
@Setter
@NoArgsConstructor
public class CoreRepositoryManager implements RepositoryManager {

    /**
     * Logger of the repository manager, named after the {@link EntityManager} interface.
     */
    protected static Logger log = LoggerFactory.getLogger(EntityManager.class);

    /**
     * Columns to update per sub-collection; created lazily by
     * {@link #getUpdateColumns(String)} and reset on commit, savepoint, rollback and clear.
     */
    private Map<String, Set<String>> updateColumns;

    /**
     * Read cache of entities held by this manager, keyed by unique id.
     */
    private Map<Object, TrackedContext> tracked = new LinkedHashMap<>();

    /**
     * Snapshot of the entities as they were before changes, keyed by unique id.
     */
    private Map<Object, TrackedContext> original = new LinkedHashMap<>();

    /**
     * Entities queued for insert, keyed by unique id.
     */
    private Map<Object, TrackedContext> trackedInserts = new LinkedHashMap<>();

    /**
     * Entities queued for update, keyed by unique id.
     */
    private Map<Object, TrackedContext> trackedUpdates = new LinkedHashMap<>();

    /**
     * Entities queued for a business delete (validity close), keyed by unique id.
     */
    private Map<Object, TrackedContext> trackedDeletes = new LinkedHashMap<>();

    /**
     * Entities queued for physical removal, keyed by unique id.
     */
    private Map<Object, TrackedContext> trackedPurges = new LinkedHashMap<>();

    /**
     * Projection (set of loaded property names) per entity; an absent entry means the full entity is
     * loaded.
     */
    private Map<Object, Set<String>> projections = new LinkedHashMap<>();

    /**
     * Bulk commands queued for the next {@link #flush(BulkOptions, TransactionContext)}.
     */
    private List<EntityRepository.BulkContext> bulkCommands = new ArrayList<>();

    /**
     * When {@code true}, {@link #get(Object, Set)} ignores the projection and returns the entity.
     */
    private boolean preloadEntity;

    /**
     * Repository whose entities this manager tracks.
     */
    private EntityRepository repository;

    /**
     * Ids of entities with active events to submit, collected by {@link #addSubmitEvents}.
     */
    private Set<Object> submitEvents = new HashSet<>();

    /**
     * Entity manager owning this repository manager.
     */
    private CoreEntityManager entityManager;

    /**
     * Creates a manager for the given repository in the given entity manager.
     *
     * @param entityManager entity manager owning this repository manager
     * @param repository    repository whose entities are tracked
     */
    public CoreRepositoryManager(CoreEntityManager entityManager, EntityRepository repository) {
        this.entityManager = entityManager;
        this.repository = repository;
    }

    /**
     * Entity together with the optional stack trace of its creation point, used as the value of the
     * tracking maps.
     */
    @Getter
    @Setter
    public static class TrackedContext {

        /**
         * The tracked entity.
         */
        private MapExt object;

        /**
         * Stack trace of the creation point, or {@code null} when tracing is disabled.
         */
        private Exception creationStack;

        /**
         * Wraps the given entity and, when trace of object creation is enabled, records the current
         * stack trace.
         *
         * @param object entity to track
         */
        public TrackedContext(MapExt object) {
            this.object = object;

            if (ApplicationEnvironmentStatic.isTraceObjectCreation()) {
                creationStack = new Exception(object.toString());
            }
        }
    }

    /**
     * Logs every entity held in the tracking maps of this manager at error level, together with its
     * creation stack (when recorded).
     *
     * @param s context label added to every log line
     */
    public void trace(String s) {
        for (TrackedContext e : tracked.values()) {
            log.error("tracked:{}", s, e.getCreationStack());
        }
        for (TrackedContext e : original.values()) {
            log.error("original:{}", s, e.getCreationStack());
        }
        for (TrackedContext e : trackedInserts.values()) {
            log.error("trackedInserts:{}", s, e.getCreationStack());
        }
        for (TrackedContext e : trackedUpdates.values()) {
            log.error("trackedUpdates:{}", s, e.getCreationStack());
        }
        for (TrackedContext e : trackedDeletes.values()) {
            log.error("trackedDeletes:{}", s, e.getCreationStack());
        }
        for (TrackedContext e : trackedPurges.values()) {
            log.error("trackedPurges:{}", s, e.getCreationStack());
        }
    }

    /**
     * Returns the cached entity with the given id.
     *
     * @param uniqueId entity unique id
     * @return cached entity, or {@code null} when it is not cached
     */
    @Override
    public MapExt get(Object uniqueId) {
        TrackedContext context = tracked.get(uniqueId);
        return context != null ? context.getObject() : null;
    }

    /**
     * Returns the created or updated entity with the given id from the pending queues.
     *
     * @param uniqueId entity unique id
     * @return the queued inserted entity when present and truthy, otherwise the queued updated
     * entity, or {@code null} when neither exists
     */
    @Override
    public MapExt getPersisted(Object uniqueId) {
        TrackedContext insert = trackedInserts.get(uniqueId);
        MapExt inserted = insert != null ? insert.getObject() : null;
        if (MapUtils.isTruthy(inserted)) {
            return inserted;
        }
        TrackedContext update = trackedUpdates.get(uniqueId);
        return update != null ? update.getObject() : null;
    }

    /**
     * Returns the cached entity with the given id when the loaded projection satisfies the requested
     * projection.
     *
     * @param uniqueId   entity unique id
     * @param projection requested projection, or {@code null} for the full entity
     * @return cached entity, or {@code null} when it is not cached or the requested projection is not
     * covered (unless preloading is enabled, which bypasses the projection check)
     */
    public MapExt get(Object uniqueId, Set<String> projection) {
        TrackedContext context = tracked.get(uniqueId);
        MapExt entity = context != null ? context.getObject() : null;

        if (entity == null) {
            return null;
        }

        if (preloadEntity) {
            return entity;
        }

        if (!projectionIncluded(uniqueId, projection)) {
            return null;
        }

        return entity;
    }

    /**
     * Returns the cached entity whose id is taken from the given entity.
     *
     * @param entity entity whose id is used
     * @return cached entity, or {@code null} when it is not cached
     */
    @Override
    public MapExt cached(MapExt entity) {
        Object uniqueId = repository.entityId(entity);
        return get(uniqueId);
    }

    /**
     * Returns the original snapshot of the given entity.
     *
     * @param entity entity whose id is used
     * @return original snapshot, or {@code null} when the entity has no id or no original
     */
    @Override
    public MapExt original(MapExt entity) {
        Object uniqueId = repository.entityId(entity);
        if (uniqueId == null) {
            return null;
        }
        TrackedContext context = original.get(uniqueId);
        return context != null ? context.getObject() : null;
    }

    /**
     * @param entity entity to check
     * @return {@code true} when the entity is {@code null}, queued for insert, or not cached at all
     */
    @Override
    public boolean isNew(MapExt entity) {
        if (entity == null) {
            return true;
        }
        Object uniqueId = entityId(entity);
        return trackedInserts.containsKey(uniqueId) || !tracked.containsKey(uniqueId);
    }

    /**
     * @param entity entity to check
     * @return {@code true} when the entity is queued for a business delete or for physical removal
     */
    @Override
    public boolean isDeleted(MapExt entity) {
        Object uniqueId = entityId(entity);
        return trackedDeletes.containsKey(uniqueId) || trackedPurges.containsKey(uniqueId);
    }

    /**
     * Returns the projection loaded for the entity.
     *
     * @param uniqueId entity unique id
     * @return loaded projection, or {@code null} when the entity is not tracked or was loaded in full
     */
    @Override
    public Set<String> projection(Object uniqueId) {
        return projections.get(uniqueId);
    }

    /**
     * Checks whether the loaded projection covers the requested projection.
     *
     * @param uniqueId      entity unique id
     * @param newProjection requested projection, or {@code null} for the full entity
     * @return {@code true} when no projection is recorded (full entity loaded or entity untracked),
     * or every requested property is already in the loaded projection; {@code false}
     * otherwise
     */
    @Override
    public boolean projectionIncluded(Object uniqueId, Set<String> newProjection) {
        Set<String> currentProjection = projection(uniqueId);
        if (currentProjection == null) {
            return true;
        }

        if (newProjection == null) {
            return false;
        }

        Set<String> set = new HashSet<>(currentProjection);
        set.addAll(newProjection);

        return set.size() == newProjection.size();
    }

    /**
     * Merges a projection into the stored one.
     *
     * <p>A {@code null} projection means the full entity was loaded, so the stored projection is
     * removed. Otherwise, the stored child prefixes of each new property are dropped and the property
     * is ignored when a stored parent prefix already covers it.</p>
     *
     * @param uniqueId      entity unique id
     * @param newProjection projection to merge, or {@code null} when the full entity was loaded
     */
    @Override
    public void mergeProjection(Object uniqueId, Set<String> newProjection) {
        if (newProjection == null) {
            //case full entity loaded
            projections.remove(uniqueId);
            return;
        }

        Set<String> currentProjection = projection(uniqueId);
        for (String proj : newProjection) {
            if (currentProjection.contains(proj)) {
                continue;
            }
            currentProjection.removeIf(item -> item.startsWith(proj));
            if (currentProjection.stream().noneMatch(item -> proj.startsWith(item))) {
                currentProjection.add(proj);
            }
        }
    }

    /**
     * Removes the entity from every tracking map and from the cache, and decrements the entity limit
     * counter.
     *
     * @param uniqueId entity unique id
     * @return cached entity that was removed, or {@code null} when it was not cached
     */
    @Override
    public MapExt evict(Object uniqueId) {
        original.remove(uniqueId);
        trackedInserts.remove(uniqueId);
        trackedUpdates.remove(uniqueId);
        trackedDeletes.remove(uniqueId);
        trackedPurges.remove(uniqueId);
        entityManager.getEntityRepositoryLimiter().onEntityRemove(this.repository.getCollectionName(), 1);
        TrackedContext context = tracked.remove(uniqueId);
        return context != null ? context.getObject() : null;
    }

    /**
     * Puts the entity into the cache, updating the stored projection.
     *
     * <p>A non-null projection is merged into an existing projection or used as the new one; a
     * {@code null} projection marks the entity as fully loaded. The entity limit counter is
     * incremented only when the id was not cached before.</p>
     *
     * @param entity entity to cache
     * @param proj   loaded projection, or {@code null} for the full entity
     * @return previously cached entity with the same id, or {@code null} when there was none
     */
    @Override
    public MapExt put(MapExt entity, Collection<String> proj) {
        Object uniqueId = entityId(entity);
        if (proj != null) {
            Set<String> currentProjection = projection(uniqueId);
            if (currentProjection != null) {
                currentProjection.addAll(proj);
            } else {
                projections.put(uniqueId, new HashSet<>(proj));
            }
        } else {
            projections.remove(uniqueId);
        }

        TrackedContext previous = tracked.put(uniqueId, new TrackedContext(entity));
        MapExt prev = previous != null ? previous.getObject() : null;
        if (prev == null) {
            entityManager.getEntityRepositoryLimiter().onEntityAdd(
                    entityManager.getTransactionContext().getCallerName(),
                    this.repository.getCollectionName(),
                    1
            );
        }
        return prev;
    }

    /**
     * Stores the entity as its original snapshot.
     *
     * @param entity entity to store as original
     */
    public void syncOriginal(MapExt entity) {
        Object uniqueId = entityId(entity);
        original.put(uniqueId, new TrackedContext(entity));
    }

    /**
     * Captures the original snapshot of the entity when none is stored yet and the entity is not a
     * pending insert.
     *
     * @param entity entity whose original state should be captured
     */
    @Override
    public void trackChanges(MapExt entity) {
        Object uniqueId = entityId(entity);
        TrackedContext context = original.get(uniqueId);
        MapExt orig = context != null ? context.getObject() : null;
        if (orig == null && !trackedInserts.containsKey(uniqueId)) { // case entity has not uncommitted insert
            original.put(uniqueId, new TrackedContext(repository.clone(entity)));
        }
    }

    /**
     * Tracks a new entity, i.e. queues it for insert.
     *
     * @param entity entity to track
     */
    @Override
    public void trackNew(MapExt entity) {
        insert(entity);
    }

    /**
     * Tracks the entity as changed, caching it first when it is not cached yet, and reports whether
     * the loaded projection is sufficient for the requested one.
     *
     * @param entity     entity to track
     * @param projection requested projection, or {@code null} for the full entity
     * @return {@code false} when the entity was newly cached or is fully loaded, {@code true} when the
     * requested projection is {@code null} or is not fully covered by the loaded projection
     */
    @Override
    public boolean trackChanges(MapExt entity, Collection<String> projection) {
        Object uniqueId = entityId(entity);
        MapExt existing = get(uniqueId);

        if (existing == null) {
            put(entity, projection);
        }

        trackChanges(entity);

        if (existing == null) {
            return false;
        }

        Set<String> currentProjection = projections.get(uniqueId);
        if (currentProjection == null) {
            return false;
        }

        if (projection == null) {
            return true;
        }

        return projection.stream()
                .anyMatch(proj -> currentProjection.stream().noneMatch(item -> proj.startsWith(item)));
    }

    /**
     * Applies the given block to every cached entity.
     *
     * @param block action invoked for each cached entity
     */
    @Override
    public void forEach(Consumer<? super MapExt> block) {
        for (TrackedContext context : tracked.values()) {
            block.accept(context.getObject());
        }
    }

    /**
     * Returns the unique id of the entity as defined by the repository.
     *
     * @param entity entity whose id is resolved
     * @return unique id of the entity
     * @throws IllegalArgumentException when the repository cannot resolve an id for the entity
     */
    public Object entityId(MapExt entity) {
        Object uniqueId = repository.entityId(entity);
        if (uniqueId == null) {
            throw new IllegalArgumentException("Entity unique id not defined. Repository: " + repository.getName());
        }
        return uniqueId;
    }

    /**
     * Queues the entity for update.
     *
     * <p>When the entity is already queued for insert, update, business delete or purge, it is left
     * in that state and returned unchanged.</p>
     *
     * @param entity entity to update
     * @return the given entity when it was already tracked, otherwise the previously queued update
     * entity or {@code null}
     */
    public MapExt update(MapExt entity) {
        Object uniqueId = entityId(entity);

        if (trackedInserts.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedUpdates.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedDeletes.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedPurges.containsKey(uniqueId)) {
            return entity;
        }

        // in case of create there is nothing in tracked. Needed for referential integrity check on created entities

        TrackedContext previous = trackedUpdates.put(uniqueId, new TrackedContext(entity));
        return previous != null ? previous.getObject() : null;
    }

    /**
     * Queues the entity for insert and increments the entity limit counter.
     *
     * <p>When the entity is already queued for insert, update, business delete or purge, it is left
     * in that state and returned unchanged.</p>
     *
     * @param entity entity to insert
     * @return the given entity when it was already tracked, otherwise the previously queued insert
     * entity or {@code null}
     */
    public MapExt insert(MapExt entity) {
        Object uniqueId = entityId(entity);

        if (trackedInserts.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedUpdates.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedDeletes.containsKey(uniqueId)) {
            return entity;
        }

        if (trackedPurges.containsKey(uniqueId)) {
            return entity;
        }

        entityManager.getEntityRepositoryLimiter().onEntityAdd(
                this.entityManager.getTransactionContext().getCallerName(),
                this.repository.getCollectionName(),
                1
        );
        TrackedContext previous = trackedInserts.put(uniqueId, new TrackedContext(entity));
        return previous != null ? previous.getObject() : null;
    }

    /**
     * Queues the entity for a business delete (validity close) or, when the repository is not
     * configured to delete as invalidate, for physical removal.
     *
     * <p>A pending insert is dropped instead, and a pending update is replaced by the delete; when the
     * entity is already queued for purge, it is left in that state.</p>
     *
     * @param entity entity to delete
     * @return the removed pending insert when there was one, the given entity when it was already
     * queued for purge, otherwise the previously queued delete/purge entity or {@code null}
     */
    public MapExt delete(MapExt entity) {
        Object uniqueId = entityId(entity);

        TrackedContext removedContext = trackedInserts.remove(uniqueId);
        MapExt removed = removedContext != null ? removedContext.getObject() : null;
        if (removed != null) {
            return removed;
        }

        trackedUpdates.remove(uniqueId);

        if (trackedPurges.containsKey(uniqueId)) {
            return entity;
        }

        if (repository.isDeleteAsInvalidate()) {
            TrackedContext previous = trackedDeletes.put(uniqueId, new TrackedContext(entity));
            return previous != null ? previous.getObject() : null;
        } else {
            TrackedContext previous = trackedPurges.put(uniqueId, new TrackedContext(entity));
            return previous != null ? previous.getObject() : null;
        }
    }

    /**
     * Queues the entity for physical removal.
     *
     * <p>A pending insert is dropped instead, and pending update or delete entries are replaced by the
     * purge.</p>
     *
     * @param entity entity to purge
     * @return the removed pending insert when there was one, otherwise the previously queued purge
     * entity or {@code null}
     */
    public MapExt purge(MapExt entity) {
        Object uniqueId = entityId(entity);

        TrackedContext removedContext = trackedInserts.remove(uniqueId);
        MapExt removed = removedContext != null ? removedContext.getObject() : null;
        if (removed != null) {
            return removed;
        }

        trackedUpdates.remove(uniqueId);
        trackedDeletes.remove(uniqueId);

        TrackedContext previous = trackedPurges.put(uniqueId, new TrackedContext(entity));
        return previous != null ? previous.getObject() : null;
    }

    /**
     * Adds a bulk command that will be executed later by {@link #flush(BulkOptions,
     * TransactionContext)}.
     *
     * @param action     persistence action of the command
     * @param command    write model to apply
     * @param entity     entity the command belongs to
     * @param collection sub-collection name the command targets
     */
    @Override
    public void addBulkCommand(EntityRepository.PersistAction action,
                               WriteModel command,
                               MapExt entity,
                               String collection) {
        Object entityId = entity.getItemId();
        EntityRepository.BulkContext context = new EntityRepository.BulkContext();
        context.setAction(action);
        context.setCommand(command);
        context.setEntity(entity);
        context.setEntityId(entityId);
        context.setRepository(repository);
        context.setSubCollectionName(collection);
        bulkCommands.add(context);
    }

    /**
     * Commits the pending writes: clears the insert/update/delete/purge queues, bulk commands,
     * original snapshots and update columns. The read cache, projections and collected submit events
     * are kept.
     */
    @Override
    public void commit() {
        trackedInserts.clear();
        trackedUpdates.clear();
        trackedDeletes.clear();
        trackedPurges.clear();
        bulkCommands.clear();
        original.clear();
        updateColumns = null;
    }

    /**
     * Starts a savepoint: clears original snapshots, moves pending inserts into pending updates,
     * stores a deep clone of every pending update as its new original snapshot, and drops the
     * pending deletes, purges, bulk commands and update columns.
     */
    @Override
    public void savepoint() {
        original.clear();
        trackedUpdates.putAll(trackedInserts);

        trackedInserts.clear();

        for (Map.Entry<Object, TrackedContext> entry : trackedUpdates.entrySet()) {
            original.put(entry.getKey(), new TrackedContext(CloneUtils.clone(entry.getValue().getObject())));
        }

        trackedDeletes.clear();
        trackedPurges.clear();

        bulkCommands.clear();
        updateColumns = null;
    }

    /**
     * Removes the entity from all pending queues, from the original snapshots and from the cache, and
     * decrements the entity limit counter when a cached entity was removed.
     *
     * @param entityId unique id of the entity to roll back
     */
    @Override
    public void rollbackTracked(Object entityId) {
        trackedDeletes.remove(entityId);
        trackedPurges.remove(entityId);
        trackedInserts.remove(entityId);
        trackedUpdates.remove(entityId);
        original.remove(entityId);
        TrackedContext previous = tracked.remove(entityId);
        MapExt prev = previous != null ? previous.getObject() : null;
        if (prev != null) {
            entityManager.getEntityRepositoryLimiter().onEntityRemove(this.repository.getCollectionName(), 1);
        }
    }

    /**
     * Rolls the manager back to its original state: drops the pending queues, restores the cache from
     * the original snapshots and clears the submit events, bulk commands and update columns.
     */
    @Override
    public void rollback() {
        trackedDeletes.clear();
        trackedPurges.clear();
        trackedInserts.clear();
        trackedUpdates.clear();
        tracked.putAll(original);
        original.clear();
        submitEvents.clear();
        bulkCommands.clear();
        updateColumns = null;
    }

    /**
     * Clears all tracking state: pending queues, read cache, original snapshots, projections, submit
     * events, bulk commands and update columns.
     */
    @Override
    public void clear() {
        trackedDeletes.clear();
        trackedPurges.clear();
        trackedInserts.clear();
        trackedUpdates.clear();
        tracked.clear();
        original.clear();
        projections.clear();
        submitEvents.clear();
        bulkCommands.clear();
        updateColumns = null;
    }

    /**
     * Returns the cached entities that match the filter.
     *
     * @param filter predicate the entities must satisfy
     * @return matching cached entities, never {@code null}
     */
    public List<MapExt> find(Predicate<MapExt> filter) {
        List<MapExt> res = new ArrayList<>();
        forEach(e -> {
            if (filter.test(e)) {
                res.add(e);
            }
        });
        return res;
    }

    /**
     * Adds the entity id to the submit-event set when the repository reports active synchronous or
     * asynchronous events for it.
     *
     * @param entity entity to check
     * @param tctx   transaction context
     */
    public void addSubmitEvent(MapExt entity, TransactionContext tctx) {
        Pair<Boolean, Boolean> pair = repository.hasActiveEvents(entity, tctx); //tctx.httpContext == null ||
        if (Boolean.TRUE.equals(pair.left()) || Boolean.TRUE.equals(pair.right())) {
            submitEvents.add(repository.entityId(entity));
        }
    }

    /**
     * Collects the submit events of all pending inserts and updates.
     *
     * @param tctx transaction context
     */
    @Override
    public void addSubmitEvents(TransactionContext tctx) {
        for (TrackedContext entry : trackedInserts.values()) {
            addSubmitEvent(entry.getObject(), tctx);
        }

        for (TrackedContext entry : trackedUpdates.values()) {
            addSubmitEvent(entry.getObject(), tctx);
        }
    }

    /**
     * Writes the pending inserts, updates, deletes and purges to the repository, applies the queued
     * bulk commands, and then either commits or starts a new savepoint depending on the savepoint
     * mode of the options.
     *
     * @param options bulk options of the current scope
     * @param tctx    transaction context
     */
    public void flush(BulkOptions options, TransactionContext tctx) {
        for (TrackedContext entry : trackedInserts.values()) {
            repository.insertOne(entry.getObject(), tctx);
        }

        for (TrackedContext entry : trackedUpdates.values()) {
            MapExt orig = original(entry.getObject());
            repository.updateOne(entry.getObject(), orig, true, tctx);
        }

        for (TrackedContext entry : trackedDeletes.values()) {
            MapExt orig = original(entry.getObject());
            repository.updateOne(entry.getObject(), orig, false, tctx);
        }

        for (TrackedContext entry : trackedPurges.values()) {
            MapExt orig = original(entry.getObject());
            repository.deleteOne(orig == null ? entry.getObject() : orig, tctx);
        }

        if (bulkCommands != null) {
            repository.applyBatch(bulkCommands, options, tctx);
        }

        if (options.isSavePointMode()) {
            savepoint();
        } else {
            commit();
        }
    }

    /**
     * Returns the number of pending operations. Pending updates are not counted in savepoint mode,
     * because they are already persisted when the savepoint was taken.
     *
     * @param bulkOptions bulk options providing the savepoint mode
     * @return number of pending inserts, updates, deletes and purges
     */
    public int operationCount(BulkOptions bulkOptions) {
        return trackedPurges.size() + trackedDeletes.size() + trackedInserts.size()
                + (bulkOptions.isSavePointMode() ? 0 : trackedUpdates.size());
    }


    /**
     * Submits the collected events.
     *
     * <p>Synchronous event ids are processed first (guarded against concurrent submission of the same
     * entity), then the asynchronous event ids are fired; the collected ids are cleared before the
     * events run.</p>
     *
     * @param tctx transaction context
     */
    @Override
    public void submitEvents(TransactionContext tctx) {
        if (!MapUtils.isTruthy(submitEvents)) {
            return;
        }

        List<Object> filteredSync = new ArrayList<>();
        List<Object> filteredAsync = new ArrayList<>();
        collectEventIds(tctx, filteredSync, filteredAsync);
        submitEvents.clear();

        submitSyncEvents(filteredSync);
        submitAsyncEvents(filteredAsync, tctx);
    }

    /**
     * Resolves the cached entities of the collected event ids and splits them into synchronous and
     * asynchronous ids. A synchronous id is skipped while it is already being processed.
     *
     * @param tctx          transaction context
     * @param filteredSync  output list receiving the synchronous event ids
     * @param filteredAsync output list receiving the asynchronous event ids
     */
    private void collectEventIds(TransactionContext tctx, List<Object> filteredSync, List<Object> filteredAsync) {
        for (Object entityId : submitEvents) {
            TrackedContext context = tracked.get(entityId);
            MapExt entity = context != null ? context.getObject() : null;
            Pair<Boolean, Boolean> pair = repository.hasActiveEvents(entity, tctx);
            if (Boolean.TRUE.equals(pair.left())
                    && !RepositoryEventFilter.tryRunning(repository.getBeanName(), entityId)) {
                filteredSync.add(entityId);
            }
            if (Boolean.TRUE.equals(pair.right())) {
                filteredAsync.add(entityId);
            }
        }
    }

    /**
     * Processes the synchronous events when there are any, marking the ids as done afterward.
     *
     * @param filteredSync synchronous event ids
     */
    private void submitSyncEvents(List<Object> filteredSync) {
        if (!MapUtils.isTruthy(filteredSync)) {
            return;
        }
        try {
            repository.processEvents(filteredSync);
        } finally {
            RepositoryEventFilter.done(repository.getBeanName(), new LinkedHashSet<>(filteredSync));
        }
    }

    /**
     * Fires the asynchronous events when there are any.
     *
     * @param filteredAsync asynchronous event ids
     * @param tctx          transaction context
     */
    private void submitAsyncEvents(List<Object> filteredAsync, TransactionContext tctx) {
        if (!MapUtils.isTruthy(filteredAsync)) {
            return;
        }
        // async events are not fire here as sync events will fire async events later
        repository.fireEvents(filteredAsync, tctx);
    }

    /**
     * Returns the live set of columns to update for the given sub-collection, creating the set and
     * its backing map on first use.
     *
     * @param subColName sub-collection name
     * @return live set of columns to update for the sub-collection, never {@code null}
     */
    @Override
    public Set<String> getUpdateColumns(String subColName) {
        if (this.updateColumns == null) {
            this.updateColumns = new LinkedHashMap<>();
        }

        Set<String> columns = this.updateColumns.get(subColName);
        if (columns == null) {
            columns = new HashSet<>();
            this.updateColumns.put(subColName, columns);
        }
        return columns;

    }
}
