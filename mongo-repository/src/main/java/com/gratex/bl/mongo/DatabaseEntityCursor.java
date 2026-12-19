// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.mongo;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.boot.utils.Mode;
import com.gratex.bl.database.SqlQueryCollection;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.dsl.DslType;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.AnyQuery;
import com.gratex.bl.interfaces.persistence.CoreClientFactory;
import com.gratex.bl.interfaces.persistence.EntityCursor;
import com.gratex.bl.interfaces.persistence.EntityFinder;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.persistence.RepositoryManager;
import com.gratex.bl.mongo.mapper.DbGenericLazyLoader;
import com.gratex.bl.mongo.mapper.DbGenericReadMapper;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.object.SetModelMode;
import com.gratex.bl.observability.ObservabilityUtils;
import com.gratex.bl.sql.SpecificSqlQueryUtils;
import com.gratex.bl.util.BsonUtils;
import com.gratex.bl.util.CloneUtils;
import com.gratex.bl.util.DbUtils;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.util.QueryUtils;
import com.gratex.bl.util.SqlQueryUtils;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import lombok.Getter;
import lombok.Setter;
import org.apache.groovy.util.Maps;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Database cursor implementation of {@link EntityCursor} over the Mongo client API.
 *
 * <p>Reads documents from a Mongo cursor, converts them to model bound {@link MapExt} entities and
 * reconciles the result with the entity cache. Pageable sub-collections are loaded in batches: the
 * ids of a page of parent rows are collected first, then the sub-collection rows for that page are
 * fetched (with a temporary table on SQL backed storage) and the parent rows are materialized in
 * reverse order so that the buffered page can be popped from the end.</p>
 *
 * <p>Established quirks are preserved: the logger category is {@link EntityFinder}, the first page
 * is read lazily by {@link #getNextDocument()} on the first {@link #next()} call, and the cache
 * merge only adds values missing from the cached entity.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class DatabaseEntityCursor implements EntityCursor {

    /**
     * Logger of the cursor, named after the {@link EntityFinder} interface.
     */
    private static final Logger log = LoggerFactory.getLogger(EntityFinder.class);

    /**
     * Underlying Mongo cursor of stored documents.
     */
    private MongoCursor cursor;

    /**
     * Mapper converting stored documents into model bound entities.
     */
    private DbGenericReadMapper genericMapper;

    /**
     * Loader of lazy sub-collections applied after conversion.
     */
    private DbGenericLazyLoader genericLazyLoader;

    /**
     * Whether read entities are tracked as changes in the entity cache.
     */
    private boolean trackChangesEnabled = false;

    /**
     * Whether read entities are stored in the entity cache.
     */
    private boolean cachingEnabled = true;

    /**
     * Whether the entity cache is consulted before returning a read entity.
     */
    private boolean cacheLookup = true;

    /**
     * Whether a cached entity is cloned before it is returned.
     */
    private boolean cloneCachedEntity = false;

    /**
     * Lazy sub-collections added while reading.
     */
    private Collection<String> loadLazySubcollections = null;

    /**
     * Property set loaded by the projection; {@code null} means full entities.
     */
    private Set<String> projection;

    /**
     * Repository manager providing the repository, cache and transaction context.
     */
    private RepositoryManager repositoryManager;

    /**
     * Transaction context the cursor works in.
     */
    private TransactionContext transactionContext;

    /**
     * Creation time in milliseconds, used for the duration metrics.
     */
    private long startTime = System.currentTimeMillis();

    /**
     * Time of the first read in milliseconds; {@code 0} until the first read.
     */
    private long firstRead = 0;

    /**
     * Number of rows returned by {@link #next()}.
     */
    private long rowsRead = 0;

    /**
     * Query text used for logging; may be {@code null}.
     */
    private String queryStr;

    /**
     * Query name used in metrics and logs; {@code null} derives it from the collection.
     */
    private String name;

    /**
     * Field holding the scalar values of a distinct query.
     */
    private String distinctField;

    /**
     * Temporary table holding parent ids for sub-collection paging; {@code null} when not created.
     */
    private String tmpTableIds;

    /**
     * Model the read documents are bound to.
     */
    private DslObject model;

    /**
     * Maximum number of parent rows per page.
     */
    private int pageSize = 2000;

    /**
     * Buffer of converted entities of the current page, popped from the end.
     */
    private List<MapExt> paged;

    /**
     * SQL {@code WITH} clause passed to sub-collection queries.
     */
    private String withClause;

    /**
     * Whether the paging decision was already made.
     */
    private boolean subCollectionInit;

    /**
     * Cached decision whether eager sub-collections are paged.
     */
    private boolean subCollectionPaged;

    /**
     * Creates a cursor for the given repository and model.
     *
     * @param repositoryManager repository manager providing the repository and transaction context
     * @param model             cursor model, falls back to the repository model when {@code null}
     */
    public DatabaseEntityCursor(RepositoryManager repositoryManager,
                                DslObject model) {
        this.transactionContext = repositoryManager.getRepository().tctx();
        this.repositoryManager = repositoryManager;
        EntityRepository repository = repositoryManager.getRepository();
        this.model = model != null ? model : repository.model();
    }

    /**
     * Stores the read settings of this cursor.
     *
     * <p>{@code PMD.ExcessiveParameterList} is suppressed because the settings are a flat set of
     * independent read flags configured once by {@link MongoEntityFinder}.</p>
     *
     * @param trackChangesEnabled    whether changes are tracked in the entity cache
     * @param cachingEnabled         whether fresh entities are stored in the entity cache
     * @param cacheLookup            whether the entity cache is consulted
     * @param cloneCachedEntity      whether a cached entity is cloned before it is returned
     * @param loadLazySubcollections lazy sub-collections added to the eagerly loaded ones
     * @param withClause             SQL {@code WITH} clause used for sub-collection queries
     * @return this cursor
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public DatabaseEntityCursor settings(boolean trackChangesEnabled,
                                         boolean cachingEnabled,
                                         boolean cacheLookup,
                                         boolean cloneCachedEntity,
                                         Collection<String> loadLazySubcollections,
                                         String withClause) {
        this.cachingEnabled = cachingEnabled;
        this.cacheLookup = cacheLookup;
        this.trackChangesEnabled = trackChangesEnabled;
        this.cloneCachedEntity = cloneCachedEntity;
        this.loadLazySubcollections = loadLazySubcollections;
        this.withClause = withClause;
        return this;
    }

    /**
     * Sets the projection and converts it to a property set.
     *
     * @param projection MongoDB projection, may be {@code null}
     * @return this cursor
     */
    public DatabaseEntityCursor projection(Bson projection) {
        this.projection = BsonUtils.propertyListFromBson(
                this.model,
                projection == null || !this.transactionContext.isTransactionScope(),
                projection
        );
        return this;
    }

    /**
     * Sets the field holding the distinct values of this cursor.
     *
     * @param distinctField distinct field name
     * @return this cursor
     */
    public DatabaseEntityCursor distinctField(String distinctField) {
        this.distinctField = distinctField;
        return this;
    }

    /**
     * Sets the temporary table with the parent ids.
     *
     * <p>Established behavior: a non-{@code null} value disables page chunking by setting the page
     * size to {@link Integer#MAX_VALUE}, so the whole cursor is read as a single page.</p>
     *
     * @param tmpTableIds temporary table name, may be {@code null}
     * @return this cursor
     */
    public DatabaseEntityCursor tmpTableIds(String tmpTableIds) {
        this.tmpTableIds = tmpTableIds;
        if (tmpTableIds != null) {
            pageSize = Integer.MAX_VALUE;
        }
        return this;
    }

    /**
     * Sets the query name used in metrics and logs.
     *
     * @param name query name
     * @return this cursor
     */
    public DatabaseEntityCursor name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Sets the original query text used for logging.
     *
     * @param queryStr query text
     * @return this cursor
     */
    public DatabaseEntityCursor queryStr(String queryStr) {
        this.queryStr = queryStr;
        return this;
    }

    /**
     * Sets the document mapper.
     *
     * @param mapper read mapper
     * @return this cursor
     */
    public DatabaseEntityCursor mapper(DbGenericReadMapper mapper) {
        this.genericMapper = mapper;
        return this;
    }

    /**
     * Sets the lazy sub-collection loader.
     *
     * @param lazyLoader lazy loader
     * @return this cursor
     */
    public DatabaseEntityCursor lazyLoader(DbGenericLazyLoader lazyLoader) {
        this.genericLazyLoader = lazyLoader;
        return this;
    }

    /**
     * Sets the underlying Mongo cursor.
     *
     * @param cursor Mongo cursor
     * @return this cursor
     */
    public DatabaseEntityCursor cursor(MongoCursor cursor) {
        this.cursor = cursor;
        return this;
    }

    /**
     * Closes the underlying cursor and emits the query duration and first-row duration timers. When a
     * query string is set, the finished query is logged as well (slow queries at warning level).
     *
     * @throws IOException declared by the cursor contract; failures of the underlying cursor are
     *                     propagated
     */
    @Override
    public void close() throws IOException {
        cursor.close();

        String collectionName = repositoryManager.getRepository().getCollectionName();
        String queryName = name != null ? name : (collectionName + "-select");

        long sysTime = System.currentTimeMillis();
        long elapsed = sysTime - startTime;
        long elapsedFR = sysTime - firstRead;

        ObservabilityUtils.timer(
                ApplicationEnvironmentStatic.getApplicationGroup() + "_query_duration",
                queryTags(collectionName, queryName),
                elapsed,
                TimeUnit.MILLISECONDS
        );

        ObservabilityUtils.timer(
                ApplicationEnvironmentStatic.getApplicationGroup() + "_query_first_row_duration",
                queryTags(collectionName, queryName),
                elapsedFR,
                TimeUnit.MILLISECONDS
        );

        if (queryStr != null) {
            logQueryTiming(queryName, elapsed, elapsedFR);
        }
    }

    /**
     * Logs the duration of the finished query, marking queries slower than one second as warnings
     * and the rest as info.
     *
     * @param queryName query name used in the log
     * @param elapsed   total elapsed time in milliseconds
     * @param elapsedFR time to the first read in milliseconds
     */
    private void logQueryTiming(String queryName, long elapsed, long elapsedFR) {
        if (elapsed > 1000) {
            log.warn("SLOW Query name: {} time: {} , first read time: {} , rows read: {} , optimize indexes for query: {}", queryName, elapsed, elapsedFR, rowsRead, getCmdForLog());
            return;
        }
        if (log.isInfoEnabled()) {
            log.info("Query name: {} time: {} , rows read: {} , for query: {}", queryName, elapsed, rowsRead, getCmdForLog());
        }
    }

    /**
     * Returns the query text prepared for logging.
     *
     * @return formatted query text
     */
    public String getCmdForLog() {
        return QueryUtils.log(queryStr);
    }

    /**
     * Merges a freshly read entity into a cached entity outside the loaded projection.
     *
     * <p>Does nothing when the cached entity is not a map or the projection is {@code null} or
     * empty.</p>
     *
     * @param to         cached entity
     * @param from       freshly read entity
     * @param projection properties already loaded in the cached entity; those paths are left
     *                   untouched
     */
    protected void merge(Map to, Map from, Collection<String> projection) {
        if (to instanceof Map && projection != null && !projection.isEmpty()) {
            MapUtils.mergeCache(to, from, repositoryManager.getRepository().model(), projection);
        }
    }

    /**
     * Returns the client factory from the application environment.
     *
     * @return client factory
     */
    public CoreClientFactory getClientFactory() {
        return ApplicationEnvironment.getClientFactory();
    }

    /**
     * Reads the next document from the underlying cursor.
     *
     * <p>A scalar result (distinct queries) is wrapped under {@link #getDistinctField()}.</p>
     *
     * @return next document
     */
    public Document getNextDocument() {
        Object o = cursor.next();
        if (firstRead == 0) {
            firstRead = System.currentTimeMillis();
        }
        if (o instanceof Document) {
            return (Document) o;
        } else {
            return new Document(distinctField, o);
        }
    }

    /**
     * Converts a stored document into a model bound entity map.
     *
     * @param rec         stored document
     * @param lazyLoadOff whether the lazy sub-collection loader is skipped while converting; the
     *                    resulting entity always has lazy loading enabled
     * @return converted entity
     */
    public MapExt convertDocument(Document rec, boolean lazyLoadOff) {
        DbUtils.convertFlatToSubObjects(rec, model);
        if (genericMapper != null) {
            genericMapper.apply(transactionContext, rec, model);
        }

        MapExt ret = MapExt.create(model, rec, SetModelMode.remove, null);
        ret.setLazyLoadOff(lazyLoadOff);
        if (!lazyLoadOff) {
            genericLazyLoader.apply(transactionContext, ret, ret, model);
        }
        ret.setLazyLoadOff(false);
        return ret;
    }

    /**
     * Resolves sub-collection paths against this cursor model.
     *
     * @param subcollections sub-collection paths with repository models
     * @return resolved sub-collections, or {@code null} when none of the paths exists
     */
    public Map<String, List<DslObject>> getSubcollectionsByPath(Map<String, List<DslObject>> subcollections) {
        if (subcollections == null) {
            return null;
        }
        Map<String, List<DslObject>> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<DslObject>> entry : subcollections.entrySet()) {
            DslModelItem item = model.pathItems(entry.getKey());
            if (item instanceof DslObject) {
                List<DslObject> types = new ArrayList<>();
                types.add((DslObject) item);
                result.put(entry.getKey(), types);
            } else if (item instanceof DslOneOf) {
                result.put(entry.getKey(), ((DslOneOf) item).getTypes());
            }
        }
        return result.isEmpty() ? null : result;
    }

    /**
     * Returns the next entity. Eager sub-collections are loaded page by page when the projection
     * touches them (or always without a projection); when {@code loadLazySubcollections} is not empty,
     * the requested lazy sub-collections are added to the page before it is loaded.
     *
     * @param loadLazySubcollections lazy sub-collections added to the page
     * @return next entity
     */
    public MapExt getNextPaged(Collection<String> loadLazySubcollections) {
        EntityRepository parentRepo = repositoryManager.getRepository();
        // the repository keeps the eager sub-collections in a shared model map: copy it before merging the
        // lazy ones, otherwise a concurrent read of the same model throws ConcurrentModificationException
        Map<String, List<DslObject>> eagerSubCollections = parentRepo.getEagerSubCollections();
        Map<String, List<DslObject>> subCollections = eagerSubCollections == null ? null
                : model == parentRepo.model() ? new LinkedHashMap<>(eagerSubCollections)
                : getSubcollectionsByPath(eagerSubCollections);

        if (loadLazySubcollections != null && !loadLazySubcollections.isEmpty() && subCollections != null) {
            Map<String, List<DslObject>> lazySubcollections = model == parentRepo.model() ?
                    parentRepo.getLazySubCollections() : getSubcollectionsByPath(parentRepo.getLazySubCollections());
            if (lazySubcollections != null) {
                for (Map.Entry<String, List<DslObject>> entry : lazySubcollections.entrySet()) {
                    if (loadLazySubcollections.contains(entry.getKey())) {
                        subCollections.put(entry.getKey(), entry.getValue());
                    }
                }
            }
        }

        if (subCollections == null || !isSubCollectionPaged(subCollections)) {
            return convertDocument(getNextDocument(), true);
        }
        return getNextPagedScoped(subCollections);
    }

    /**
     * Decides once per cursor whether the eager sub-collections are paged.
     *
     * <p>Without a projection everything is paged; with a projection only sub-collections touched by
     * a projected path are paged. The verdict is cached after the first call.</p>
     *
     * @param eagerSubCollections eager sub-collections
     * @return {@code true} when sub-collections are loaded page by page
     */
    public boolean isSubCollectionPaged(Map<String, List<DslObject>> eagerSubCollections) {
        if (!subCollectionInit) {
            subCollectionInit = true;
            subCollectionPaged = projection == null
                    || eagerSubCollections.keySet().stream().anyMatch(this::isProjectedSubCollection);
        }
        return subCollectionPaged;
    }

    /**
     * Reports whether the given path is touched by the projection.
     *
     * @param path sub-collection path
     * @return {@code true} when the path is not restricted by a projection or is projected
     */
    private boolean isProjectedSubCollection(String path) {
        return projection == null
                || projection.stream().anyMatch(proj -> path.startsWith(proj) || proj.startsWith(path));
    }

    /**
     * Loads one page of parent rows together with its sub-collection rows and buffers the converted
     * entities.
     *
     * @param eagerSubCollections eager sub-collections to load
     * @return next buffered entity
     */
    public MapExt getNextPagedScoped(Map<String, List<DslObject>> eagerSubCollections) {
        if (paged == null || paged.isEmpty()) {
            new PagedSubCollectionLoader().loadPage(eagerSubCollections);
        }
        return paged.removeLast();
    }

    /**
     * Reports whether another entity is available either from the buffered page or the underlying
     * cursor.
     *
     * @return {@code true} when {@link #next()} can be called
     */
    @Override
    public boolean hasNext() {
        boolean result;
        if (paged == null || paged.isEmpty()) {
            result = cursor.hasNext();
        } else {
            result = true;
        }

        if (firstRead == 0) {
            firstRead = System.currentTimeMillis();
        }
        return result;
    }

    /**
     * Returns the next entity, reconciled with the entity cache when cache lookup or caching is
     * enabled.
     *
     * @return next entity
     */
    @Override
    public MapExt next() {
        rowsRead++;
        MapExt ret = getNextPaged(loadLazySubcollections);

        if (cacheLookup || cachingEnabled) {
            ret = reconcileWithCache(ret);
        }
        return ret;
    }

    /**
     * Reconciles a freshly read entity with the entity cache.
     *
     * @param read freshly read entity
     * @return entity to be returned to the caller
     */
    private MapExt reconcileWithCache(MapExt read) {
        MapExt cached = repositoryManager.cached(read);
        if (cached == null) {
            return cachingEnabled ? cacheReadEntity(read) : read;
        }
        return reconcileCachedEntity(cached, read);
    }

    /**
     * Stores a freshly read entity in the entity cache.
     *
     * @param ret freshly read entity
     * @return entity to be returned to the caller
     */
    private MapExt cacheReadEntity(MapExt ret) {
        repositoryManager.put(ret, projection);
        if (trackChangesEnabled) {
            repositoryManager.trackChanges(ret, projection);
        }
        return cloneCachedEntity ? CloneUtils.clone(ret) : ret;
    }

    /**
     * Merges a freshly read entity into the cached entity and updates the cached projection.
     *
     * @param cached cached entity
     * @param read   freshly read entity
     * @return entity to be returned to the caller
     */
    private MapExt reconcileCachedEntity(MapExt cached, MapExt read) {
        Object uniqueId = repositoryManager.getRepository().entityId(cached);
        Set<String> existingProjection = repositoryManager.projection(uniqueId);

        if (existingProjection != null) {
            merge(cached, read, existingProjection);
        }

        mergeCachedOriginal(cached, read, existingProjection);

        if (existingProjection != null) {
            repositoryManager.mergeProjection(uniqueId, projection);
        }
        // return cached entity if exists
        return cloneCachedEntity ? CloneUtils.clone(cached) : cached;
    }

    /**
     * Merges the read values into the original cached entity, or tracks the cached entity as changed
     * when no original is cached yet.
     *
     * @param cached             cached entity
     * @param read               freshly read entity
     * @param existingProjection projection of the cached entity, may be {@code null}
     */
    private void mergeCachedOriginal(MapExt cached, MapExt read, Set<String> existingProjection) {
        MapExt original = repositoryManager.original(cached);
        if (original == null) {
            if (trackChangesEnabled) {
                repositoryManager.trackChanges(cached, projection);
            }
            return;
        }
        if (existingProjection != null) {
            merge(original, CloneUtils.clone(read), existingProjection);
        }
    }

    /**
     * Builds the tag map shared by both query timers.
     *
     * @param collectionName collection name
     * @param queryName      query name
     * @return tag map
     */
    private static Map<String, Object> queryTags(String collectionName, String queryName) {
        Map<String, Object> tags = new LinkedHashMap<>();
        tags.put("operation", "select");
        tags.put("collection", collectionName);
        tags.put("query-name", queryName);
        return tags;
    }

    /**
     * Loads one page of parent rows together with the sub-collection rows of that page and buffers
     * the converted entities in {@link DatabaseEntityCursor#paged}.
     */
    @SuppressWarnings("unchecked")
    private final class PagedSubCollectionLoader {

        /**
         * Loads and buffers the next page.
         *
         * @param eagerSubCollections eager sub-collections to load
         */
        void loadPage(Map<String, List<DslObject>> eagerSubCollections) {
            initTrackedSubCollections(eagerSubCollections);
            List<Document> tempPage = readPage();
            PageFields fields = pageFields();
            List<Object> entityIds = collectEntityIds(tempPage, fields);
            loadSubCollections(eagerSubCollections, entityIds, fields);
            materializePage(tempPage);
        }

        /**
         * Initializes sub-entity tracking for the collections of the page and creates the page
         * buffer.
         *
         * @param eagerSubCollections sub-collections of the model
         */
        private void initTrackedSubCollections(Map<String, List<DslObject>> eagerSubCollections) {
            List<String> subCollections = new ArrayList<>();
            for (Map.Entry<String, List<DslObject>> entry : eagerSubCollections.entrySet()) {
                for (DslObject sub : entry.getValue()) {
                    subCollections.add(sub.getSubCollection().getName());
                }
            }
            transactionContext.getEntityManager().initTrackedSubEntities(subCollections);
            if (paged == null) {
                paged = new ArrayList<>();
            }
        }

        /**
         * Reads up to {@code pageSize} documents from the underlying cursor.
         *
         * @return documents of the page
         */
        private List<Document> readPage() {
            List<Document> tempPage = new ArrayList<>();
            for (int i = 0; i < pageSize; i++) {
                tempPage.add(getNextDocument());
                if (!cursor.hasNext()) {
                    break;
                }
            }
            return tempPage;
        }

        /**
         * Resolves the id and partition columns of the parent rows.
         *
         * @return resolved page fields
         */
        private PageFields pageFields() {
            EntityRepository parentRepo = repositoryManager.getRepository();
            DslProperty entityIdProp = parentRepo.model().getEntityIdProperty();
            DslProperty partitionProp = parentRepo.model().getPartitionProperty();
            String entityIdField = SqlQueryUtils.specificName(parentRepo.entityIdField(), entityIdProp);
            String partitionField = partitionProp != null
                    ? SqlQueryUtils.specificName(partitionProp.getPropertyId(), partitionProp) : null;
            return new PageFields(entityIdField, partitionField, entityIdProp, partitionProp);
        }

        /**
         * Extracts the id values of the page rows.
         *
         * @param tempPage documents of the page
         * @param fields   resolved id and partition columns
         * @return id value per row, or a map of id and partition values when partitioned
         */
        private List<Object> collectEntityIds(List<Document> tempPage, PageFields fields) {
            List<Object> entityIds = new ArrayList<>();
            for (Document doc : tempPage) {
                entityIds.add(pageEntityId(doc, fields));
            }
            return entityIds;
        }

        /**
         * Returns the id value of one-page row, or a map of id and partition values when the model is
         * partitioned.
         *
         * @param doc    page row
         * @param fields resolved id and partition columns
         * @return id value or id/partition map
         */
        private Object pageEntityId(Document doc, PageFields fields) {
            if (fields.partitionProp() == null) {
                return doc.get(fields.entityIdField());
            }
            Map<String, Object> result = new LinkedHashMap<>();
            result.put(fields.entityIdField(), doc.get(fields.entityIdField()));
            result.put(fields.partitionField(), doc.get(fields.partitionField()));
            return result;
        }

        /**
         * Loads the projected sub-collections of the page.
         *
         * @param eagerSubCollections sub-collections of the model
         * @param entityIds           parent ids of the page
         * @param fields              resolved id and partition columns
         */
        private void loadSubCollections(Map<String, List<DslObject>> eagerSubCollections,
                                        List<Object> entityIds,
                                        PageFields fields) {
            Set<String> loadedCollections = new HashSet<>();
            for (Map.Entry<String, List<DslObject>> entry : eagerSubCollections.entrySet()) {
                if (!isProjectedSubCollection(entry.getKey())) {
                    continue;
                }
                for (DslObject subModel : entry.getValue()) {
                    loadSubCollection(subModel, entityIds, fields, loadedCollections);
                }
            }
        }

        /**
         * Loads and tracks the rows of one sub-collection for the page.
         *
         * @param subModel          sub-collection model
         * @param entityIds         parent ids of the page
         * @param fields            resolved id and partition columns
         * @param loadedCollections collections already loaded for the page
         */
        private void loadSubCollection(DslObject subModel,
                                       List<Object> entityIds,
                                       PageFields fields,
                                       Set<String> loadedCollections) {
            String colName = subModel.getSubCollection().getName();
            if (loadedCollections.contains(colName)) {
                return;
            }

            MongoCollection<Document> col = getClientFactory().getCollection(colName, subModel);
            Bson filterIn = buildSubCollectionFilter(subModel, entityIds, fields);
            Bson itemIdSort = Sorts.ascending(
                    subModel.getItemIdProperties().stream()
                            .map(DslProperty::getPropertyId)
                            .toList()
            );

            findSubCollection(col, filterIn, itemIdSort).forEach((Document subDoc) -> {
                DbUtils.convertFlatToSubObjects(subDoc, subModel);
                genericMapper.apply(transactionContext, subDoc, subModel);
                transactionContext.getEntityManager().trackSubEntity(colName, subDoc, subModel);
            });
            loadedCollections.add(colName);
        }

        /**
         * Finds the sub-collection rows, using the SQL query variant when the collection is SQL
         * backed.
         *
         * @param col        sub-collection collection
         * @param filterIn   parent id filter
         * @param itemIdSort sort of the item id properties
         * @return matching rows
         */
        private FindIterable<Document> findSubCollection(MongoCollection<Document> col, Bson filterIn, Bson itemIdSort) {
            if (col instanceof SqlQueryCollection) {
                AnyQuery query = new AnyQuery(filterIn);
                query.getSqlQuery().setWith(withClause);
                query.sort(itemIdSort);
                return col.find(query.getSqlQuery());
            }
            return col.find(filterIn).sort(itemIdSort);
        }

        /**
         * Builds the filter selecting the sub-collection rows of the buffered page: an id-table
         * filter for SQL storage with more than one parent, otherwise an equality filter on the
         * first parent id.
         *
         * @param subModel  sub-collection model
         * @param entityIds parent ids of the page
         * @param fields    resolved id and partition columns
         * @return filter selecting the sub-collection rows
         */
        private Bson buildSubCollectionFilter(DslObject subModel, List<Object> entityIds, PageFields fields) {
            EntityRepository parentRepo = repositoryManager.getRepository();
            SubFields subFields = resolveSubFields(subModel, parentRepo.entityIdField(),
                    parentRepo.model().getEntityIdProperty(), subModel.getPartitionProperty());

            if (Mode.isSql && entityIds.size() > 1) {
                return sqlSubCollectionFilter(subModel, entityIds, fields, subFields);
            }
            return idSubCollectionFilter(entityIds, fields, subFields);
        }

        /**
         * Builds the SQL specific filter based on the temporary id table, using a join when the
         * sub-collection is partitioned and an {@code IN} subquery otherwise.
         */
        private Bson sqlSubCollectionFilter(DslObject subModel,
                                            List<Object> entityIds,
                                            PageFields fields,
                                            SubFields subFields) {
            EntityRepository parentRepo = repositoryManager.getRepository();
            String oneCol = fields.entityIdProp().getPropertyId();

            if (tmpTableIds == null) {
                tmpTableIds = createTempTableIds(parentRepo, oneCol, entityIds, fields);
            }
            oneCol = parentRepo.objectNameLiteral(oneCol);
            if (fields.entityIdProp().getType() != subFields.idProp().getType()) {
                oneCol = SpecificSqlQueryUtils.castId(oneCol, subFields.idProp().getType().toString());
            }

            if (subFields.subPartitionProp() == null) {
                return sqlInFilter(subModel, subFields.subEntityIdField(), oneCol, fields.entityIdProp());
            }
            return sqlJoinFilter(fields, oneCol, subFields.subPartitionProp().getPropertyId());
        }

        /**
         * Creates the temporary table with the page parent ids and returns its name.
         *
         * @param parentRepo parent repository
         * @param oneCol     single id column name
         * @param entityIds  parent ids of the page
         * @param fields     resolved id and partition columns
         * @return temporary table name
         */
        private String createTempTableIds(EntityRepository parentRepo,
                                          String oneCol,
                                          List<Object> entityIds,
                                          PageFields fields) {
            String tempTable = "subIn" + parentRepo.getBeanName();
            if (fields.partitionProp() == null) {
                return parentRepo.createOneColumnTempTable(tempTable, oneCol, fields.entityIdProp(), entityIds);
            }
            Map<String, DslProperty> cols = new LinkedHashMap<>();
            cols.put(fields.entityIdField(), fields.entityIdProp());
            cols.put(fields.partitionField(), fields.partitionProp());
            return parentRepo.createTempTable(tempTable, cols, (Iterable) entityIds);
        }

        /**
         * Builds an {@code IN} filter against the temporary id table.
         *
         * @param subModel         sub-collection model
         * @param subEntityIdField parent id column of the sub-collection
         * @param oneCol           id expression of the temporary table
         * @param origProp         parent id property
         * @return SQL expression filter
         */
        private Bson sqlInFilter(DslObject subModel,
                                 String subEntityIdField,
                                 String oneCol,
                                 DslProperty origProp) {
            String column = repositoryManager.getRepository().objectNameLiteral(subEntityIdField);
            if (subModel != null && subModel.getJson()) {
                column = " data ->> '" + column + "' ";
            }
            if (origProp != null && origProp.getType() == DslType.String) {
                column += " :: varchar ";
            }
            return Filters.expr(column + " IN (SELECT " + oneCol + " FROM " + tmpTableIds + ")");
        }

        /**
         * Builds a join between the temporary id table and the sub-collection table.
         *
         * @param fields            resolved id and partition columns
         * @param oneCol            id expression of the temporary table
         * @param subPartitionField sub-collection partition column
         * @return SQL expression join filter
         */
        private Bson sqlJoinFilter(PageFields fields, String oneCol, String subPartitionField) {
            EntityRepository parentRepo = repositoryManager.getRepository();
            return SqlQueryUtils.exprJoin(tmpTableIds + " ON " + tmpTableIds + "."
                    + parentRepo.objectNameLiteral(fields.entityIdField()) + " = {table}." + oneCol + " AND "
                    + tmpTableIds + "." + parentRepo.objectNameLiteral(subPartitionField)
                    + " = {table}." + parentRepo.objectNameLiteral(subPartitionField));
        }

        /**
         * Builds an equality filter on the first parent id of the page (and its partition value when
         * the model is partitioned); used when the temporary table path is not applicable.
         *
         * @param entityIds parent ids of the page (only the first is used)
         * @param fields    resolved id and partition columns
         * @param subFields resolved sub-collection id and partition fields
         * @return equality filter
         */
        private Bson idSubCollectionFilter(List<Object> entityIds, PageFields fields, SubFields subFields) {
            if (subFields.subPartitionProp() == null) {
                return Filters.eq(subFields.subEntityIdField(), DbUtils.simpleIdConvert(subFields.idProp().getType(), entityIds.getFirst()));
            }
            Map firstRow = (Map) entityIds.getFirst();
            return Filters.and(
                    Filters.eq(subFields.subEntityIdField(), DbUtils.simpleIdConvert(subFields.idProp().getType(), firstRow.get(fields.entityIdField()))),
                    Filters.eq(fields.partitionField(), firstRow.get(fields.partitionField()))
            );
        }

        /**
         * Converts the page rows in reverse order into the buffer, then clears the tracked
         * sub-entities and the temporary table id.
         *
         * @param tempPage documents of the page
         */
        private void materializePage(List<Document> tempPage) {
            for (int i = tempPage.size() - 1; i >= 0; i--) {
                paged.add(convertDocument(tempPage.get(i), false));
            }
            transactionContext.getEntityManager().clearTrackedSubEntities();
            if (tmpTableIds != null) {
                tmpTableIds = null;
            }
        }

        /**
         * Resolves the parent id column of a sub-collection, the property matching it and the
         * sub-collection partition property.
         *
         * <p>Specific for events where the id type can be different.</p>
         */
        private static SubFields resolveSubFields(DslObject subModel,
                                                  String defaultEntityIdField,
                                                  DslProperty defaultIdProp,
                                                  DslProperty subPartitionProp) {
            List<DslProperty> parentIdProps = subModel.getParentIdProperties();
            if (parentIdProps == null) {
                return new SubFields(defaultIdProp, defaultEntityIdField, subPartitionProp);
            }
            if (parentIdProps.size() == 1) {
                DslProperty prop = parentIdProps.getFirst();
                return new SubFields(prop, prop.getPropertyId(), subPartitionProp);
            }
            // match by parentIdName if it exists
            for (DslProperty prop : parentIdProps) {
                if (defaultEntityIdField.equals(prop.getParentIdName())) {
                    return new SubFields(prop, prop.getPropertyId(), subPartitionProp);
                }
            }
            return new SubFields(defaultIdProp, defaultEntityIdField, subPartitionProp);
        }

        /**
         * Id and partition columns of the buffered page.
         *
         * @param entityIdField  database column of the entity id
         * @param partitionField database column of the partition value, may be {@code null}
         * @param entityIdProp   model property of the entity id
         * @param partitionProp  model property of the partition value, may be {@code null}
         */
        private record PageFields(String entityIdField,
                                  String partitionField,
                                  DslProperty entityIdProp,
                                  DslProperty partitionProp) {
        }

        /**
         * Parent id column of a sub-collection, the property it matches and its partition property.
         *
         * @param idProp           property used to convert the parent id
         * @param subEntityIdField parent id column of the sub-collection
         * @param subPartitionProp sub-collection partition property, may be {@code null}
         */
        private record SubFields(DslProperty idProp,
                                 String subEntityIdField,
                                 DslProperty subPartitionProp) {
        }
    }
}
