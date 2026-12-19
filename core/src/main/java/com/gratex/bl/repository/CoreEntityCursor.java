// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.repository;

import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.interfaces.persistence.EntityCursor;
import com.gratex.bl.interfaces.persistence.EntityFinder;
import com.gratex.bl.interfaces.persistence.RepositoryManager;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.observability.ObservabilityUtils;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.util.QueryUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Cursor over an underlying document iterator that maps raw documents to entity maps and reports
 * read metrics and query logs when it is closed.
 */
@Getter
@Setter
public class CoreEntityCursor implements EntityCursor {

    /**
     * Logger of the cursor, named after the {@link EntityFinder} interface.
     */
    public static Logger log = LoggerFactory.getLogger(EntityFinder.class);

    /**
     * Underlying iterator of raw documents.
     */
    private Iterator iterator;

    /**
     * Repository manager providing the collection name and metrics; may be {@code null}.
     */
    private RepositoryManager repositoryManager;

    /**
     * Optional mapper converting raw documents to entity maps.
     */
    private Function<Object, MapExt> readMapper;

    /**
     * Query string used for query logging; may be {@code null}.
     */
    private String queryStr;

    /**
     * Whether observability counters and timers are emitted on {@link #close()}.
     */
    private boolean showMetrics;

    /**
     * Explicit query name; an empty value means the name is derived from the collection.
     */
    private String name = "";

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
     * Creates a cursor for the given repository manager.
     *
     * @param repositoryManager repository manager providing the collection name and metrics
     * @param queryStr          query string used for logging and metrics
     * @param showMetrics       whether observability metrics are emitted on close
     * @param name              explicit query name; empty to derive it from the collection
     */
    public CoreEntityCursor(RepositoryManager repositoryManager,
                            String queryStr,
                            boolean showMetrics,
                            String name) {
        this.repositoryManager = repositoryManager;
        this.queryStr = queryStr;
        this.showMetrics = showMetrics;
        this.name = name;
    }

    /**
     * Sets the underlying document iterator.
     *
     * @param iterator iterator of raw documents
     * @return this cursor, for chaining
     */
    public CoreEntityCursor iterator(Iterator iterator) {
        this.iterator = iterator;
        return this;
    }

    /**
     * Closes the underlying iterator and reports the read metrics and query log.
     *
     * <p>When a repository manager is present, the query name is derived (explicit name or
     * collection name plus {@code -select}) and, if metrics are enabled, the row count, total
     * duration and first-row duration are emitted. When a query string is set, a query taking more
     * than one second is logged as a slow query, otherwise it is logged at info level.</p>
     *
     * @throws IOException declared by the cursor contract; failures of the underlying iterator are
     *                     propagated
     */
    @Override
    public void close() throws IOException {
        closeIterator();

        long sysTime = System.currentTimeMillis();
        long elapsed = sysTime - startTime;
        long elapsedFR = sysTime - firstRead;

        String queryName = "unnamed-query";

        if (repositoryManager != null) {
            String collectionName = repositoryManager.getRepository().getCollectionName();
            queryName = MapUtils.isTruthy(name) ? name : (collectionName + "-select");
            if (showMetrics) {
                ObservabilityUtils.intCounter(
                        ApplicationEnvironmentStatic.getApplicationGroup() + "_query_rows",
                        tags("select", collectionName, queryName),
                        rowsRead
                );

                ObservabilityUtils.timer(
                        ApplicationEnvironmentStatic.getApplicationGroup() + "_query_duration",
                        tags("select", collectionName, queryName),
                        elapsed,
                        TimeUnit.MILLISECONDS
                );

                ObservabilityUtils.timer(
                        ApplicationEnvironmentStatic.getApplicationGroup() + "_query_first_row_duration",
                        tags("select", collectionName, queryName),
                        elapsedFR,
                        TimeUnit.MILLISECONDS
                );
            }
        }

        if (queryStr != null) {
            if (elapsed > 1000) {
                log.warn(
                        "SLOW Query name: {} time: {} , first read time: {} , rows read: {} , optimize indexes for query: {}",
                        queryName, elapsed, elapsedFR, rowsRead, getCmdForLog()
                );
            } else {
                if (log.isInfoEnabled()) {
                    log.info(
                            "Query name: {} time: {} , rows read: {} , for query: {}",
                            queryName, elapsed, rowsRead, getCmdForLog()
                    );
                }
            }
        }
    }

    /**
     * Closes the underlying iterator when it implements {@link AutoCloseable}; failures are
     * propagated without a checked exception.
     */
    @SneakyThrows
    private void closeIterator() {
        if (iterator instanceof AutoCloseable) {
            ((AutoCloseable) iterator).close();
        }
    }

    /**
     * Builds the observability tags of one metric.
     *
     * @param operation      operation name (e.g. {@code select})
     * @param collectionName collection name
     * @param queryName      query name
     * @return tag map with the operation, collection and query name
     */
    private static Map<String, Object> tags(String operation, String collectionName, String queryName) {
        Map<String, Object> tags = new LinkedHashMap<>();
        tags.put("operation", operation);
        tags.put("collection", collectionName);
        tags.put("query-name", queryName);
        return tags;
    }

    /**
     * Returns the query string in the logging form produced by {@link QueryUtils#log(String)}
     * (truncated outside debug mode and with newlines flattened).
     *
     * @return query string for logging
     */
    public String getCmdForLog() {
        return QueryUtils.log(queryStr);
    }

    /**
     * Sets the mapper converting raw documents to entity maps.
     *
     * @param readMapper document-to-entity mapper
     * @return this cursor, for chaining
     */
    public CoreEntityCursor readMapper(Function<?, MapExt> readMapper) {
        this.readMapper = (Function<Object, MapExt>) readMapper;
        return this;
    }

    /**
     * Returns whether the underlying iterator has another document and records the first-read time
     * on the first call.
     *
     * @return {@code true} when another document is available
     */
    @Override
    public boolean hasNext() {
        boolean retVal = iterator.hasNext();
        if (firstRead == 0) {
            firstRead = System.currentTimeMillis();
        }
        return retVal;
    }

    /**
     * Returns the next entity.
     *
     * <p>A raw document is passed through the read mapper when one is set and the document is not
     * already an entity map. The first-read time is recorded when the cursor was read without a
     * preceding {@link #hasNext()} call, and the rows-read counter is incremented.</p>
     *
     * @return next entity
     */
    @Override
    public MapExt next() {
        Object doc = iterator.next();
        if (firstRead == 0) {
            firstRead = System.currentTimeMillis();
        }

        MapExt ret = readMapper != null && !(doc instanceof MapExt)
                ? (MapExt) readMapper.apply(doc)
                : (MapExt) doc;
        rowsRead++;

        return ret;
    }
}
