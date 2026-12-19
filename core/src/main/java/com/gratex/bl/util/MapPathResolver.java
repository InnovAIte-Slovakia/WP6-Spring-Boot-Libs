package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.object.ListExt;
import groovy.json.JsonSlurper;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

/**
 * Resolves dotted property paths (optionally with bracket item-id selectors, e.g.
 * {@code "teams[7].label"}) over nested entity trees of maps and lists
 * ({@code MapExt} / {@code ListExt}).
 *
 * <p>Missing path parts resolve to {@code null}; scalars encountered mid-path and invalid
 * selectors throw {@link IllegalArgumentException}.
 */
@UtilityClass
public class MapPathResolver {

    /**
     * Resolves a dot-separated property path starting at {@code source}.
     *
     * <p>Navigation rules: a one-element list met on the way is UNwrapped to its item (an empty
     * list resolves to {@code null}); a multi-element list cannot be crossed with plain segments
     * (use the {@code prop[selector]} item-id lookup instead). The final value is returned as is -
     * a final one-element list property is returned as the whole list. Consecutive/trailing dots
     * create empty {@code ""} segments that resolve like any other missing property to
     * {@code null}.
     *
     * @param source  starting object, may be {@code null}
     * @param dotPath dot-separated property path
     * @param <T>     expected result type (unchecked cast)
     * @return the value at the path, or {@code null} when an intermediate or the leaf is missing
     * @throws IllegalArgumentException when navigation hits a scalar mid-path or an invalid item
     *                                  id selector is used
     */
    public static <T> T path(Object source, String dotPath) {
        List<String> props = StringUtils.split(dotPath, ".");
        for (String propItem : props) {
            source = pathStep(source, propItem, dotPath);
        }
        return (T) source;
    }

    /**
     * Resolves one segment of the path: a list standing before the hop is unwrapped when it has
     * at most one element ({@code null} when empty), then the entry is read from a map - either
     * plainly ({@code map.get(propItem)}) or via the {@code prop[selector]} item-id lookup
     * ({@code resolveSelector}).
     *
     * @param source   the value at the previous path position
     * @param propItem the segment to resolve, may carry a {@code prop[selector]} bracket part
     * @param dotPath  the full path, used in error messages only
     * @return the value at the segment, or {@code null} when missing
     * @throws IllegalArgumentException when the source is neither a map nor a list with at most
     *                                  one item
     */
    private static Object pathStep(Object source, String propItem, String dotPath) {
        if (source instanceof List<?> list && list.size() <= 1) {
            source = list.isEmpty() ? null : list.getFirst();
        }

        if (source == null) {
            return null;
        }

        if (source instanceof Map<?, ?> map) {
            int idxOpenBracket = propItem.indexOf('[');
            return idxOpenBracket == -1 ? map.get(propItem) : resolveSelector(map, propItem, dotPath);
        }

        throw new IllegalArgumentException(
                "Path: %s is not a Map or List with 1 item on property %s".formatted(dotPath, propItem)
        );
    }

    /**
     * Resolves the {@code prop[selector]} segment against the list stored under {@code prop} in
     * {@code holder} - the specific handling of array properties identified by item id. A missing
     * list property resolves to {@code null}; the property value must be a {@link ListExt}
     * (anything else throws). The bracket content is passed to {@code lookupById} for the actual
     * item id lookup.
     */
    private static Object resolveSelector(Map<?, ?> holder, String propItem, String dotPath) {
        // specific handling of array prop with itemId selector
        String prop = propItem.substring(0, propItem.indexOf('['));
        Object source = holder.get(prop);

        if (source == null) {
            return null;
        }

        if (!(source instanceof ListExt src)) {
            throw new IllegalArgumentException(
                    "Path: %s is not a ListExt on property %s".formatted(dotPath, prop)
            );
        }

        String selectorContent = propItem.substring(propItem.indexOf('[') + 1, propItem.length() - 1);
        return lookupById(src, selectorContent, dotPath);
    }

    /**
     * Looks up a list item by the selector's item id. A single-id model converts the selector
     * text to the id property's type ({@code ModelUtils.convertByProperty}) and matches it
     * against the items; a composite id model parses the selector as a JSON object of id values
     * ({@code lookupByCompositeId}). Any lookup failure is re-thrown as
     * {@code IllegalArgumentException} describing the invalid selector.
     */
    private static Object lookupById(ListExt<?> src, String selectorContent, String dotPath) {
        try {
            DslObject model = itemModelOf(src);
            if (model.getItemIdProperties().size() == 1) {
                return src.lookupId(ModelUtils.convertByProperty(
                        model.getItemIdProperties().getFirst(), selectorContent, null
                ));
            }
            return lookupByCompositeId(src, model, selectorContent, dotPath);
        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Path: %s contains invalid item id selector: %s".formatted(dotPath, selectorContent),
                    ex
            );
        }
    }

    /**
     * @return the model of the list's items - {@code src} must carry an array model; for a
     * {@link DslOneOf} the first type arm is used, otherwise the object model of the items
     */
    private static DslObject itemModelOf(ListExt<?> src) {
        DslModelItem items = src.getModel().asArray().getItems();
        return items instanceof DslOneOf ? ((DslOneOf) items).getTypes().getFirst() : items.asObject();
    }

    /**
     * Matches a composite item id: the selector content is parsed as a JSON map
     * {@code {"propId": value, ...}}, its key count must equal the count of item id properties,
     * every value is converted to the id property's type (currently the conversions all use the
     * FIRST id property's converter) and the resulting id map is looked up in {@code src}.
     */
    private static Object lookupByCompositeId(ListExt<?> src, DslObject model, String selectorContent, String dotPath) {
        // deserialize code
        Map map = (Map) new JsonSlurper().parseText(selectorContent);
        if (map.size() != model.getItemIdProperties().size()) {
            throw new IllegalArgumentException(
                    "Path: %s contains invalid item id in json selector: %s".formatted(dotPath, map)
            );
        }

        for (DslProperty idProp : model.getItemIdProperties()) {
            Object selectorItem = map.get(idProp.getPropertyId());
            if (selectorItem == null) {
                throw new IllegalArgumentException(
                        "Path: %s contains empty item id property %s in json selector: %s".formatted(dotPath, idProp.getPropertyId(), map)
                );
            }
            map.put(idProp.getPropertyId(), ModelUtils.convertByProperty(model.getItemIdProperties().getFirst(), selectorItem, null));
        }

        return src.lookupId(map);
    }
}
