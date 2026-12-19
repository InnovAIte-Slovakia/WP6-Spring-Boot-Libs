// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.dsl.DslType;
import com.gratex.bl.sql.SpecificSqlQueryUtils;
import lombok.experimental.UtilityClass;
import org.bson.Document;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Database row/document helpers shared by the relational and document storage drivers.
 *
 * <p>{@link #mergeMap(Map, Map)} merges a source map into a target map recursively;
 * {@link #convertFlatToSubObjects(Document, DslObject)} turns flat relational columns into nested
 * documents (dotted and underscored paths, localized columns and the driver-specific JSON data
 * column); {@link #simpleIdConvert(DslType, Object)} coerces an id value to the property type.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@UtilityClass
public class DbUtils {

    /**
     * Merges the source map into the target map: nested maps are merged recursively, any other
     * value replaces the target value. When the target has no value for a nested source map the
     * source map is stored by reference (not copied).
     *
     * @param target target map, mutated in place
     * @param source source map, only read
     * @throws ClassCastException when a nested source map meets a non-map target value
     */
    public static void mergeMap(Map target, Map source) {
        for (Object item : source.entrySet()) {
            Map.Entry entry = (Map.Entry) item;
            Object from = entry.getValue();
            String key = (String) entry.getKey();
            Object to = target.get(entry.getKey());

            if (from instanceof Map) {
                if (to == null) {
                    target.put(key, from);
                } else {
                    mergeMap((Map) to, (Map) from);
                }
            } else { // case list or simple prop
                target.put(key, from);
            }
        }
    }

    /**
     * Converts flat relational columns into nested sub-documents driven by the model.
     *
     * <p>The model's column map renames columns to property paths (including localized columns
     * stored as {@code name_lang}), remaining columns with an underscore or a dot are split into a
     * path, and the driver-specific JSON data column is parsed and merged into the document. JSON
     * models are returned untouched.</p>
     *
     * @param map  row document, converted in place
     * @param meta entity model driving the conversion
     * @throws RuntimeException when a path segment hits a non-map value, or when the JSON data
     *                          column cannot be parsed
     */
    public static void convertFlatToSubObjects(Document map, DslObject meta) {
        if (meta.getJson()) {
            return;
        }
        applyColumnMap(map, meta);
        splitFlatColumns(map, meta);
        mergeJsonDataColumn(map);
    }

    /**
     * Applies the model's column-name to property-path mappings, renaming exact matches and moving
     * localized {@code name_lang} columns into their nested representation.
     *
     * @param map  row document, mutated in place
     * @param meta entity model
     */
    private static void applyColumnMap(Document map, DslObject meta) {
        if (meta.getColumnMap() == null) {
            return;
        }
        for (Map.Entry<String, String> entry : meta.getColumnMap().entrySet()) {
            applyColumnMapping(map, meta, entry.getKey(), entry.getValue());
        }
    }

    /**
     * Applies one column mapping: renames an exact column match, or moves localized language
     * columns when the target property is localized.
     *
     * @param map    row document, mutated in place
     * @param meta   entity model
     * @param name   source column name
     * @param target target property path
     */
    private static void applyColumnMapping(Document map, DslObject meta, String name, String target) {
        if (map.containsKey(name)) {
            Object val = map.remove(name);
            map.put(target, val);
            return;
        }

        DslModelItem p = meta.pathItems(target);
        if (p instanceof DslProperty && ((DslProperty) p).isLocalized()) {
            moveLocalizedColumns(map, name, target);
        }
    }

    /**
     * Moves every two-letter {@code name_ll} column of a localized property to {@code target.ll},
     * keeping the columns in the map's key order.
     *
     * @param map    row document, mutated in place
     * @param name   source column base name
     * @param target target property path
     */
    private static void moveLocalizedColumns(Document map, String name, String target) {
        Set<String> loc = map.keySet().stream()
                .filter(column -> column.startsWith(name + "_") && column.length() == name.length() + 3)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        loc.forEach(l -> {
            Object val = map.remove(l);
            map.put(target + '.' + l.substring(l.lastIndexOf('_') + 1).toLowerCase(), val);
        });
    }

    /**
     * Splits the remaining flat columns into nested documents.
     *
     * @param map  row document, mutated in place
     * @param meta entity model
     */
    private static void splitFlatColumns(Document map, DslObject meta) {
        Map<String, DslModelItem> props = meta.getObjectProperties();
        for (String name : collectFlatColumns(map, props)) {
            moveFlatColumn(map, name);
        }
    }

    /**
     * Collects the columns that are not model properties and contain an underscore after the first
     * character or a dot.
     *
     * @param map   row document
     * @param props model object properties, may be {@code null}
     * @return column names to move, in map key order
     */
    private static List<String> collectFlatColumns(Document map, Map<String, DslModelItem> props) {
        List<String> toConvert = new ArrayList<>();
        for (String name : map.keySet()) {
            if (props != null && !props.containsKey(name) &&
                    (name.indexOf('_', 1) != -1 || name.indexOf('.') != -1)) {
                toConvert.add(name);
            }
        }
        return toConvert;
    }

    /**
     * Moves one flat column into its nested document path, handling the leading-underscore special
     * case.
     *
     * @param map  row document, mutated in place
     * @param name column name to move
     */
    private static void moveFlatColumn(Document map, String name) {
        boolean dots = name.indexOf('.') != -1;
        List<String> path = StringUtils.split(name, dots ? "." : "_");
        if (!dots && name.startsWith("_")) {
            // special case leading _
            path.remove(0);
            path.set(0, "_" + path.get(0));
        }

        Document current = ensurePath(map, path, name);
        String last = path.getLast();
        current.put(last, map.get(name));
        map.remove(name);
    }

    /**
     * Ensures and returns the nested document addressed by all but the last path segment, creating
     * documents as needed and copying existing map values into {@link Document} instances.
     *
     * @param map  row document
     * @param path full column path
     * @param name original column name used in the error message
     * @return document that receives the last path segment
     * @throws RuntimeException when a path segment holds a non-map value
     */
    private static Document ensurePath(Document map, List<String> path, String name) {
        Document current = map;
        for (int i = 0; i < path.size() - 1; i++) {
            String snm = path.get(i);

            Object val = current.get(snm);
            if (val == null) {
                val = new Document();
                current.put(snm, val);
            }
            if (val instanceof Map) {
                val = new Document((Map) val);
                current.put(snm, val);
            }
            if (val instanceof Document) {
                current = (Document) val;
            } else {
                throw new RuntimeException("Error while converting flat columns to objects on path:" + name + '/' + val.getClass() + " . Ensure camel case naming convention is applied.");
            }
        }
        return current;
    }

    /**
     * Merges the driver-specific JSON data column into the document. When the column is present it
     * is always removed; its JSON is parsed and merged only when it is non-blank and an
     * {@link ObjectMapper} is configured.
     *
     * @param map row document, mutated in place
     * @throws RuntimeException when the JSON data cannot be parsed
     */
    private static void mergeJsonDataColumn(Document map) {
        // get DB specific json data column and merge with target doc
        String jsonDataCol = SpecificSqlQueryUtils.getJsonDataColumn();
        String jsonData = (String) map.get(jsonDataCol);

        if (jsonData == null) {
            return;
        }
        map.remove(jsonDataCol);

        ObjectMapper jackson = ApplicationEnvironment.getObjectMapper();
        if (jackson == null || jsonData.trim().isEmpty()) {
            return;
        }
        try {
            Map jsonMap = jackson.readValue(jsonData, Map.class);
            mergeMap(map, jsonMap);
        } catch (Exception exc) {
            throw new RuntimeException(exc.getMessage() + " : " + jsonDataCol + " [" + jsonData + "]", exc);
        }
    }

    /**
     * Coerces an id value to the declared property type; other types are returned unchanged.
     *
     * <p>Numeric values are converted through {@link Number#intValue()} /
     * {@link Number#longValue()}, matching the original Groovy coercion (a {@code Long} is narrowed
     * to an {@code Integer} and an {@code Integer} widened to a {@code Long}).</p>
     *
     * @param type  declared property type
     * @param value raw value, may be {@code null}
     * @return converted value
     */
    public static Object simpleIdConvert(DslType type, Object value) {
        if (value == null) {
            return null;
        }

        return switch (type) {
            case String -> value.toString();
            case Int -> {
                if (value instanceof Number) {
                    yield ((Number) value).intValue();
                }
                yield Integer.parseInt(value.toString());
            }
            case Long -> {
                if (value instanceof Number) {
                    yield ((Number) value).longValue();
                }
                yield Long.parseLong(value.toString());
            }
            default -> value;
        };
    }
}
