package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.persistence.PersistenceContext;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import lombok.Builder;
import lombok.experimental.UtilityClass;

import java.util.*;

/**
 * Computes structural diffs between two entity trees ({@code MapExt} / {@code ListExt}) and
 * returns the result as a sparse tree containing only the changed parts.
 *
 * <p>The four {@link DiffMode} variants group into two families: <em>reverse</em> modes
 * ({@link DiffMode#PATCH PATCH}, {@link DiffMode#HISTORY HISTORY}) record the OLD value of every
 * changed property, while <em>forward</em> modes ({@link DiffMode#PERMISSION PERMISSION},
 * {@link DiffMode#DATABASE DATABASE}) record the NEW value. Lists of objects are matched by item
 * id rather than by position; removed items collapse into marker records carrying {@code _delete}
 * and {@code _keys} (reverse modes) or an {@code _action} marker (forward modes). Diff results
 * intentionally alias unchanged subtrees of the input trees instead of copying them.
 */
@UtilityClass
public class MapDiffUtils {

    /**
     * Computes the diff of two entity trees in the default {@link DiffMode#PATCH PATCH} mode.
     *
     * @param value    the new state
     * @param original the old state
     * @return sparse diff holding only the changed parts, or {@code null} when the trees are equal
     */
    public static MapExt diff(MapExt value, MapExt original) {
        return diff(value, original, DiffMode.PATCH);
    }

    /**
     * Computes the diff of two entity trees in the given mode, without collecting persistence
     * contexts (see {@link #diff(MapExt, MapExt, List, DiffMode)}).
     *
     * @param value    the new state
     * @param original the old state
     * @param mode     variant controlling the direction (old vs. new values) and markers of the result
     * @return sparse diff holding only the changed parts, or {@code null} when nothing changed
     */
    public static MapExt diff(MapExt value, MapExt original, DiffMode mode) {
        return diff(value, original, null, mode);
    }

    /**
     * Computes the diff of two entity trees. In {@link DiffMode#DATABASE DATABASE} mode,
     * sub-collection insert/delete operations are not itemized into the diff result; instead they
     * are registered as {@link PersistenceContext} entries in the given list.
     *
     * @param value    the new state
     * @param original the old state
     * @param sub      collector of persistence contexts (used by DATABASE mode);
     *                 may be {@code null} in all other modes
     * @param mode     variant controlling the direction (old vs. new values) and markers of the result
     * @return sparse diff holding only the changed parts, or {@code null} when nothing changed;
     * also {@code null} in DATABASE mode when all changes were extracted into {@code sub}
     */
    public static MapExt diff(MapExt value, MapExt original, List<PersistenceContext> sub, DiffMode mode) {
        return (MapExt) diff(DiffContext.builder()
                .value(value)
                .original(original)
                .entity(value)
                .sub(sub)
                .mode(mode)
                .build());
    }

    /**
     * Core recursive diff entry point over a prepared {@link DiffContext}. The context's new
     * value is normalized first (an empty {@link ListExt} counts as a removed property) and
     * dispatched to the object ({@code diffMap}), list ({@code diffList}) or scalar
     * ({@code diffScalar}) branch. The context fields {@code value}, {@code original},
     * {@code parent} and {@code path} are mutated while descending and restored on the way back up.
     *
     * @param ctx diff context carrying the current value/original pair, mode and configuration
     * @return the diff of the subtree: {@code null} when unchanged or skipped, a {@code MapExt}
     * for objects, a {@code ListExt} for lists, or a scalar value (with the
     * {@link ObjectTraverse.ReturnValue#REMOVE} marker standing in for removals) for simple values
     */
    public static Object diff(DiffContext ctx) {
        Object ctxVal = normalize(ctx.value);
        if (ctxVal instanceof MapExt map) {
            return diffMap(ctx, map);
        } else if (ctxVal instanceof ListExt) {
            return diffList(ctx, (ListExt<MapExt>) ctxVal);
        } else {
            return diffScalar(ctx, ctxVal);
        }
    }

    /**
     * State shared by one recursive {@link #diff(DiffContext)} walk: the compared value/original
     * pair, the diff mode and the walk bookkeeping. The fields are package-private and are
     * updated while descending the tree and restored on the way back up.
     */
    @Builder
    public static class DiffContext {
        /**
         * The new state subtree at the current step.
         */
        Object value;
        /**
         * The old state subtree at the current step ({@code null} when the property is newly added).
         */
        Object original;
        /**
         * Nearest enclosing sub-collection entity walked through, used to resolve parent foreign
         * keys when inserting nested entities in {@link DiffMode#DATABASE DATABASE} mode.
         */
        MapExt parent;
        /**
         * Reserved field.
         */
        MapExt entity;
        /**
         * The diff variant.
         */
        DiffMode mode;
        /**
         * Collector of registered persistence contexts (DATABASE mode), may be {@code null}.
         */
        List<PersistenceContext> sub;
        /**
         * Property path walked from the root: starts with the root marker {@code "$"}, then
         * property names and item key maps interleaved as the walk descends. Currently only
         * maintained, never read.
         */
        @Builder.Default
        List<Object> path = new ArrayList<>(List.of("$"));
    }

    /**
     * Diff variants. {@link #PATCH} and {@link #HISTORY} are <em>reverse</em> modes recording the
     * old value of every changed property; {@link #PERMISSION} and {@link #DATABASE} are
     * <em>forward</em> modes recording the new value.
     */
    public enum DiffMode {
        /**
         * Default reverse patch: changed properties carry the value that restores the old state.
         */
        PATCH,
        /**
         * Audit variant with the same reverse direction as PATCH; additionally honors the
         * {@code skipHistory} flags, marks deleted nested objects with {@code "_delete": true},
         * records added array items as null entries and silently drops newly added list items.
         */
        HISTORY,
        /**
         * Forward mode: changed properties carry the new value (used for permission evaluation).
         */
        PERMISSION,
        /**
         * Forward mode for the database layer: sub-collection entities are registered as
         * {@link PersistenceContext} inserts/deletes and lists carrying mixed create/update/delete
         * actions are replaced by the whole new list instead of being itemized.
         */
        DATABASE
    }

    /**
     * @param mode the diff variant to test
     * @return {@code true} for the reverse modes ({@code PATCH} and {@code HISTORY})
     */
    public static boolean isPatch(DiffMode mode) {
        return mode == DiffMode.PATCH || mode == DiffMode.HISTORY;
    }

    /**
     * Treats an empty {@code ListExt} as {@code null}, so a property whose array was emptied is
     * processed by {@code diffScalar} as a removal: reverse modes then hand back the whole old
     * list, forward modes the REMOVE marker.
     */
    private static Object normalize(Object ctxValue) {
        return (ctxValue instanceof ListExt && ((ListExt<?>) ctxValue).isEmpty()) ? null : ctxValue;
    }

    /**
     * Diffs one object. In HISTORY mode returns {@code null} immediately when the model is
     * flagged {@code skipHistory}. Fills a fresh result map from the forward pass (entries of the
     * new state) and the backward pass (entries of the old state missing in the new one),
     * re-attaches the oneOf discriminator when the model defines one, and returns {@code null}
     * when the result stays empty. In DATABASE mode over a sub-collection entity with a context
     * collector, the diff is registered as a persistence context and {@code null} is returned.
     *
     * @param ctx the walk context, positioned on the diffed object ({@code ctx.value})
     * @param map the new state object
     * @return sparse diff map, or {@code null} when nothing changed within this object
     * @throws ClassCastException when the old state holds a list where the new state holds the
     *                            object (type-replaced property)
     */
    private static MapExt diffMap(DiffContext ctx, MapExt map) {
        DslObject meta = map.getModel();
        if (ctx.mode == DiffMode.HISTORY && meta.isSkipHistory()) {
            return null;
        }

        MapExt originalMap = (MapExt) ctx.original;
        // explicit creation of dynamic MapExt for diff
        MapExt result = new MapExt(meta);

        diffMapEntries(ctx, map, originalMap, result);
        if (originalMap != null) {
            diffMapDeletes(ctx, map, originalMap, result);
        }

        if (!result.isEmpty()) {
            putOneOfId(meta.getOneOfIdProperty(), map, result);
        }

        if (result.isEmpty()) {
            return null;
        }

        if (isDbSubCollectionDiff(ctx, meta, originalMap)) {
            registerDbDiff(ctx, map, result);
            return null;
        }
        return result;
    }

    /**
     * Forward pass over the entries of the new state: keys present in the old state are diffed
     * recursively ({@code diffExistingProperty}), keys missing there are treated as additions
     * ({@code diffAddedProperty}) and HISTORY-skipped properties are ignored. For sub-collection
     * objects the walk context's parent is switched to the object so that nested additions can
     * resolve their parent foreign keys in DATABASE mode.
     */
    private static void diffMapEntries(DiffContext ctx, MapExt map, MapExt originalMap, MapExt result) {
        for (Map.Entry<String, Object> e : map.entrySet()) {
            DslObject meta = map.getModel();
            String key = e.getKey();

            if (skippedByHistory(ctx.mode, meta, key)) {
                continue;
            }

            Object val = e.getValue();
            Object orig = originalMap == null ? null : originalMap.get(key);
            MapExt parent = ctx.parent;

            if (meta.getSubCollection() != null) {
                ctx.parent = map;
            }

            Object diffVal = orig != null
                    ? diffExistingProperty(ctx, e, orig, parent)
                    : diffAddedProperty(ctx, val, parent, map);

            putDiff(result, key, diffVal, isPatch(ctx.mode));
        }
    }

    /**
     * HISTORY-only check of the {@code skipHistory} flag on the property's model; other modes
     * never skip, and no model lookup is made for them.
     */
    private static boolean skippedByHistory(DiffMode mode, DslObject meta, String key) {
        if (mode != DiffMode.HISTORY) {
            return false;                       // no selectOne lookup in other modes
        }
        DslModelItem metaProp = meta.selectOne(key);
        return metaProp != null && metaProp.isSkipHistory();
    }

    /**
     * Diffs a property that exists on both sides by temporarily pointing the walk context to the
     * property's value/original pair and recursing; the walk context's parent and path are
     * restored afterwards.
     */
    private static Object diffExistingProperty(DiffContext ctx, Map.Entry<String, Object> entry, Object orig, MapExt parent) {
        ctx.path.add(entry.getKey());
        ctx.value = entry.getValue();
        ctx.original = orig;

        Object diffVal = diff(ctx);
        ctx.parent = parent;
        ctx.path.removeLast();

        return diffVal;
    }

    /**
     * Resolves the diff of a property that is present in the new state but missing in the old
     * one. HISTORY records the REMOVE marker ({@code putDiff} then stores it as a null entry);
     * in DATABASE mode with a context collector, object/list values are recursively inserted
     * (registering their sub-collections) instead of being carried into the result; all other
     * modes record the new value as is.
     */
    private static Object diffAddedProperty(DiffContext ctx, Object val, MapExt parent, MapExt map) {
        Object diffVal = ctx.mode == DiffMode.HISTORY ? ObjectTraverse.ReturnValue.REMOVE : val;

        if (ctx.mode == DiffMode.DATABASE && ctx.sub != null) {
            if (val instanceof MapExt) {
                diffVal = MapUtils.recursiveInsertMap((MapExt) val, parent, map, ctx.sub);
            } else if (val instanceof ListExt) {
                diffVal = MapUtils.recursiveInsertList((ListExt<?>) val, parent, map, ctx.sub);
            }
        }

        return diffVal;
    }

    /**
     * Stores a property diff into the result map unless it is null/empty; in the reverse (patch)
     * modes a REMOVE marker is stored as a null value so that the key itself remains visible
     * in the diff.
     */
    private static void putDiff(MapExt result, String key, Object diffVal, boolean isPatch) {
        if (MapUtils.isNullOrEmpty(diffVal)) {
            return;
        }

        result.put(key, isPatch && diffVal == ObjectTraverse.ReturnValue.REMOVE ? null : diffVal);
    }

    /**
     * Backward pass over the entries of the old state: for every key that is null/empty in the
     * new state (and not HISTORY-skipped) the removal handling in {@code handleRemovedProperty}
     * is invoked, keeping unchanged entries out of the diff.
     */
    private static void diffMapDeletes(DiffContext ctx, MapExt map, MapExt originalMap, MapExt result) {
        DslObject meta = map.getModel();
        for (Map.Entry<String, Object> e : originalMap.entrySet()) {
            if (MapUtils.isNullOrEmpty(map.get(e.getKey())) && !skippedByHistory(ctx.mode, meta, e.getKey())) {
                handleRemovedProperty(ctx, e, result);
            }
        }
    }

    /**
     * Handles a property whose value is missing/empty in the new state. HISTORY mode builds a
     * {@code "_delete": true} marker record for removed objects ({@code putHistoryDelete});
     * DATABASE mode with context collector registers the delete recursively and finally marks the
     * property with a flat REMOVE marker; all other modes store the removal itself - the old value
     * in the reverse modes, {@link ObjectTraverse.ReturnValue#REMOVE} in the forward modes.
     */
    private static void handleRemovedProperty(DiffContext ctx, Map.Entry<String, Object> entry, MapExt result) {
        if (ctx.mode == DiffMode.HISTORY && entry.getValue() instanceof MapExt) {
            putHistoryDelete(ctx, entry, result);
            return;
        }

        if (ctx.mode == DiffMode.DATABASE && ctx.sub != null) {
            dbDeleteValue(entry, ctx.sub, result);
            return;
        }
        result.put(entry.getKey(), isPatch(ctx.mode) ? entry.getValue() : ObjectTraverse.ReturnValue.REMOVE);
    }

    /**
     * Builds the HISTORY record of a removed nested object: the object is diffed against a
     * {@code null} original, so every property lands in the record as a null entry, then
     * {@code "_delete": true} is added before the record is stored under the property key.
     * Records that stay empty are dropped.
     */
    private static void putHistoryDelete(DiffContext ctx, Map.Entry<String, Object> entry, MapExt result) {
        ctx.value = entry.getValue();
        ctx.original = null;
        MapExt toAdd = (MapExt) diff(ctx);
        if (toAdd == null) {
            return;
        }
        toAdd.put("_delete", true);
        result.put(entry.getKey(), toAdd);
    }

    /**
     * Registers delete persistence contexts for a removed property value in DATABASE mode:
     * objects are registered recursively ({@code MapUtils.recursiveDeleteMap}) and lists item by
     * item ({@code MapUtils.recursiveDeleteList}). Regardless of the recursion, the property
     * entry in the diff result is finally the flat REMOVE marker - the removal template computed
     * for objects is put first but immediately overwritten.
     */
    private static void dbDeleteValue(Map.Entry<String, Object> entry, List<PersistenceContext> sub, MapExt result) {
        Object val = entry.getValue();
        if (val instanceof MapExt mapVal) {
            MapUtils.recursiveDeleteMap(mapVal, sub);
            result.put(entry.getKey(), MapUtils.recursiveRemoveValue(mapVal));
        } else if (val instanceof ListExt listVal) {
            MapUtils.recursiveDeleteList(listVal, sub);
        }
        result.put(entry.getKey(), ObjectTraverse.ReturnValue.REMOVE);
    }

    /**
     * Copies the item's oneOf discriminator (when defined) from source into the diff output, so
     * a non-empty diff record of a polymorphic item stays identifiable by its {@code kind}
     * property even when the diff carries only changed properties.
     */
    private static void putOneOfId(DslModelItem oneOf, MapExt source, MapExt target) {
        if (oneOf != null) {
            target.put(oneOf.getPropertyId(), source.get(oneOf.getPropertyId()));
        }
    }

    /**
     * @return {@code true} when the current object is a sub-collection entity whose diff must be
     * extracted into the persistence contexts instead of the result - DATABASE mode with a
     * non-empty context collector, a sub-collection model and an old state present
     */
    private static boolean isDbSubCollectionDiff(DiffContext ctx, DslObject meta, MapExt originalMap) {
        return ctx.mode == DiffMode.DATABASE && ctx.sub != null && meta.getSubCollection() != null && originalMap != null;
    }

    /**
     * Registers a {@link PersistenceContext} referencing the changed sub-collection entity and
     * its sparse {@code dbDiff} in the walk context's collector.
     */
    private static void registerDbDiff(DiffContext ctx, MapExt map, MapExt result) {
        PersistenceContext pc = new PersistenceContext();
        pc.setEntity(map);
        pc.setDbDiff(result);
        ctx.sub.add(pc);
    }

    /**
     * Diffs an array of object items. In HISTORY mode returns {@code null} when the list model is
     * flagged {@code skipHistory}; when the old state is missing or not a list, the whole new list
     * is returned unchanged. Otherwise items are matched by item id (not by position) and the
     * result holds update records and full copies of new items plus delete records. In DATABASE
     * mode a list with mixed {@code _action} markers ({@code hasMixedActions}) cannot be itemized,
     * so the whole new list/array is returned instead; an unchanged list yields {@code null}.
     */
    private static ListExt<MapExt> diffList(DiffContext ctx, ListExt<MapExt> listVal) {
        DslModelItem meta = listVal.getModel();

        if (ctx.mode == DiffMode.HISTORY && meta.isSkipHistory()) {
            return null;
        }

        if (!(ctx.original instanceof ListExt)) {
            return listVal;
        }

        ListExt<MapExt> listOrig = (ListExt<MapExt>) ctx.original;
        ListExt<MapExt> result = (ListExt<MapExt>) listVal.createEmpty();

        diffListUpdates(ctx, listVal, listOrig, result);
        diffListDeletes(ctx, listVal, listOrig, result);

        if (ctx.mode == DiffMode.DATABASE && hasMixedActions(result)) {
            // databases cannot handle a combined create/update/delete list,
            // so the whole array value is returned and updated as a simple type value
            return listVal;
        }

        return result.isEmpty() ? null : result;
    }

    /**
     * Forward list pass: every item of the new list is matched by item id against the old list -
     * matched items are diffed ({@code diffExistingListItem}), unmatched ones are added
     * ({@code diffNewListItem}).
     */
    private static void diffListUpdates(DiffContext ctx, ListExt<MapExt> listVal, ListExt<MapExt> listOrig, ListExt<MapExt> result) {
        for (MapExt item : listVal) {
            MapExt orig = listOrig.lookupId(item.getItemId());
            if (orig != null) {
                diffExistingListItem(ctx, item, orig, result);
            } else {
                diffNewListItem(ctx, item, result);
            }
        }
    }

    /**
     * Diffs one existing list item: non-empty item diffs get their oneOf discriminator
     * re-attached plus the {@code "_keys"} locator, and the forward modes additionally mark them
     * with {@code "_action": "update"}. Empty diffs are skipped.
     */
    private static void diffExistingListItem(DiffContext ctx, MapExt item, MapExt orig, ListExt<MapExt> result) {
        ctx.path.add(item.getItemKeys());
        ctx.value = item;
        ctx.original = orig;
        MapExt listDiff = (MapExt) diff(ctx);
        ctx.path.removeLast();

        if (MapUtils.isNullOrEmpty(listDiff)) {
            return;
        }

        putOneOfId(item.getModel().getOneOfIdProperty(), item, listDiff);
        listDiff.put("_keys", item.getItemKeys());

        if (!isPatch(ctx.mode)) {
            listDiff.put("_action", "update");
        }

        result.add(listDiff);
    }

    /**
     * Handles a list item that is missing in the old list. In DATABASE mode with a context
     * collector, a nested sub-collection item goes straight to
     * {@code MapUtils.recursiveInsertMap} (no record in the result). HISTORY builds a
     * {@code "_delete"} / {@code "_keys"} marker record but deliberately never adds it to the
     * result ("nothing existed before - nothing recorded"). All other modes add a full copy of
     * the new item, marked with {@code "_action": "create"} in the forward modes.
     */
    private static void diffNewListItem(DiffContext ctx, MapExt item, ListExt<MapExt> result) {
        DslObject itemMeta = item.getModel();
        if (ctx.mode == DiffMode.DATABASE && ctx.sub != null && itemMeta.getSubCollection() != null) {
            MapUtils.recursiveInsertMap(item, ctx.parent, ctx.parent, ctx.sub);
            return;
        }

        MapExt listDiff = MapExt.create(itemMeta);
        if (ctx.mode == DiffMode.HISTORY) {
            listDiff.put("_delete", true);
            listDiff.put("_keys", item.getItemKeys());
            putOneOfId(itemMeta.getOneOfIdProperty(), item, listDiff);
            return;                                       // ⚠️ HISTORY items are markers only — never added to result
        }

        listDiff.putAll(item);
        if (!isPatch(ctx.mode)) {
            listDiff.put("_action", "create");
        }
        result.add(listDiff);
    }

    /**
     * Backward list pass: every item of the old list whose item id is missing in the new list was
     * deleted. In DATABASE mode with a context collector, sub-collection entities are registered
     * for deletion ({@code MapUtils.recursiveDeleteMap}) instead of being itemized; all other
     * items go to {@code registerListDelete}.
     */
    private static void diffListDeletes(DiffContext ctx, ListExt<MapExt> listVal, ListExt<MapExt> listOrig, ListExt<MapExt> result) {
        for (MapExt orig : listOrig) {
            if (listVal.lookupId(orig.getItemId()) != null) {
                continue;
            }

            DslObject itemMeta = orig.getModel();
            if (ctx.mode == DiffMode.DATABASE && ctx.sub != null && itemMeta.getSubCollection() != null) {
                MapUtils.recursiveDeleteMap(orig, ctx.sub);
                continue;
            }

            registerListDelete(ctx.mode, orig, result);
        }
    }

    /**
     * Adds the delete record of one removed list item to the result: HISTORY stores the full old
     * content (no markers, identifiable by the item id property itself), PATCH stores
     * {@code "_delete": true} plus the {@code "_keys"} locator, the forward modes store
     * {@code "_action": "delete"} plus the {@code "_keys"} locator. The oneOf discriminator is
     * re-attached when the model defines one.
     */
    private static void registerListDelete(DiffMode mode, MapExt orig, ListExt<MapExt> result) {
        MapExt listDiff = MapExt.create(orig.getModel());
        if (mode == DiffMode.HISTORY) {
            listDiff.putAll(orig);
        } else if (isPatch(mode)) {
            listDiff.put("_delete", true);
            listDiff.put("_keys", orig.getItemKeys());
        } else {
            listDiff.put("_action", "delete");
            listDiff.put("_keys", orig.getItemKeys());
        }
        putOneOfId(orig.getModel().getOneOfIdProperty(), orig, listDiff);
        result.add(listDiff);
    }

    /**
     * True when the diffed list entries carry diverging _action markers
     * (e.g. one item updated, another deleted). Databases cannot apply
     * mixed create/update/delete on one array, so the caller falls back
     * to returning the whole array as a simple value.
     */
    private static boolean hasMixedActions(ListExt<MapExt> result) {
        Set<String> actions = new HashSet<>();
        for (MapExt map : result) {
            actions.add((String) map.get("_action"));
            if (actions.size() > 1) {
                return true;
            }
        }
        return false;
    }

    /**
     * Diffs a simple (non object/list) value; also serves as the fallback branch for emptied
     * lists via {@code normalize}. Values are compared with {@code FastUtils.equal} (BigDecimal
     * by {@code compareTo}, so scale-only differences are no change). Equal values produce
     * {@code null}; otherwise reverse modes record the old value, forward modes the new value -
     * with the {@link ObjectTraverse.ReturnValue#REMOVE} marker standing in for a null
     * replacement value.
     */
    private static Object diffScalar(DiffContext ctx, Object ctxVal) {
        if (FastUtils.equal(ctxVal, ctx.original)) {
            return null;
        }

        if (isPatch(ctx.mode)) {
            return ctx.original != null ? ctx.original : ObjectTraverse.ReturnValue.REMOVE;
        } else {
            return ctxVal != null ? ctxVal : ObjectTraverse.ReturnValue.REMOVE;
        }
    }
}
