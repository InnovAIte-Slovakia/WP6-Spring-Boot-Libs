// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.sql.SpecificSqlQueryUtils;

/**
 * PostgreSQL specific SQL rendering helpers.
 *
 * <p>Adds PostgreSQL retry detection, equality rendering, column-name resolution and session
 * temporary table naming on top of {@link SqlQueryUtilsBase}.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class SqlQueryUtils extends SqlQueryUtilsBase {

    /**
     * Reports whether the given failure is a transient database error worth retrying.
     *
     * <p>A failure is retryable when the platform specific check recognizes it or when its message
     * contains the case-sensitive text {@code deadlock}. A {@code null} throwable is not tolerated
     * (established quirk: dereferencing it fails with a {@link NullPointerException}).</p>
     *
     * @param ex failure to inspect
     * @return {@code true} when the operation may be retried
     */
    public static boolean isDbRetryException(Throwable ex) {
        if (SpecificSqlQueryUtils.isDbRetryException(ex)) {
            return true;
        }

        return ex.getMessage() != null && ex.getMessage().contains("deadlock");
    }

    /**
     * Renders a string equality predicate, or an {@code is null} predicate for a {@code null}
     * value.
     *
     * @param value compared value
     * @return SQL predicate fragment
     */
    public static String stringEqualOrNull(String value) {
        if (value == null) {
            return " is null ";
        }
        return " = '" + value + "' ";
    }

    /**
     * Resolves the database column name for a model item.
     *
     * <p>A localized property keeps a two character name (the language code) and otherwise uses its
     * configured column name. Objects use their configured column name. Everything else keeps the
     * supplied logical name.</p>
     *
     * @param name    logical name
     * @param current model item, may be {@code null}
     * @return resolved column name
     */
    public static String specificName(String name, DslModelItem current) {
        if (current instanceof DslProperty prop && prop.getColumnName() != null) {
            if (prop.isLocalized() && name.length() == 2) {
                return name;
            }
            return prop.getColumnName();
        } else if (current instanceof DslObject && ((DslObject) current).getColumnName() != null) {
            return ((DslObject) current).getColumnName();
        }

        return name;
    }

    /**
     * Builds the PostgreSQL session temporary table name for a base name.
     *
     * <p>Established quirk: the database name is hardcoded to {@code myDb} and the name is suffixed
     * with the current thread id.</p>
     *
     * @param baseName base table name
     * @return quoted temporary table name
     */
    public static String tempTableName(String baseName) {
        String dbName = "myDb"; // ApplicationEnvironment.clientFactory.database.name

        String postfix = "_" + dbName + "_" + Thread.currentThread().threadId();
//        String postfix =  '_' + ApplicationEnvironment.applicationInstanceId + '_' + Thread.currentThread().id
        return "\"tmp" + baseName + postfix + "\"";
    }
}
