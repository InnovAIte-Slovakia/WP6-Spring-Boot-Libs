// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.util;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.database.DbNameResolver;
import com.gratex.bl.sql.JoinMode;
import com.mongodb.client.model.Filters;
import org.bson.conversions.Bson;
import org.bson.types.Binary;
import org.springframework.security.crypto.codec.Hex;

/**
 * SQL rendering helpers shared by the database specific {@code SqlQueryUtils} implementations.
 *
 * <p>The class is intentionally extendable: every SQL driver module supplies the platform-dependent
 * parts (join expressions, retry detection, column naming and temporary table names) in its own
 * subclass.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public class SqlQueryUtilsBase {

    /**
     * Renders an iterable as a comma separated SQL value list.
     *
     * <p>Numbers and booleans are rendered without quotes, binary values as a {@code 0x} hex
     * literal and everything else is single quoted. A {@code null} element is rendered as the
     * quoted text {@code 'null'} because it falls into the quoting branch.</p>
     *
     * @param values values to render
     * @return comma separated SQL value list, empty for an empty iterable
     */
    public static String join(Iterable<?> values) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (Object value : values) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            if (value instanceof Number || value instanceof Boolean) {
                sb.append(value);
            } else if (value instanceof Binary) {
                sb.append("0x");
                sb.append(new String(Hex.encode(((Binary) value).getData())));
            } else {
                sb.append("'");
                sb.append(value);
                sb.append("'");
            }
        }
        return sb.toString();
    }

    /**
     * Renders one {@code {prefix_index}} placeholder per value.
     *
     * <p>Established quirk: the index counter is never incremented, so every placeholder uses index
     * zero.</p>
     *
     * @param paramPrefix placeholder prefix
     * @param values      values to render placeholders for
     * @return comma separated placeholders, empty for an empty iterable
     */
    public static String joinParams(String paramPrefix, Iterable<?> values) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        int i = 0;
        for (Object value : values) {
            if (!first) {
                sb.append(",");
            }
            first = false;
            sb.append('{');
            sb.append(paramPrefix);
            sb.append('_');
            sb.append(i);
            sb.append('}');
        }
        return sb.toString();
    }

    /**
     * Renders a binary value as a lowercase {@code 0x} hex literal.
     *
     * @param binary binary value
     * @return hex literal
     */
    public static String binaryLiteral(Binary binary) {
        return "0x" + new String(Hex.encode(binary.getData()));
    }

    /**
     * Resolves a table name through the configured {@link DbNameResolver}.
     *
     * @param nm logical table name
     * @return resolved table name, or {@code nm} when no resolver is configured
     */
    public static String tableName(String nm) {
        DbNameResolver r = ApplicationEnvironment.getDbNameResolver();
        if (r == null) {
            return nm;
        }
        return r.tableName(nm);
    }

    /**
     * Builds a MongoDB {@code $expr} filter from the query, passing {@link JoinMode#join} as its
     * argument.
     *
     * @param query join expression
     * @return expression document
     */
    public static Bson exprJoin(String query) {
        return Filters.expr(query, JoinMode.join);
    }
}
