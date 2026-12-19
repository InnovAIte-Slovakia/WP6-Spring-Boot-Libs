// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.database.SqlQuery;

/**
 * Finder that additionally supports SQL queries.
 *
 * <p>Extends {@link EntityFinder} with methods to set a SQL query or wrap an existing
 * {@link SqlQuery} descriptor.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntitySqlFinder extends EntityFinder {

    /**
     * Sets the SQL query text.
     *
     * @param query SQL query string
     * @return this finder
     */
    EntitySqlFinder sqlQuery(String query);

    /**
     * Wraps an existing SQL query descriptor.
     *
     * @param sqlQuery SQL query to wrap
     * @return this finder
     */
    EntitySqlFinder sqlQuery(SqlQuery sqlQuery);
}
