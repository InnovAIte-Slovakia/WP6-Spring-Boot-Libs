// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Traversable;
import com.mongodb.client.model.Collation;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Builder for queries implemented according to the MongoDB Java driver 3.x syntax.
 *
 * <p>Provides fluent methods for filtering, sorting, projecting, limiting and skipping, as well as
 * controlling caching, logging, validity and security filters. Results can be streamed via
 * {@link #entityCursor()} or materialised with {@link #toArray()}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityFinder extends Traversable<MapExt> {
    /**
     * @param projection criteria built with Projection helper class
     *                   syntax is the same as Projections in mongo 3.5 java driver
     * @return find query builder
     */
    EntityFinder projection(Bson projection);

    /**
     * @param sort criteria built with Sort helper class
     *             syntax is the same as Sorts in mongo 3.5 java driver
     * @return find query builder
     */
    EntityFinder sort(Bson sort);

    /**
     * @param query append filter criteria built with Filter helper class. Append is applied with and operator
     *              Query syntax is the same as Filters in mongo 3.5 java driver
     * @return find query builder
     */
    EntityFinder filter(Bson query);

    /**
     * Sets the query descriptor.
     *
     * @param query query descriptor
     * @return this finder
     */
    EntityFinder query(AnyQuery query);

    /**
     * Sets the entity model used to interpret query results.
     *
     * @param model entity model
     * @return this finder
     */
    EntityFinder model(DslObject model);

    /**
     *
     * @return iterates cursor and returns array. based on mongo driver
     */
    List<MapExt> toArray();

    /**
     * returns first record from cursor. This is alternative to findOne in mongo db shell
     */
    MapExt first();

    /**
     * Returns the first record matching the predicate.
     *
     * @param block predicate to test
     * @return first matching entity, or {@code null}
     */
    MapExt findFirst(Predicate<? super MapExt> block);

    /**
     * Returns all records matching the predicate.
     *
     * @param block predicate to test
     * @return collection of matching entities
     */
    Collection<MapExt> findAll(Predicate<? super MapExt> block);

    /**
     * returns cursor that can be iterated
     */
    EntityCursor entityCursor();

    default AutoCloseableIterable<MapExt> closeableIterable() {
        return new AutoCloseableIterable<MapExt>() {
            final List<EntityCursor> entityCursors = new ArrayList<>(1);

            @Override
            public Iterator<MapExt> iterator() {
                EntityCursor e = EntityFinder.this.entityCursor();
                entityCursors.add(e);
                return e;
            }

            @Override
            public void close() throws Exception {
                Exception exc = null;
                for (EntityCursor e : entityCursors) {
                    try {
                        e.close();
                    } catch (Exception ex) {
                        if (exc == null) exc = ex;
                        else exc.addSuppressed(ex);
                    }
                }
                if (exc != null) {
                    throw exc;
                }
            }
        };
    }

    default void forEach(Consumer<? super MapExt> action) {
    }

    /**
     * returns count of records satisfied by query
     */
    long count();

    /**
     * Limits the result to distinct values of the given field.
     *
     * @param distinctField field name to return distinct values for
     * @return this finder
     */
    EntityFinder distinct(String distinctField);

    /**
     * Enables or disables distinct mode (no-op when distinct is set per-field).
     *
     * @param distinct {@code true} to return only distinct documents
     * @return this finder
     */
    EntityFinder distinct(boolean distinct);

    /**
     * Default value is true
     *
     * @param enable set false if security filter should be skipped
     * @return this finder
     */
    EntityFinder securityFilter(boolean enable);

    /**
     * Default value is true
     *
     * @param enable set false to skip validity filter ( by default gt(dateFrom, getTransactionTime) )
     * @return this finder
     */
    EntityFinder validityFilter(boolean enable);

    /**
     * Enables or disables searching the entity cache instead of the database.
     *
     * @param enable {@code true} to search the entity cache
     * @return this finder
     */
    EntityFinder searchEntityCache(boolean enable);

    /**
     * This method is used to optimize amount of log entries for specific recursively executed queries
     * Default value is true
     *
     * @param enable set false if this database query should be logged with INFO level. Otherwise DEBUG level is used
     * @return this finder
     */
    EntityFinder logging(boolean enable);

    /**
     * This method is used to control caching entities into entity cache.
     * Only for reports and large datasets it make sense
     * to disable caching
     * Default value is true
     *
     * @param enable set false result entities should not be cached
     * @return this finder
     */
    EntityFinder cacheAdd(boolean enable);

    /**
     * if false then entity cache is completely skipped and data are returned directly from database.
     * should be set to false only when there is serious reason
     * default is true
     *
     * @param enable {@code true} to use the entity cache, {@code false} to skip it
     * @return this finder
     */
    EntityFinder cacheLookup(boolean enable);

    /**
     * Enables or disables caching of result entities into the entity cache.
     *
     * @param enable {@code true} to cache entities, {@code false} to return them directly
     * @return this finder
     */
    EntityFinder cache(boolean enable);

    /**
     * Loads the given lazy sub-collections for each result entity.
     *
     * @param subcollections sub-collection names to eagerly load
     * @return this finder
     */
    EntityFinder loadLazySubcollections(Collection<String> subcollections);

    /**
     * Enables or disables returning entities from history.
     *
     * @param enable {@code true} to include historical entities
     * @return this finder
     */
    EntityFinder history(boolean enable);

    /**
     * This method is used to control if original entity value should be automatically put into entity cache
     * Set this flag to true if entities read from database will be modified and persisted back to DB.
     * Default value is false
     *
     * @param enable {@code true} to enable tracking of original entity values for change detection
     * @return this finder
     */
    EntityFinder trackChanges(boolean enable);

    /**
     * Clones cached entities before returning them.
     *
     * @param enable {@code true} to clone cached entities
     * @return this finder
     */
    EntityFinder cloneCachedEntity(boolean enable);

    /**
     * Sets the limit to apply.
     *
     * @param limit the limit
     * @return this
     * @mongodb.driver.manual reference/method/cursor.limit/#cursor.limit Limit
     */
    EntityFinder limit(int limit);

    /**
     * Sets the number of documents to skip.
     *
     * @param skip the number of documents to skip
     * @return this
     * @mongodb.driver.manual reference/method/cursor.skip/#cursor.skip Skip
     */
    EntityFinder skip(int skip);

    /**
     * Sets the collation options
     *
     * <p>A null value represents the server default.</p>
     *
     * @param collation the collation options to use
     * @return this
     */
    EntityFinder collation(Collation collation);

    /**
     * Sets a comment for the query.
     *
     * @param comment query comment
     * @return this finder
     */
    EntityFinder comment(String comment);

    /**
     * Sets the query name for logging.
     *
     * @param name query name
     * @return this finder
     */
    EntityFinder name(String name);

    /**
     * Restricts the query to the given entity ids.
     *
     * @param entityIds entity ids to look up
     * @return this finder
     */
    EntityFinder lookupEntityIds(Iterable<Object> entityIds);

    /**
     * @return repository that owns this finder
     */
    EntityRepository getRepository();

    /**
     * Skips type conversion of property values.
     *
     * @return this finder
     */
    EntityFinder skipTypeConversion();
}
