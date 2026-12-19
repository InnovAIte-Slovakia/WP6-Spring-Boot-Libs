// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.sql;

import com.mongodb.client.MongoCollection;

/**
 * PostgreSQL specific SQL helpers shared by the query and repository layers.
 *
 * <p>Provides the platform-dependent pieces used across the SQL stack: retry detection (called by
 * {@code SqlQueryUtils}), id value casting, JSON data column naming, the SQL command separator, and
 * table drop/recreate. This is a non-instantiable static utility class.</p>
 */
public final class SpecificSqlQueryUtils {

    /**
     * Prevents instantiation of this utility class.
     */
    private SpecificSqlQueryUtils() {
    }

    /**
     * Reports whether the given failure is a transient database error worth retrying.
     *
     * <p>This PostgreSQL implementation does not recognize any retryable exception itself and always
     * returns {@code false}; deadlock detection is performed by {@code SqlQueryUtils} on the
     * exception message.</p>
     *
     * @param ex failure to inspect
     * @return always {@code false}
     */
    public static boolean isDbRetryException(Throwable ex) {
        return false;
    }

    /**
     * Casts an SQL expression to the column type associated with the given logical type.
     *
     * <p>{@code String} maps to {@code varchar}, {@code Int}, {@code Long} and {@code Decimal} map to
     * {@code numeric}, and {@code ObjectId} maps to {@code uuid}. Any other logical type leaves the
     * expression unchanged.</p>
     *
     * @param expression SQL expression to cast
     * @param typeTo     logical target type
     * @return cast expression, or the original expression when the logical type is not supported
     */
    public static String castId(String expression, String typeTo) {
        return switch (typeTo) {
            case "String" -> "cast( " + expression + " as varchar )";
            case "Int", "Long", "Decimal" -> "cast( " + expression + " as numeric )";
            case "ObjectId" -> "cast( " + expression + " as uuid )";
            default -> expression;
        };
    }

    /**
     * Returns the name of the column holding the JSON document data.
     *
     * @return JSON data column name, {@code data}
     */
    public static String getJsonDataColumn() {
        return "data";
    }

    /**
     * Returns the separator used between SQL commands.
     *
     * @return command separator, {@code ;}
     */
    public static String commandSeparator() {
        return ";";
    }

    /**
     * Drops the given collection and recreates it from its metadata.
     *
     * @param collection collection to drop and recreate
     */
    public static void dropCreate(MongoCollection collection) {
        collection.dropCreate();
    }
}
