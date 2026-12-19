package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.interfaces.persistence.PersistenceContext;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Traversable;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Utility toolkit for GDF3 entity trees ({@code MapExt} / {@code ListExt}) and dotted property
 * paths.
 *
 * <p>The core block ({@code recursiveInsertMap} / {@code recursiveInsertList},
 * {@code recursiveDeleteMap} / {@code recursiveDeleteList} and {@code recursiveRemoveValue})
 * serves {@link MapDiffUtils} in {@link MapDiffUtils.DiffMode#DATABASE DATABASE} mode: new
 * sub-entities are extracted into insert {@link PersistenceContext}s, removed sub-entities are
 * registered for deletion, and the value returned to the parent tree keeps only content that is
 * not itself a sub-entity - plain nested objects and scalars stay in place, sub-collections are
 * extracted away.
 *
 * <p>The remaining helpers group into path access and list lookup ({@link #put}, {@link #add},
 * {@link #getId}, {@link #path}), emptiness and patch probes ({@link #isValueType},
 * {@link #isNullOrEmpty}, {@link #isEmptyPatch}), cache and merge operations ({@link #mergeCache},
 * {@link #deepMerge}, {@link #applyParentFk}) and model lifecycle management
 * ({@link #removeModelRecursive} / {@link #resetModelRecursive}).
 */
@Slf4j
@UtilityClass
public class MapUtils {

    /**
     * Wraps the iterable in a {@link Traversable} adapter for functional traversal.
     *
     * @param iterable elements to walk
     * @return traversal adapter streaming the iterable's elements in order
     */
    public static Traversable<MapExt> traversable(Iterable<MapExt> iterable) {
        return Traversable.traversable(iterable);
    }

    /**
     * Sets a value on the property reached by the given dot path. Missing intermediate objects
     * are created on the way down (with their model attached, see {@code MapExt.preparePath});
     * polymorphic (oneOf) path segments may carry the discriminator value.
     *
     * @param entity       entity tree to modify (does not need to be the tree root)
     * @param propertyPath dot-separated path over object properties, e.g. {@code "details.note"}
     * @param value        value to store under the final property
     */
    public static void put(MapExt entity, String propertyPath, Object value) {
        entity.preparePath(
                propertyPath,
                item -> item.right().put(item.left(), value)
        );
    }

    /**
     * Appends a value to the list on the property reached by the given dot path (navigation as
     * in {@link #put}).
     *
     * <p>When the property holds a non-empty list the value is appended in place; a missing or
     * empty property is replaced by a fresh plain {@code ArrayList} holding the value. Note the
     * quirk this implies: metadata (model) of an existing but EMPTY {@code ListExt} is silently
     * dropped, because the empty list is replaced by a plain list.
     *
     * @param entity       entity tree to modify (does not need to be the tree root)
     * @param propertyPath dot-separated path over object properties pointing to a list
     * @param value        value to append
     */
    public static void add(MapExt entity, String propertyPath, Object value) {
        entity.preparePath(propertyPath, item -> {
            String k = item.left();
            Map v = item.right();

            List<Object> list = (List<Object>) v.get(k);
            if (list != null && !list.isEmpty()) {
                list.add(value);
            } else {
                List<Object> fresh = new ArrayList<>();
                fresh.add(value);
                v.put(k, fresh);
            }

            return null;
        });
    }

    /**
     * Finds the list item with the given item id on the property reached by the given dot path.
     *
     * @param entity       entity tree to search
     * @param propertyPath dot-separated path to a list property
     * @param id           item id to look up
     * @return the matching item, or {@code null} when the id is unknown
     * @throws NullPointerException when the property does not hold a list (no null-safe fallback)
     */
    public static MapExt getId(MapExt entity, String propertyPath, Object id) {
        ListExt<MapExt> list = entity.list(propertyPath);
        return list.lookupId(id);
    }

    /**
     * Decides whether a value counts as a scalar ("value type") for traversal and diff purposes:
     * any {@code Map} is an object; for a non-empty collection only its FIRST element decides -
     * a collection whose first element is a {@code Map} is an object collection, everything else
     * is a value collection (the rest of the elements is irrelevant). All further values,
     * including {@code null} and empty collections, count as value types.
     *
     * @param data value to classify
     * @return {@code true} when the value behaves as a scalar leaf
     */
    public static boolean isValueType(Object data) {
        if (data instanceof Map) {
            return false;
        }

        if (data instanceof Collection<?> collection && !collection.isEmpty()) {
            Object firstElement = collection.iterator().next();
            return !(firstElement instanceof Map);
        }

        return true;
    }

    /**
     * Compatibility shim delegating to {@link MapDiffUtils#diff(MapExt, MapExt)} - identical
     * behavior, the diff engine moved to {@link MapDiffUtils} during the Groovy-to-Java cleanup.
     *
     * @param value    the new state
     * @param original the old state
     * @return sparse diff holding only the changed parts, or {@code null} when the trees are equal
     * @deprecated use {@link MapDiffUtils#diff(MapExt, MapExt)} instead.
     */
    @Deprecated
    public static MapExt diff(MapExt value, MapExt original) {
        return MapDiffUtils.diff(value, original);
    }

    /**
     * Compatibility shim delegating to {@link MapDiffUtils#diff(MapExt, MapExt, MapDiffUtils.DiffMode)}.
     *
     * @param value    the new state
     * @param original the old state
     * @param mode     variant controlling the direction (old vs. new values) and markers of the result
     * @return sparse diff holding only the changed parts, or {@code null} when nothing changed
     * @deprecated use {@link MapDiffUtils#diff(MapExt, MapExt, MapDiffUtils.DiffMode)} instead.
     */
    @Deprecated
    public static MapExt diff(MapExt value, MapExt original, MapDiffUtils.DiffMode mode) {
        return MapDiffUtils.diff(value, original, mode);
    }

    /**
     * Compatibility shim delegating to {@link MapDiffUtils#diff(MapExt, MapExt, List, MapDiffUtils.DiffMode)}.
     *
     * @param value    the new state
     * @param original the old state
     * @param sub      collector of persistence contexts (used by DATABASE mode);
     *                 may be {@code null} in all other modes
     * @param mode     variant controlling the direction (old vs. new values) and markers of the result
     * @return sparse diff holding only the changed parts, or {@code null} when nothing changed;
     * also {@code null} in DATABASE mode when all changes were extracted into {@code sub}
     * @deprecated use {@link MapDiffUtils#diff(MapExt, MapExt, List, MapDiffUtils.DiffMode)} instead.
     */
    @Deprecated
    public static MapExt diff(MapExt value, MapExt original, List<PersistenceContext> sub, MapDiffUtils.DiffMode mode) {
        return MapDiffUtils.diff(value, original, sub, mode);
    }

    /**
     * Emptiness probe used by the diff engine: {@code true} for {@code null}, an empty
     * {@code Map} (including an empty {@code MapExt}) or an empty {@code Collection}. Every
     * other value counts as populated - scalars too, even the empty string and opaque markers
     * (whose internal emptiness is not what this probe means).
     *
     * @param value value to test
     * @return {@code true} when there is no {@code Map} / {@code Collection} content
     */
    public static boolean isNullOrEmpty(Object value) {
        return value == null ||
                (value instanceof Map && ((Map<?, ?>) value).isEmpty()) ||
                (value instanceof Collection && ((Collection<?>) value).isEmpty());
    }

    /**
     * Groovy truth semantics for a nullable value, used where the original implementation relied
     * on implicit truthiness.
     *
     * <p>{@code null}, {@code false}, empty strings/collections/maps, numeric zero (including
     * {@code NaN}) and the {@code \0} character are falsy; everything else is truthy. The value
     * domain matches what {@link MapExt#getAt(String)} can return for persisted JSON-like data.</p>
     *
     * @param value value to test, may be {@code null}
     * @return {@code true} when Groovy would consider the value truthy
     */
    public static boolean isTruthy(Object value) {
        return switch (value) {
            case null -> false;
            case Boolean bool -> bool;
            case CharSequence chars -> !chars.isEmpty();
            case Collection<?> collection -> !collection.isEmpty();
            case Map<?, ?> map -> !map.isEmpty();
            case Double number -> number != 0.0d && !number.isNaN();
            case Float number -> number != 0.0f && !number.isNaN();
            case Number number -> number.doubleValue() != 0.0d;
            case Character character -> character != 0;
            default -> true;
        };
    }

    /**
     * Prepares a list value for database insert: when the item model carries no recursive
     * sub-collection name the list needs no flattening and is returned unchanged. Otherwise every
     * item is processed through {@link #recursiveInsertMap} - plain items are kept by identity,
     * items reduced by sub-collection extraction come back as clones, and items fully registered
     * as their own insert contexts ({@code null} result) are dropped from the surviving content.
     *
     * <p>The result is built lazily: whenever at least one item survives, a fresh list collects
     * the survivors (clones and unmodified items alike); when the list is empty or every item was
     * extracted, the original list instance is returned unchanged.
     *
     * @param list         list to process
     * @param parent       owner entity providing FK values
     * @param directParent nested object the list is attached to
     * @param sub          persistence context collector
     * @param <T>          list item type
     * @return processed list, as described above
     */
    public static <T extends MapExt> ListExt<T> recursiveInsertList(ListExt<T> list, MapExt parent, MapExt directParent, List<PersistenceContext> sub) {
        DslModelItem meta = list.getModel();
        if (meta.getSubCollectionRecursiveName() == null) {
            return list;
        }

        ListExt<T> cloned = null;
        for (MapExt item : list) {
            MapExt mapExt = recursiveInsertMap(item, parent, directParent, sub);
            if (mapExt == null) {
                continue;
            }
            if (cloned == null) {
                cloned = list.createEmpty();
            }

            cloned.add((T) mapExt);
        }

        return cloned;
    }

    /**
     * Fills the parent FK values of the entity's {@code parentIdProperties}: for every such
     * property the value is resolved from the parent by the chain
     * {@code parent[parentIdName]} &rarr; {@code parent[propertyId]} &rarr; (only when the model
     * defines a single parent id property) {@code parent.getItemId()}. A property whose chain
     * yields nothing is left untouched; a {@code null} parent is a no-op.
     *
     * @param map    entity receiving the FK values
     * @param parent owner entity the values are taken from
     * @throws IllegalArgumentException when the model defines no parent id property
     *                                  ("Parent id property not defined")
     */
    public static void applyParentFk(MapExt map, MapExt parent) {
        if (parent == null) {
            return;
        }

        DslObject meta = map.getModel();
        if (meta.getParentIdProperties() == null) {
            log.info("HINT: propertyId: {}", meta.getPropertyId());
        }

        Optional.ofNullable(Assert.notNull(meta.getParentIdProperties()))
                .ifPresent(anAssert -> anAssert.message("Parent id property not defined"));

        for (DslProperty prop : meta.getParentIdProperties()) {
            Object parentFk = null;
            if (prop.getParentIdName() != null) {
                parentFk = parent.get(prop.getParentIdName());
            }
            if (parentFk == null) {
                parentFk = parent.get(prop.getPropertyId());
            }
            if (parentFk == null && meta.getParentIdProperties().size() == 1) {
                parentFk = parent.getItemId();
            }
            if (parentFk != null) {
                map.put(prop.getPropertyId(), parentFk);
            }
        }
    }

    /**
     * Prepares an object value for database insert: sub-entities are extracted into insert
     * {@link PersistenceContext}s collected in {@code sub}, parent FKs are filled via
     * {@link #applyParentFk}, and the value that remains inside the parent tree is returned.
     *
     * <p>Branches by the model: a modelless map logs a warning and yields {@code null} (nothing
     * is registered); a sub-entity - a model marked as sub-collection - is FK-completed, reduced
     * by extracting its own (recursive) sub-collections, registered in {@code sub} ({@code cloned}
     * flag set when a clone replaced the original) and always yields {@code null}; a plain nested
     * object has its own children walked and is returned either unchanged (same instance) or as
     * a clone without the extracted keys.
     *
     * @param map          value to process
     * @param parent       owner entity providing FK values
     * @param directParent nested object the value is attached to
     * @param sub          persistence context collector
     * @return the value to keep in the parent tree, or {@code null} when the value was fully
     * handled by registration in {@code sub} (or was modelless)
     */
    public static MapExt recursiveInsertMap(MapExt map, MapExt parent, MapExt directParent, List<PersistenceContext> sub) {
        DslObject meta = map.getModel();
        if (meta == null) {
            log.warn("Meta is null for: {}", map);
            return null;
        }

        MapExt innerParent = parent;
        if (meta.getSubCollection() != null) {
            if (collectAsPlainSubEntity(map, parent, directParent, sub)) {
                return null;
            }
            innerParent = map;
        }

        ChildChanges changes = collectChildChanges(map, innerParent, sub);
        MapExt cloned = changes.isEmpty()
                ? map
                : cloneWithoutCollected(meta, map, changes.collected, changes.modified);

        if (meta.getSubCollection() != null) {
            sub.add(subEntityContext(cloned, cloned != map));
            return null;
        }
        return cloned;
    }

    /**
     * Applies parent FKs from {@code parent} and, when it differs, also from
     * {@code directParent}, then registers {@code map} as a terminal (non-recursive) insert
     * context in {@code sub} when the model carries no recursive sub-collection.
     *
     * @param map          sub-entity to prepare
     * @param parent       owner entity providing the FK values
     * @param directParent nested object the sub-collection is attached to
     * @param sub          persistence context collector
     * @return {@code true} when the sub-entity is terminal: it was registered and no further
     * processing is needed; {@code false} when the walk must continue deeper
     */
    private static boolean collectAsPlainSubEntity(MapExt map, MapExt parent, MapExt directParent, List<PersistenceContext> sub) {
        applyParentFk(map, parent);

        if (parent != directParent) {
            applyParentFk(map, directParent);
        }

        if (map.getModel().hasRecursiveSubCollection()) {
            return false;
        }

        sub.add(subEntityContext(map, false));
        return true;
    }

    /**
     * Creates a fresh insert-side persistence context (delete flag left unset) for the entity.
     *
     * @param entity   entity to register
     * @param isCloned whether the registered instance was reduced by sub-collection extraction
     * @return the new persistence context
     */
    private static PersistenceContext subEntityContext(MapExt entity, boolean isCloned) {
        PersistenceContext pc = new PersistenceContext();
        pc.setCloned(isCloned);
        pc.setEntity(entity);
        return pc;
    }

    /**
     * Result of the mutating entry pass ({@link #collectChildChanges}): recursion side effects
     * land in the {@code sub} collector, the local value changes are returned instead.
     *
     * @param modified  keys whose child values were replaced by their processed clone
     * @param collected keys whose child values were fully extracted away
     */
    private record ChildChanges(Map<String, Object> modified,
                                List<String> collected) {
        boolean isEmpty() {
            return modified == null && collected == null;
        }
    }

    /**
     * Mutating entry pass over the map: every value that is itself a {@code MapExt} or
     * {@code ListExt} is processed by {@link #recursiveInsertMap} / {@link #recursiveInsertList}
     * (children FK to {@code innerParent}, {@code map} acts as their direct parent). Plain values
     * and entity references that came back unchanged are left alone; extracted-away children are
     * collected and replacement clones are tracked for the subsequent clone step.
     *
     * @param map         value whose entity children are processed
     * @param innerParent parent entity providing FK values to the children
     * @param sub         persistence context collector
     * @return recorded value changes, empty when nothing had to change
     */
    private static ChildChanges collectChildChanges(MapExt map, MapExt innerParent, List<PersistenceContext> sub) {
        Map<String, Object> modified = null;
        List<String> collected = null;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            Object v = e.getValue();
            if (!(v instanceof MapExt || v instanceof ListExt)) {
                continue;
            }

            Object itemExt = v instanceof MapExt
                    ? recursiveInsertMap((MapExt) v, innerParent, map, sub)
                    : recursiveInsertList((ListExt) v, innerParent, map, sub);

            if (itemExt == null) {
                collected = lazyAdd(collected, e.getKey());
            } else if (v != itemExt) {
                modified = lazyPut(modified, e.getKey(), itemExt);
            }
        }
        return new ChildChanges(modified, collected);
    }

    /**
     * Lazily initialized append: creates the list on first use.
     *
     * @param list current list, {@code null} before the first use
     * @param key  key to append
     * @return the list with the key appended
     */
    private static List<String> lazyAdd(List<String> list, String key) {
        if (list == null) {
            list = new ArrayList<>();
        }
        list.add(key);
        return list;
    }

    /**
     * Lazily initialized insertion: creates the map on first use.
     *
     * @param map   current map, {@code null} before the first use
     * @param key   key to insert
     * @param value value to insert
     * @return the map with the entry present
     */
    private static Map<String, Object> lazyPut(Map<String, Object> map, String key, Object value) {
        if (map == null) {
            map = new HashMap<>();
        }
        map.put(key, value);
        return map;
    }

    /**
     * Shallow clone of the map created with the entity's model: keys that were fully extracted
     * are skipped, modified keys carry their processed replacement and all surviving values are
     * copied by reference.
     *
     * @param meta      model to attach to the clone
     * @param map       source map
     * @param collected keys whose values were fully extracted (may be {@code null})
     * @param modified  keys mapping to processed replacement values (may be {@code null})
     * @return the reduced clone
     */
    private static MapExt cloneWithoutCollected(DslObject meta, MapExt map, List<String> collected, Map<String, Object> modified) {
        MapExt cloned = MapExt.create(meta);
        for (Map.Entry<String, Object> e : map.entrySet()) {
            String k = e.getKey();
            if (collected != null && collected.contains(k)) {
                continue;
            }
            cloned.put(k, modified != null && modified.containsKey(k) ? modified.get(k) : e.getValue());
        }
        return cloned;
    }

    /**
     * Registers every list item for database deletion through {@link #recursiveDeleteMap}.
     *
     * @param list list to process
     * @param sub  persistence context collector
     */
    public static void recursiveDeleteList(ListExt<? extends MapExt> list, List<PersistenceContext> sub) {
        for (MapExt item : list) {
            recursiveDeleteMap(item, sub);
        }
    }

    /**
     * Registers the subtree for database deletion: a sub-entity (model marked as sub-collection)
     * gets a delete context in {@code sub} and is walked deeper only when its sub-collection is
     * recursive; afterwards every {@code MapExt} / {@code ListExt} child is processed
     * recursively, each sub-entity raising its own delete context.
     *
     * <p>Note the asymmetry to the insert pass: there is no modelless guard here, so a missing
     * model dereferences with a {@link NullPointerException}.
     *
     * @param map subtree to register for deletion
     * @param sub persistence context collector
     */
    public static void recursiveDeleteMap(MapExt map, List<PersistenceContext> sub) {
        DslObject meta = map.getModel();
        if (meta.getSubCollection() != null) {
            PersistenceContext persistenceContext = new PersistenceContext();
            persistenceContext.setEntity(map);
            persistenceContext.setDelete(true);

            sub.add(persistenceContext);

            if (!meta.hasRecursiveSubCollection()) {
                return;
            }
        }

        for (Map.Entry<String, Object> e : map.entrySet()) {
            Object v = e.getValue();

            if (v instanceof MapExt) {
                recursiveDeleteMap((MapExt) v, sub);
            } else if (v instanceof ListExt) {
                recursiveDeleteList((ListExt) v, sub);
            }
        }
    }

    /**
     * Only for native SQL tables. Builds the removal template of the value: a fresh entity (same
     * model) holding only remove markers - scalar properties (and plain lists, which count as
     * scalars here) become {@link ObjectTraverse.ReturnValue#REMOVE}, {@code ListExt} children
     * are omitted, and nested object children are recursed only when the object itself is not a
     * sub-collection, so a sub-collection root omits its object children entirely.
     *
     * @param val entity to build the removal template for
     * @return the processed removal template
     */
    public static Object recursiveRemoveValue(MapExt val) {
        MapExt retVal = new MapExt(val.getModel());
        DslObject meta = val.getModel();
        for (Map.Entry<String, Object> e : val.entrySet()) {
            Object item = e.getValue();
            if (item instanceof MapExt) {
                if (meta.getSubCollection() == null) { //inner sub object NOT sub collection
                    retVal.put(e.getKey(), recursiveRemoveValue((MapExt) item));
                }
            } else if (!(item instanceof ListExt)) {
                retVal.put(e.getKey(), ObjectTraverse.ReturnValue.REMOVE);
            }
        }

        return retVal;
    }

    /**
     * Refreshes the cached entity from a freshly read one, mutating {@code cached} in place and
     * returning the same instance (see {@code MergeCacheObjectTraverse}): only missing
     * ({@code null}) properties get filled - scalar values are copied as is, nested object/list
     * values as raw structures (no {@code MapExt}/{@code ListExt} wrapping); existing nested
     * objects are merged recursively and in place; list values merge per item id, filling only
     * modelled missing sub-properties of matched items (no items added or removed, no differing
     * scalars overwritten). Paths covered by the projection are skipped entirely.
     *
     * <p>Note the validation asymmetry: list items of the read side are converted through the
     * model, so a property unknown to the model aborts the whole merge with a
     * {@code FrameworkException}, while an unknown top-level property of the read side is
     * silently copied into the cache.
     *
     * @param cached     cached entity to refresh (mutated in place)
     * @param read       freshly read state providing the values
     * @param model      model of the entity
     * @param projection dot-names of paths excluded from refresh, may be empty
     * @return the {@code cached} instance itself
     */
    public static MapExt mergeCache(Map cached, Map read, DslObject model, Collection<String> projection) {
        return MergeCacheObjectTraverse.merge(cached, read, model, projection);
    }

    /**
     * Thin alias for {@link MapPathResolver#path(Object, String)}: resolves a dot-separated
     * property path (optionally with {@code prop[itemId]} item selectors) over entity trees.
     * Missing path parts resolve to {@code null}; scalars met mid-path and invalid selectors
     * throw {@link IllegalArgumentException}.
     *
     * @param source  starting object, may be {@code null}
     * @param dotPath dot-separated property path
     * @param <T>     expected result type (unchecked cast)
     * @return the value at the path, or {@code null} when an intermediate or the leaf is missing
     */
    public static <T> T path(Object source, String dotPath) {
        return MapPathResolver.path(source, dotPath);
    }

    /**
     * Checks whether a patch carries no property beyond the listed ones.
     *
     * @param patch patch map, may be {@code null}
     * @param props properties that do not count as content
     * @return {@code true} when the patch is {@code null} or every key is contained in
     * {@code props}
     */
    public static boolean isEmptyPatchExcept(Map patch, String... props) {
        if (patch == null) {
            return true;
        }

        int sz = patch.size();
        for (String prop : props) {
            if (patch.containsKey(prop)) {
                sz--;
            }
        }
        return sz == 0;
    }

    /**
     * Checks whether a patch is content-free: {@code null}, empty, or holding nothing but the
     * system keys {@code _revision}, {@code workflow} and {@code _history} at the root plus
     * nothing but {@code history} inside {@code workflow}. Any other key - root or nested
     * workflow content - means real content.
     *
     * @param patch patch map, may be {@code null}
     * @return {@code true} when the patch has no business content
     */
    public static boolean isEmptyPatch(Map patch) {
        return isEmptyPatchExcept(patch, "_revision", "workflow", "_history") &&
                isEmptyPatchExcept((Map) MapPathResolver.path(patch, "workflow"), "history");
    }

    /**
     * Deep-merges {@code source} into {@code target}, mutating only the target. Nested
     * {@code Map} values present on both sides are merged recursively keeping the target's
     * instance; list values are CONCATENATED - the target list is mutated in place by appending
     * a clone of the source list. Type mismatches override the target value with a clone of the
     * source value; scalars simply override. The source is left untouched. Source keys are
     * treated as {@code String} property names - other key types are not supported.
     *
     * @param <K>    unused type parameter (no effect on behavior)
     * @param target map to merge into (mutated)
     * @param source map to merge from (read only)
     */
    public static <K> void deepMerge(Map target, Map source) {
        for (Map.Entry e : (Iterable<Map.Entry>) source.entrySet()) {
            String k = (String) e.getKey();
            Object v = e.getValue();
            // inner object in source
            Object tv = target.get(k);
            if (v instanceof Map) {
                // it is object in target as well
                if (tv instanceof Map) {
                    deepMerge((Map) tv, (Map) v);
                }
                // otherwise override if data types not matched
                else {
                    target.put(k, CloneUtils.clone(v));
                }
            }
            // else it is array
            else if (v instanceof List) {
                // match data type in target
                if (tv instanceof List) {
                    // merge lists
                    ((List) tv).addAll((List) CloneUtils.clone(v));
                }
                // override otherwise
                else {
                    target.put(k, (List) CloneUtils.clone(v));
                }
            }
            // simple type
            else {
                // override
                target.put(k, CloneUtils.clone(v));
            }
        }
    }

    /**
     * Clears and re-attaches the model hierarchy starting at the root model. After
     * {@link #removeModelRecursive}, the root entity is re-modelled in remove mode (see
     * {@code MapExt.setModelRemove}), which cascades models back through nested objects and
     * lists (lists get the item model) - and prunes keys unknown to the model at every level.
     * The reserved {@code _delete} key survives the pruning and modelled {@code null}-valued
     * properties are kept.
     *
     * @param entity entity tree to re-model
     * @param model  the entity's root model
     */
    public static void resetModelRecursive(MapExt entity, DslObject model) {
        removeModelRecursive(entity);
        entity.setModelRemove(model);
    }

    /**
     * Strips model references at every level: on the entity itself, on each nested
     * {@code MapExt} child and on {@code ListExt} children including their items.
     *
     * @param entity entity tree to strip
     */
    public static void removeModelRecursive(MapExt entity) {
        entity.resetModel();

        for (Map.Entry<String, Object> entry : entity.entrySet()) {
            Object value = entry.getValue();

            if (value instanceof MapExt) {
                removeModelRecursive((MapExt) value);
            } else if (value instanceof ListExt val) {
                val.resetModel();
                for (Object item : val) {
                    removeModelRecursive((MapExt) item);
                }
            }
        }
    }
}
