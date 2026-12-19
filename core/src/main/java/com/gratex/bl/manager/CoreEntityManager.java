// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.manager;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.context.CoreTransactionContext;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ApplicationExceptions;
import com.gratex.bl.exception.code.InfrastructureExceptions;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.BulkOptions;
import com.gratex.bl.interfaces.persistence.EntityManager;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.service.CoreDynamicContext;
import com.gratex.bl.log.MdcLog;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.util.QueryUtils;
import com.gratex.bl.utils.filters.BsonPredicate;
import com.mongodb.client.ClientSession;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SneakyThrows;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Transaction scoped {@link EntityManager} implementation. It holds the repository managers and the
 * entity cache of one transaction context, delegates CRUD operations to the repository managers,
 * and drives the transaction lifecycle (scope, flush, rollback, savepoint, bulk mode, events).
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@NoArgsConstructor
public class CoreEntityManager implements EntityManager {

    /** Shared BSON predicate factory, lazily resolved from the application context on first use. */
    public static volatile BsonPredicate bsonPredicate;

    /** Logger of the entity manager, named after the {@link EntityManager} interface. */
    protected static Logger log = LoggerFactory.getLogger(EntityManager.class);

    /**
     * Enforces the per-entity-type limits of the transaction cache; initialized by the
     * transaction-context constructor and left {@code null} by the generated no-arg constructor.
     */
    public CoreEntityRepositoryLimiter entityRepositoryLimiter;

    /** Whether a transaction scope is currently active. */
    private boolean transactionScope;

    /** Nesting depth of non-bulk transaction scopes. */
    private int scopeDepth;

    /** Preload flag propagated to repository managers created by this manager. */
    private boolean preloadEntity;

    /** Repository managers of this transaction, keyed by repository name. */
    private Map<String, CoreRepositoryManager> repositories = new LinkedHashMap<>();

    /**
     * Tracked sub-entities: collection name to parent reference to tracked sub-entity maps; {@code
     * null} when sub-entity tracking is disabled.
     */
    private Map<String, Map<Object, List<Map>>> subCollections;

    /**
     * Bulk options of the current scope; a non-null value is what {@link #isBulkMode()} reports as
     * bulk mode.
     */
    private BulkOptions bulkOptions;

    /** Transaction context owning this manager. */
    private CoreTransactionContext transactionContext;

    /** Exception that escaped the last transaction block, cleared when a new transaction starts. */
    private Throwable lastTransactionError;

    /** Optional client session associated with this manager. */
    private ClientSession session;

    /**
     * Entity cache scoped on the primary entity/repository; created eagerly and replaced by
     * {@link #initCache()}.
     */
    private CoreDynamicContext cache = new CoreDynamicContext();

    /**
     * Creates a manager bound to the given transaction context and builds its limiter from the
     * configured {@link CoreEntityRepositoryLimiterConfig} bean, if the context has an application
     * context.
     *
     * @param tctx transaction context owning this manager
     */
    public CoreEntityManager(CoreTransactionContext tctx) {
        this.transactionContext = tctx;

        ApplicationContext context = tctx.getApplicationContext();
        CoreEntityRepositoryLimiterConfig limiterConfig = context != null
                ? context.getBean(CoreEntityRepositoryLimiterConfig.class)
                : null;
        entityRepositoryLimiter = new CoreEntityRepositoryLimiter(limiterConfig);
    }

    /**
     * Replaces the entity cache with an empty {@link CoreDynamicContext}.
     */
    @Override
    public void initCache() {
        cache = new CoreDynamicContext();
    }

    /**
     * Returns the repository manager of the given repository, creating and registering it on first
     * use with the current {@link #preloadEntity preload} flag.
     *
     * @param repo repository to manage
     * @return repository manager of that repository
     */
    @Override
    public CoreRepositoryManager repositoryManager(EntityRepository repo) {
        CoreRepositoryManager r = repositories.get(repo.getName());
        if (r == null) {
            r = new CoreRepositoryManager(this, repo);
            r.setPreloadEntity(this.preloadEntity);
            repositories.put(repo.getName(), r);
        }
        return r;
    }

    /**
     * Looks for a snapshot of the entity in another repository manager backed by the same
     * collection and, when found, registers it as the original state of the target repository.
     *
     * @param targetRepo repository whose manager should receive the original state
     * @param entity     entity to look up
     * @return original entity snapshot when one was found, otherwise {@code null}
     */
    @Override
    public MapExt trackOriginalEntityByCollection(EntityRepository targetRepo, MapExt entity) {
        for (CoreRepositoryManager man : repositories.values()) {
            if (man.getRepository() != targetRepo
                    && Objects.equals(man.getRepository().getCollectionName(), targetRepo.getCollectionName())) {
                MapExt original = man.original(entity);
                if (original != null) {
                    repositoryManager(targetRepo).syncOriginal(original);
                    return original;
                }
            }
        }
        return null;
    }

    /**
     * Applies the given block to every entity currently held in the cache of every repository
     * manager.
     *
     * @param block action invoked for each cached entity
     */
    @Override
    public void forEach(Consumer<? super MapExt> block) {
        for (CoreRepositoryManager repositoryManager : repositories.values()) {
            repositoryManager.forEach(block);
        }
    }

    /**
     * Returns the entities of the repository cached in this transaction that match the filter.
     *
     * <p>The BSON predicate factory is resolved lazily from the application context on first use. A
     * {@code null} filter matches every cached entity, and a repository without a manager yet yields
     * an empty list.</p>
     *
     * @param repo   repository to search
     * @param filter BSON filter, or {@code null} to match all entities
     * @return matching entities, never {@code null}
     */
    @Override
    public List<MapExt> find(EntityRepository repo, Object filter) {
        if (bsonPredicate == null) {
            bsonPredicate = transactionContext.getApplicationContext().getBean(BsonPredicate.class);
        }

        Predicate<MapExt> cnd = filter == null
                ? mapExt -> true
                : bsonPredicate.create(filter);

        CoreRepositoryManager m = repositories.get(repo.getName());
        if (m == null) {
            return new ArrayList<>();
        }

        return m.find(cnd);
    }

    /**
     * Queues the entity of the context for insertion.
     *
     * @param ctx entity context
     */
    @Override
    public void insert(EntityContext ctx) {
        MapExt entity = rootOrCurrentEntity(ctx);
        repositoryManager(ctx.getRepository()).insert(entity);
    }

    /**
     * Queues the entity of the context for update.
     *
     * @param ctx entity context
     */
    @Override
    public void update(EntityContext ctx) {
        MapExt entity = rootOrCurrentEntity(ctx);
        repositoryManager(ctx.getRepository()).update(entity);
    }

    /**
     * Queues the entity of the context for deletion (closing its validity interval).
     *
     * @param ctx entity context
     */
    @Override
    public void delete(EntityContext ctx) {
        MapExt entity = rootOrCurrentEntity(ctx);
        repositoryManager(ctx.getRepository()).delete(entity);
    }

    /**
     * Queues the entity of the context for physical removal.
     *
     * @param ctx entity context
     */
    @Override
    public void purge(EntityContext ctx) {
        MapExt entity = rootOrCurrentEntity(ctx);
        repositoryManager(ctx.getRepository()).purge(entity);
    }

    /**
     * Selects the root entity of the context, falling back to the current entity when the root
     * entity is not set (or is empty).
     *
     * @param ctx entity context
     * @return root entity or current entity
     */
    private static MapExt rootOrCurrentEntity(EntityContext ctx) {
        MapExt rootEntity = ctx.getRootEntity();
        MapExt entity = MapUtils.isTruthy(rootEntity) ? rootEntity : ctx.getEntity();
        return entity;
    }

    /**
     * @return total number of queued operations across all repository managers
     */
    public int operationCount() {
        int count = 0;
        for (CoreRepositoryManager repo : repositories.values()) {
            count += repo.operationCount(bulkOptions);
        }
        return count;
    }

    /**
     * Flushes pending writes when leaving the outermost scope; in bulk mode the flush happens only
     * after the bulk size is reached.
     */
    public void writeAll() {
        if (scopeDepth != 1) {
            return;
        }
        if (bulkOptions == null || operationCount() >= bulkOptions.getBulkSize()) {
            flush();
        }
    }

    /**
     * Discards the uncommitted state after a failed transaction and resets the entity limiter.
     *
     * <p>For a stale-check failure the repository managers are dropped without per-manager
     * rollback; otherwise every manager rolls back to its original state and sub-entity tracking is
     * reset.</p>
     *
     * @param e exception that caused the rollback
     */
    @Override
    public void rollback(Exception e) {
        entityRepositoryLimiter.clear();

        if (e instanceof FrameworkException
                && Objects.equals(((FrameworkException) e).getCode(), ApplicationExceptions.STALE_CHECK_ERROR.getCode())) {
            repositories.clear();
            return;
        }

        for (CoreRepositoryManager repo : repositories.values()) {
            repo.rollback();
        }

        subCollections = null;
    }

    /**
     * Clears all cached entities and pending operations of every repository manager, drops the
     * managers, disables sub-entity tracking and resets the entity limiter.
     */
    @Override
    public void clear() {
        for (CoreRepositoryManager repo : repositories.values()) {
            repo.clear();
        }
        repositories.clear();
        subCollections = null;
        entityRepositoryLimiter.clear();
    }

    /**
     * Writes every repository manager until no queued operation is left.
     */
    public void flushTransaction() {
        for (; ; ) {
            //to prevent concurrent modification exception create shallow copy of values
            List<CoreRepositoryManager> repoCopy = new ArrayList<>();
            repoCopy.addAll(repositories.values());

            for (CoreRepositoryManager repoMan : repoCopy) {
                repoMan.flush(bulkOptions, transactionContext);
            }

            if (operationCount() == 0) {
                break;
            }
        }
    }

    /**
     * Executes the block in client scope with the given isolation level.
     *
     * @param isolationLevel isolation level of the scope
     * @param block          code executed in the scope
     * @param <V>            result type
     * @return result of the block
     */
    @Override
    public <V> V withScope(int isolationLevel, Function<ClientSession, V> block) {
        return ApplicationEnvironment.getClientFactory().withScope(null, isolationLevel, block);
    }

    /**
     * Invokes the configured commit handler of the current bulk options; does nothing when no
     * handler is configured.
     */
    public void handleCommit() {
        if (bulkOptions.getCommitHandler() != null) {
            bulkOptions.getCommitHandler().accept(transactionContext);
        }
    }

    /**
     * Invokes the configured compensation handler of the current bulk options inside a transaction,
     * retrying on database retry exceptions.
     *
     * <p>Does nothing when bulk options or the compensation handler are not set.</p>
     *
     * @param origEx original exception that caused the compensation, logged when not null
     */
    @SneakyThrows
    public void handleCompensation(Exception origEx) {
        if (bulkOptions != null && bulkOptions.getCompensationHandler() != null) {
            Exception lastEx = null;
            for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
                try {
                    ApplicationEnvironment.getClientFactory().withTransaction(
                            null, bulkOptions.getIsolationLevel(), session -> {
                                bulkOptions.getCompensationHandler().accept(transactionContext);
                                return null;
                            });
                    return;
                } catch (Exception ex) {
                    lastEx = ex;
                    if (ApplicationEnvironment.getClientFactory().isDbRetryException(ex)) {
                        log.warn("Retry sql exception occurred while compensation, retry attempt #: {}", i, ex);
                        Thread.sleep(i * 500L);
                    } else {
                        break;
                    }
                }
            }

            if (origEx != null) {
                log.error("DB operation failed on sql exception", origEx);
            }
            throw new FrameworkException(InfrastructureExceptions.DB_COMPENSATION_ERROR, lastEx);
        }
    }

    /**
     * Flushes pending writes but keeps the entity cache, so the flushed state becomes the new
     * baseline. Bulk options are created with bulk size {@code 1} when absent, and the flush runs
     * with savepoint mode enabled.
     */
    @Override
    public void savepoint() {
        if (bulkOptions == null) {
            bulkOptions = new BulkOptions();
            bulkOptions.setBulkSize(1);
        }
        bulkOptions.setSavePointMode(true);
        flush();
        bulkOptions.setSavePointMode(false);
    }

    /**
     * Flushes all pending writes to the database.
     *
     * <p>Gathers the submit events, writes every repository manager inside a transaction with retry
     * and compensation, then submits the events and clears the cache unless savepoint mode is
     * active. When trace of object creation is enabled, tracked entities are traced before the
     * original exception is rethrown.</p>
     *
     * @throws Exception propagated failure of the write or of an event handler
     */
    @Override
    @SneakyThrows
    public void flush() {
        try {
            if (bulkOptions == null) {
                bulkOptions = new BulkOptions();
                bulkOptions.setBulkSize(1);
            }

            //gather events
            addSubmitEvents(transactionContext);
            flushWithRetry();

            if (!bulkOptions.isSavePointMode()) {
                submitEvents(transactionContext);
                clear();
            }
        } catch (Exception exc) {
            if (ApplicationEnvironmentStatic.isTraceObjectCreation()) {
                for (Map.Entry<String, CoreRepositoryManager> e : repositories.entrySet()) {
                    e.getValue().trace(e.getKey() + " " + exc.getMessage());
                }
            }
            throw exc;
        }
    }

    /**
     * Flushes all repository managers inside one transaction and invokes the commit handler.
     *
     * <p>Database retry exceptions are retried up to {@link QueryUtils#MAX_RETRY_COUNT} times with a
     * growing delay and trigger compensation between attempts. A framework exception or a
     * non-retryable database exception clears the cache, runs compensation and is rethrown (the
     * latter wrapped as a database write error). Bulk commands of all managers are cleared after
     * every attempt.</p>
     */
    @SneakyThrows
    private void flushWithRetry() {
        for (int i = 1; i <= QueryUtils.MAX_RETRY_COUNT; i++) {
            try {
                ApplicationEnvironment.getClientFactory().withTransaction(
                        null, bulkOptions.getIsolationLevel(), session -> {
                            flushTransaction();
                            return null;
                        });
                handleCommit();
                return;
            } catch (FrameworkException ex) {
                clear();
                handleCompensation(ex);
                throw ex;
            } catch (Exception ex) {
                if (!ApplicationEnvironment.getClientFactory().isDbRetryException(ex)) {
                    clear();
                    handleCompensation(ex);
                    throw new FrameworkException(InfrastructureExceptions.DB_WRITE_ERROR, ex, i);
                }
                log.warn("Retry sql exception occurred, retry attempt #: {}", i, ex);
                Thread.sleep(i * 500L);
                handleCompensation(null);
            } finally {
                for (CoreRepositoryManager repo : repositories.values()) {
                    repo.getBulkCommands().clear();
                }
            }
        }
    }

    /**
     * Sets the bulk options of this manager; {@code null} switches bulk mode off.
     *
     * @param options bulk options
     */
    public void bulkMode(BulkOptions options) {
        bulkOptions = options;
    }

    /**
     * Switches bulk mode on with the given options and runs the closure inside a bulk transaction.
     *
     * @param options bulk options of the scope
     * @param closure code executed in bulk mode
     * @param <T>     result type
     * @return closure result
     */
    @Override
    public <T> T bulk(BulkOptions options, Callable<T> closure) {
        bulkMode(options);
        return withTransaction(true, closure);
    }

    /**
     * Runs the closure inside a transaction scope and flushes the pending writes afterwards.
     *
     * <p>The outermost scope assigns a new transaction id, sets the MDC transaction id and publishes
     * it in the business context. Non-bulk scopes increment {@link #scopeDepth} and flush through
     * {@link #writeAll()} (only when leaving the outermost depth), while bulk scopes flush eagerly
     * and reset the bulk options afterwards. On failure the exception is stored as
     * {@link #lastTransactionError}, the transaction is rolled back at depth {@code <= 1} and the
     * exception is rethrown; the scope, MDC and bulk state are always restored.</p>
     *
     * @param bulkMode {@code true} to run in bulk mode
     * @param closure  code executed in the transaction scope
     * @param <X>      result type
     * @return closure result
     */
    @Override
    @SneakyThrows
    public <X> X withTransaction(boolean bulkMode, Callable<X> closure) {
        boolean scope = isTransactionScope();
        if (!bulkMode) {
            scopeDepth++;
        }

        if (!scope) {
            setTransactionScope(true);
            transactionContext.setTransactionId(new ObjectId());
            String tid = String.valueOf(transactionContext.getTransactionId());
            MdcLog.setTransactionId(tid);
            Map<String, Object> businessContext = new LinkedHashMap<>();
            businessContext.put("transactionId", tid);
            transactionContext.updateBusinessContext(businessContext);
        }

        try {
            lastTransactionError = null;
            X result = closure.call();
            if (bulkMode) {
                flush();
            } else {
                writeAll();
            }
            return result;
        } catch (Exception ex) {
            lastTransactionError = ex;
            if (scopeDepth <= 1) {
                rollback(ex);
            }

            throw ex;
        } finally {
            if (bulkMode) {
                bulkOptions = null;
            } else {
                scopeDepth--;
            }

            if (!scope) {
                MdcLog.setTransactionId(null);
                setTransactionScope(false);
            }
        }
    }

    /**
     * Gathers submit events from every repository manager.
     *
     * @param tctx transaction context
     */
    public void addSubmitEvents(TransactionContext tctx) {
        for (CoreRepositoryManager val : repositories.values()) {
            val.addSubmitEvents(tctx);
        }
    }

    /**
     * Submits the gathered events of every repository manager.
     *
     * <p>The managers are iterated over a snapshot, so managers added while events are processed are
     * not visited.</p>
     *
     * @param tctx transaction context
     */
    @Override
    public void submitEvents(TransactionContext tctx) {
        List<CoreRepositoryManager> copyRepos = new ArrayList<>(repositories.values());
        for (CoreRepositoryManager val : copyRepos) {
            val.submitEvents(tctx);
        }
    }

    /**
     * @return {@code true} when bulk options are set, i.e. the manager runs in bulk mode
     */
    @Override
    public boolean isBulkMode() {
        return bulkOptions != null;
    }

    /**
     * Disables sub-entity tracking and drops all tracked sub-entities.
     */
    @Override
    public void clearTrackedSubEntities() {
        subCollections = null;
    }

    /**
     * Enables sub-entity tracking and pre-creates an empty parent-reference map for each eagerly
     * tracked collection.
     *
     * @param eagerSubCollections collections to start tracking eagerly
     */
    @Override
    public void initTrackedSubEntities(Collection<String> eagerSubCollections) {
        subCollections = new LinkedHashMap<>();
        for (String col : eagerSubCollections) {
            subCollections.put(col, new LinkedHashMap<>());
        }
    }

    /**
     * @return {@code true} when sub-entity tracking is enabled
     */
    @Override
    public boolean isTrackedSubEntities() {
        return subCollections != null;
    }

    /**
     * Adds a sub-entity to the tracked entities of its collection, grouped by the parent reference
     * resolved from the entity and model.
     *
     * <p>Tracking structures are created lazily, so this method enables tracking when it was not
     * initialized before.</p>
     *
     * @param collection sub-entity collection name
     * @param entity     sub-entity to track
     * @param model      model used to resolve the parent reference
     */
    @Override
    public void trackSubEntity(String collection, Map entity, DslObject model) {
        if (subCollections == null) {
            subCollections = new LinkedHashMap<>();
        }

        Map<Object, List<Map>> trackedCol = subCollections.get(collection);
        if (trackedCol == null) {
            trackedCol = new LinkedHashMap<>();
            subCollections.put(collection, trackedCol);
        }

        Object trackedRef = MapExt.getEntityParentRef(entity, model);

        List<Map> trackedList = trackedCol.get(trackedRef);
        if (trackedList == null) {
            trackedList = new ArrayList<>();
            trackedCol.put(trackedRef, trackedList);
        }

        trackedList.add(entity);
    }

    /**
     * Returns the tracked sub-entities of the given collection and parent reference.
     *
     * @param collection sub-entity collection name
     * @param parentRef  parent reference the sub-entities belong to
     * @return tracked sub-entities; {@code null} when tracking is disabled or the collection is not
     *         tracked, an empty list when the parent has no tracked sub-entities
     */
    @Override
    public List<Map> getTrackedSubEntities(String collection, Object parentRef) {
        if (subCollections == null) {
            return null;
        }

        Map<Object, List<Map>> trackedCol = subCollections.get(collection);
        if (trackedCol == null) {
            return null;
        }

        List<Map> ret = trackedCol.get(parentRef);
        if (ret == null) { //return empty list to avoid dumb queries returning empty list
            return new ArrayList<>();
        }
        return ret;
    }
}
