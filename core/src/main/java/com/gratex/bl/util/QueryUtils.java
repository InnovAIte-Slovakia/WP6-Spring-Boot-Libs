// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.util;

import com.gratex.bl.application.ApplicationEnvironmentStatic;
import com.gratex.bl.utils.Pair;
import com.mongodb.client.model.Filters;
import lombok.experimental.UtilityClass;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static java.util.function.Predicate.not;

/**
 * Utility methods for manipulating BSON queries and rendering them as human-readable RQL strings.
 *
 * <p>This is a non-instantiable utility holder: all members are static and the class has a private
 * generated constructor.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@UtilityClass
public class QueryUtils {

    /**
     * Maximum number of retry attempts used by retrying database operations.
     */
    public static final int MAX_RETRY_COUNT = 100;

    /**
     * Mapping of MongoDB relational operators to their RQL symbols.
     */
    private static final Map<String, String> REL_OPERATORS = Map.of(
            "$eq", "=",
            "$ne", "!=",
            "$gt", ">",
            "$gte", ">=",
            "$lt", "<",
            "$lte", "<="
    );

    /**
     * Mapping of MongoDB collection operators to their RQL equivalents.
     */
    private static final Map<String, String> LIST_OPERATORS = Map.of(
            "$in", "in",
            "$nin", "out"
    );

    /**
     * Combines two BSON conditions with a logical AND, tolerating {@code null} operands.
     *
     * @param result existing condition, or {@code null} when there is none yet
     * @param split  condition to append, or {@code null} when there is nothing to append
     * @return {@code result} when {@code split} is {@code null}, {@code split} when {@code result}
     * is {@code null}, otherwise both conditions joined by {@link Filters#and(Bson...)}
     */
    public static Object extendQueryAnd(Object result, Object split) {
        if (split == null) {
            return result;
        }
        if (result == null) {
            return split;
        }
        return Filters.and((Bson) result, (Bson) split);
    }

    /**
     * Splits a query by fields by traversing only the {@code $and} conditions.
     *
     * <p>The left part of the result contains the conditions that reference one of the given fields;
     * the right part contains the complement. Both parts may be {@code null}, and a query that is
     * neither a {@link Map} nor a {@link List} yields a pair of two {@code null}s.</p>
     *
     * @param query  query to split
     * @param fields fields to keep in the left part
     * @return pair of the left (matching) and right (complement) conditions
     */
    public static Pair splitQueryByFields(Object query, List<String> fields) {
        if (query instanceof Map) {
            return splitQueryMap((Map<?, ?>) query, fields);
        }
        if (query instanceof List) {
            return splitQueryList((List) query, fields);
        }
        return new Pair(null, null);
    }

    /**
     * Splits a query map by fields.
     *
     * <p>{@code $and} entries are split recursively and combined; any other entry classifies the
     * whole map as the left part when its key is one of the requested fields and as the right part
     * otherwise.</p>
     *
     * @param map    query map to split
     * @param fields fields to keep in the left part
     * @return pair of the left and right conditions
     */
    private static Pair splitQueryMap(Map<?, ?> map, List<String> fields) {
        Object left = null;
        Object right = null;

        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if ("$and".equals(entry.getKey())) {
                Pair split = splitQueryByFields(entry.getValue(), fields);
                left = extendQueryAnd(left, split.left());
                right = extendQueryAnd(right, split.right());
            } else if (fields.contains(entry.getKey())) {
                left = map; // single field query containing one of fields
            } else {
                right = map; // any other query
            }
        }

        return new Pair(left, right);
    }

    /**
     * Splits a list of query conditions by fields and combines the matching and complementing
     * conditions with a logical AND.
     *
     * @param list   query conditions to split
     * @param fields fields to keep in the left part
     * @return pair of the combined left and right conditions
     */
    private static Pair splitQueryList(List list, List<String> fields) {
        List leftAnd = new ArrayList();
        List rightAnd = new ArrayList();
        for (Object item : list) {
            Pair split = splitQueryByFields(item, fields);
            if (MapUtils.isTruthy(split.left())) {
                leftAnd.add(split.left());
            }
            if (MapUtils.isTruthy(split.right())) {
                rightAnd.add(split.right());
            }
        }

        return new Pair(combineAnd(leftAnd), combineAnd(rightAnd));
    }

    /**
     * Combines a list of conditions with a logical AND.
     *
     * @param andItems conditions to combine
     * @return the condition itself when the list has one item, an AND of all conditions when it has
     * several, or {@code null} when it is empty
     */
    private static Object combineAnd(List andItems) {
        if (andItems.size() == 1) {
            return andItems.getFirst();
        }
        if (andItems.size() > 1) {
            return Filters.and((Iterable<Bson>) andItems);
        }
        return null;
    }

    /**
     * Formats a query string for logging: in debug mode it is returned unchanged, otherwise it is
     * truncated to 5000 characters and newlines are replaced with spaces.
     *
     * @param queryStr query string to format
     * @return query string suitable for logging
     */
    public static String log(String queryStr) {
        if (ApplicationEnvironmentStatic.isModeDebug()) {
            return queryStr;
        }

        if (queryStr.length() > 5000) {
            queryStr = queryStr.substring(0, 5000) + " ... skipped content";
        }

        return queryStr.replace('\n', ' ');
    }

    /**
     * Converts a MongoDB BSON query object (Document or Map) into a human-readable RQL string.
     *
     * <p>A {@code null} query renders as an empty string, and a value that is not a map is rendered
     * with {@link #formatValue(Object)}. The individual conditions are joined with commas.</p>
     *
     * @param criteria BSON query or a plain value to render
     * @return RQL representation of the query
     */
    public static String toRql(Object criteria) {
        if (criteria == null) {
            return "";
        }

        Map<String, Object> map = asMap(criteria);
        if (map == null) {
            return formatValue(criteria);
        }

        List<String> parts = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            appendEntry(parts, entry.getKey(), entry.getValue());
        }

        return String.join(",", parts);
    }

    /**
     * Coerces a MongoDB {@link Document} or plain {@link Map} to a typed map; returns {@code null}
     * for any other value.
     *
     * @param criteria value to coerce
     * @return the value as a typed map, or {@code null} when it is not a map
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object criteria) {
        if (criteria instanceof Document) {
            return (Document) criteria;
        }
        if (criteria instanceof Map) {
            return (Map<String, Object>) criteria;
        }
        return null;
    }

    /**
     * Appends the RQL fragment of one query entry to the output.
     *
     * <p>Logical operators are handled first, then nested operator maps, then native {@link Pattern}
     * values (rendered as {@code like}), and finally any other value (rendered as {@code eq}).</p>
     *
     * @param parts output list of RQL fragments
     * @param key   field or operator name
     * @param value entry value
     */
    private static void appendEntry(List<String> parts, String key, Object value) {
        // 1. Logical operators (AND / OR)
        if (appendLogicalOperator(parts, key, value)) {
            return;
        }
        // 2. Handle nested Mongo operators (e.g., field: { $gt: 10 })
        if (value instanceof Map || value instanceof Document) {
            appendInnerOperators(parts, key, value);
        }
        // 3. Direct native Java/Groovy Pattern matching (e.g., [ name: ~/vlad/ ])
        else if (value instanceof Pattern) {
            Pattern pattern = (Pattern) value;
            parts.add("like(" + key + "," + formatRegexValue(pattern.pattern()) + ")");
        }
        // 4. Standard equality fallback (e.g., status: "active")
        else {
            parts.add("eq(" + key + "," + formatValue(value) + ")");
        }
    }

    /**
     * Appends the RQL representation of a top level logical operator ({@code $and}, {@code $or},
     * {@code $not}).
     *
     * @param parts output list of RQL fragments
     * @param key   entry key
     * @param value entry value
     * @return {@code true} when the entry was a logical operator and has been appended
     */
    private static boolean appendLogicalOperator(List<String> parts, String key, Object value) {
        if ("$and".equals(key) && value instanceof List) {
            parts.add("and(" + String.join(",", toRqlList((List<?>) value)) + ")");
            return true;
        }
        if ("$or".equals(key) && value instanceof List) {
            parts.add("or(" + String.join(",", toRqlList((List<?>) value)) + ")");
            return true;
        }
        if ("$not".equals(key) && (value instanceof Map || value instanceof Document)) {
            // Condition negation: !(condition)
            parts.add("not(" + toRql(value) + ")");
            return true;
        }
        return false;
    }

    /**
     * Converts a list of query items to RQL fragments, dropping items that render as empty strings.
     *
     * @param list query items
     * @return non-empty RQL fragments of the items
     */
    private static List<String> toRqlList(List<?> list) {
        return list.stream()
                .map(QueryUtils::toRql)
                .filter(not(String::isEmpty))
                .toList();
    }

    /**
     * Appends the RQL fragments of all operators nested under one field.
     *
     * @param parts output list of RQL fragments
     * @param key   field name
     * @param value map of MongoDB operators to their operands
     */
    private static void appendInnerOperators(List<String> parts, String key, Object value) {
        for (Map.Entry<String, Object> innerEntry : asMap(value).entrySet()) {
            appendInnerOperator(parts, key, innerEntry.getKey(), innerEntry.getValue());
        }
    }

    /**
     * Appends the RQL fragment of one MongoDB operator nested under a field.
     *
     * <p>Relational operators are rendered with their symbolic form, {@code $in}/{@code $nin} with
     * {@code in}/{@code out}, {@code $regex} as {@code like}, and {@code $exists} as
     * {@code exists}. Unknown operators are ignored.</p>
     *
     * @param parts output list of RQL fragments
     * @param key   field name
     * @param op    MongoDB operator
     * @param val   operator operand
     */
    private static void appendInnerOperator(List<String> parts, String key, String op, Object val) {
        if (REL_OPERATORS.containsKey(op)) {
            parts.add(key + REL_OPERATORS.get(op) + formatValue(val));
        } else if (LIST_OPERATORS.containsKey(op) && val instanceof List) {
            parts.add(key + LIST_OPERATORS.get(op) + formatList((List<?>) val));
        } else if ("$regex".equals(op)) {
            // Translates MongoDB regex queries into user-friendly LIKE operator
            parts.add("like(" + key + "," + formatRegexValue(val) + ")");
        } else if ("$exists".equals(op)) {
            // Translates to field=exists=true/false
            parts.add("exists(" + key + "," + String.valueOf(val) + ")");
        }
    }

    /**
     * Converts a value list to the RQL list format: (item1,item2,item3).
     *
     * @param valList values to format
     * @return RQL list literal
     */
    private static String formatList(List<?> valList) {
        List<String> formattedItems = valList.stream()
                .map(QueryUtils::formatValue)
                .toList();
        return "(" + String.join(",", formattedItems) + ")";
    }

    /**
     * Formats a value for RQL output.
     *
     * <p>{@code null} renders as {@code null}, numbers and booleans use their raw form, object ids
     * use their hex string, and any other value (including strings, which are not quoted) uses
     * {@link Object#toString()}.</p>
     *
     * @param value value to format
     * @return RQL representation of the value
     */
    private static String formatValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        if (value instanceof ObjectId) {
            return ((ObjectId) value).toHexString();
        }

        return value.toString();
    }

    /**
     * Cleans up regex tokens (^, $, .*) into readable wildcard * notation for fulltext/like search
     * and formats the result with {@link #formatValue(Object)}.
     *
     * @param regexValue regex pattern to clean
     * @return formatted wildcard value, or an empty string when the input is {@code null}
     */
    private static String formatRegexValue(Object regexValue) {
        if (regexValue == null) {
            return "";
        }

        String clean = regexValue.toString()
                .replaceAll("^\\^", "")   // Remove string start anchor ^
                .replaceAll("\\$$", "")   // Remove string end anchor $
                .replaceAll("\\\\\\.", ".") // Unescape literal dots
                .replaceAll("\\.\\*", "*"); // Convert wildcards .* into standard user wildcard *

        return formatValue(clean);
    }
}
