// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.database.SqlQuery;
import com.gratex.bl.dsl.DslObject;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.conversions.Bson;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Fluent query descriptor shared by the SQL and MongoDB repository stacks.
 *
 * <p>A query is one of three kinds: a SQL query wrapped in an optional {@link SqlQuery}, a raw
 * MongoDB {@link Bson} filter (also stored on an empty {@link SqlQuery}), or an aggregation
 * pipeline expressed as a list of {@link Bson} stages. The builder methods mutate this instance and
 * return it, so calls can be chained; {@link #model(DslObject)}, {@link #projection(Bson)},
 * {@link #sort(Bson)}, {@link #limit(int)} and {@link #skip(int)} carry read options while
 * {@link #name(String)} labels the query.</p>
 *
 * <p>Established quirks are preserved: {@link #isEmpty()} dereferences the name unconditionally
 * (so a {@code null} name makes it throw), {@link #alias(String)} and
 * {@link #readMapper(Function)} dereference the wrapped {@link SqlQuery} without a null guard, and
 * {@link #params(Map)} fails its {@link Assert} check when no SQL query is wrapped.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
@NoArgsConstructor
public class AnyQuery {

    /** Optional entity model used to interpret the query result; {@code null} when not set. */
    private DslObject model;

    /** Wrapped SQL query; {@code null} for a pure aggregation query. */
    private SqlQuery sqlQuery;

    /** Optional MongoDB projection applied to the result. */
    private Bson projection;

    /** Optional MongoDB sort applied to the result. */
    private Bson sort;

    /** Aggregation pipeline stages; a non-{@code null} value marks an aggregation query. */
    private List<Bson> stages;

    /** Maximum number of rows to return; {@code 0} means no limit. */
    private int limit = 0; // no limit

    /** Number of rows to skip; {@code 0} means no offset. */
    private int skip = 0; // no offset

    /** Optional label identifying the query; starts as the empty string. */
    private String name = "";

    /** Optional fields used by the repository to split the query for parallel fetching. */
    private List<String> firstMatchFields;

    /** Whether a MongoDB aggregation may spill to disk. */
    private boolean allowDiskUse = true;

    /**
     * Creates a SQL query from the given SQL text with an empty alias.
     *
     * @param query SQL text
     */
    public AnyQuery(String query) {
        this.sqlQuery = new SqlQuery(query);
    }

    /**
     * Creates a SQL query from the given SQL text and alias.
     *
     * @param query SQL text
     * @param alias query alias, {@code null} is normalized to the empty string by {@link SqlQuery}
     */
    public AnyQuery(String query, String alias) {
        this.sqlQuery = new SqlQuery(query, alias);
    }

    /**
     * Wraps an existing {@link SqlQuery} instance without copying it.
     *
     * @param sqlQuery SQL query to wrap
     */
    public AnyQuery(SqlQuery sqlQuery) {
        this.sqlQuery = sqlQuery;
    }

    /**
     * Creates a MongoDB query from a {@link Bson} filter, stored on an otherwise empty
     * {@link SqlQuery}.
     *
     * @param where MongoDB filter
     */
    public AnyQuery(Bson where) {
        this.sqlQuery = new SqlQuery(null);
        filter(where);
    }

    /**
     * Creates an aggregation query from the given pipeline stages.
     *
     * @param stages aggregation stages, kept by reference
     */
    public AnyQuery(List<Bson> stages) {
        this.stages = stages;
    }

    /**
     * Static factory for a SQL query built from SQL text.
     *
     * @param query SQL text
     * @return new SQL query
     */
    public static AnyQuery sqlQuery(String query) {
        return new AnyQuery(new SqlQuery(query));
    }

    /**
     * Static factory that wraps an existing {@link SqlQuery} instance.
     *
     * @param query SQL query to wrap
     * @return new query wrapping the given instance
     */
    public static AnyQuery sqlQuery(SqlQuery query) {
        return new AnyQuery(query);
    }

    /**
     * Static factory for a MongoDB query built from a filter.
     *
     * @param filter MongoDB filter
     * @return new filter query
     */
    public static AnyQuery query(Bson filter) {
        return new AnyQuery(filter);
    }

    /**
     * Static factory for an aggregation query built from pipeline stages.
     *
     * @param stages aggregation stages, kept by reference
     * @return new aggregation query
     */
    public static AnyQuery aggregate(List<Bson> stages) {
        return new AnyQuery(stages);
    }

    /**
     * Reports whether this query carries no SQL query, no aggregation stages and no name.
     *
     * @return {@code true} when the query is empty
     * @throws NullPointerException when the name is {@code null} (established quirk)
     */
    public boolean isEmpty() {
        return sqlQuery == null && stages == null && name.isEmpty();
    }

    /**
     * Sets the entity model used to interpret the result.
     *
     * @param model entity model
     * @return this query
     */
    public AnyQuery model(DslObject model) {
        this.model = model;
        return this;
    }

    /**
     * Adds SQL bind parameters, expanding collections into indexed parameters.
     *
     * @param map parameter values by name
     * @return this query
     * @throws IllegalArgumentException when no SQL query is wrapped
     */
    public AnyQuery params(Map<String, ?> map) {
        Assert.notNull(sqlQuery, "Params are allowed only for SQL query");
        sqlQuery.params(map);
        return this;
    }

    /**
     * Sets the MongoDB projection.
     *
     * @param projection projection document
     * @return this query
     */
    public AnyQuery projection(Bson projection) {
        this.projection = projection;
        return this;
    }

    /**
     * Sets the MongoDB sort.
     *
     * @param sort sort document
     * @return this query
     */
    public AnyQuery sort(Bson sort) {
        this.sort = sort;
        return this;
    }

    /**
     * Sets the maximum number of rows to return.
     *
     * @param limit row limit, {@code 0} means no limit
     * @return this query
     */
    public AnyQuery limit(int limit) {
        this.limit = limit;
        return this;
    }

    /**
     * Sets the number of rows to skip.
     *
     * @param skip row offset, {@code 0} means no offset
     * @return this query
     */
    public AnyQuery skip(int skip) {
        this.skip = skip;
        return this;
    }

    /**
     * Sets the MongoDB filter, creating an empty {@link SqlQuery} holder when none exists.
     *
     * @param filter MongoDB filter
     * @return this query
     */
    public AnyQuery filter(Bson filter) {
        if (sqlQuery == null) {
            sqlQuery = new SqlQuery(null);
        }
        sqlQuery.setFilter(filter);
        return this;
    }

    /**
     * Enables or disables disk use for MongoDB aggregations using Groovy truth semantics.
     *
     * @param allowDiskUse {@code 0} disables disk use, any other value enables it
     * @return this query
     */
    public AnyQuery allowDiskUse(int allowDiskUse) {
        this.allowDiskUse = allowDiskUse != 0;
        return this;
    }

    /**
     * Sets the query label.
     *
     * @param name query name
     * @return this query
     */
    public AnyQuery name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Sets the alias on the wrapped {@link SqlQuery}.
     *
     * @param name alias
     * @return this query
     * @throws NullPointerException when no SQL query is wrapped (established quirk)
     */
    public AnyQuery alias(String name) {
        this.sqlQuery.setAlias(name);
        return this;
    }

    /**
     * Sets the read mapper on the wrapped {@link SqlQuery}.
     *
     * @param readMapper read mapper function
     * @return this query
     * @throws NullPointerException when no SQL query is wrapped (established quirk)
     */
    public AnyQuery readMapper(Function readMapper) {
        this.sqlQuery.setReadMapper(readMapper);
        return this;
    }

    /**
     * Adds the SQL Server {@code READUNCOMMITTED, NOLOCK} table hint.
     *
     * @return this query
     */
    public AnyQuery withNoLock() {
        return with("READUNCOMMITTED, NOLOCK");
    }

    /**
     * Wraps the given hint text in a {@code WITH (...)} clause, creating an empty
     * {@link SqlQuery} holder when none exists.
     *
     * @param w hint text
     * @return this query
     */
    public AnyQuery with(String w) {
        if (sqlQuery == null) {
            sqlQuery = new SqlQuery(null);
        }
        this.sqlQuery.setWith("WITH (" + w + ")");
        return this;
    }

    /**
     * Returns the MongoDB filter of the wrapped query.
     *
     * @return filter, or {@code null} when no SQL query is wrapped
     */
    public Bson getFilter() {
        if (sqlQuery == null) {
            return null;
        }
        return (Bson) sqlQuery.getFilter();
    }

    /**
     * Sets the fields used by the repository to split the query for parallel fetching.
     *
     * @param firstMatchFields split fields, kept by reference
     * @return this query
     */
    public AnyQuery firstMatchFields(List<String> firstMatchFields) {
        this.firstMatchFields = firstMatchFields;
        return this;
    }

    /**
     * Returns the {@code allowDiskUse} flag (JavaBean {@code is} accessor).
     *
     * @return whether aggregations may spill to disk
     */
    public boolean isAllowDiskUse() {
        return allowDiskUse;
    }

    /**
     * Returns the {@code allowDiskUse} flag (Groovy property accessor).
     *
     * @return whether aggregations may spill to disk
     */
    public boolean getAllowDiskUse() {
        return allowDiskUse;
    }
}
