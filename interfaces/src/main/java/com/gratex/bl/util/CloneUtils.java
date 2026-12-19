// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.meta.MapObject;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.object.ObjectExt;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Deep-copy helpers for the dynamic {@link MapExt} / {@link ListExt} entity tree.
 *
 * <p>{@link #clone(Object)} copies maps, lists and sets recursively while the per-container
 * identity caches preserve shared references and self-referencing cycles;
 * {@link #cloneForCreate(Object)} additionally strips framework keys, generated item ids, parent
 * references and calculated values so a cloned entity can be inserted as new.
 * {@link #cloneToExt(ObjectExt)} rebuilds a copy that keeps the model of every nested
 * {@link ObjectExt}. Scalars are returned as-is.</p>
 *
 * <p>The caches are keyed by {@link System#identityHashCode(Object)} and validated by identity, so
 * equal-but-distinct containers are cloned independently. A {@code null} cache disables caching for
 * that container kind.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@UtilityClass
public class CloneUtils {

    /**
     * Clones the entity and removes the keys that must not survive a creation: framework metadata,
     * the generated item id, parent references, calculated properties and empty nested maps.
     *
     * <p>Cleanup only runs when the clone is a {@link MapExt} or a {@link ListExt}; a plain map or
     * list is returned as a deep copy with all its keys intact.</p>
     *
     * @param entity entity to clone
     * @param <T>    entity type
     * @return cleaned clone
     */
    @SuppressWarnings("unchecked")
    public static <T> T cloneForCreate(T entity) {
        T result = clone(entity);
        if (result instanceof MapExt) {
            MapExt map = (MapExt) result;
            map.remove("_id");
            map.remove("_revision");
            map.remove("_history");
            map.remove("_events");
            map.remove("_eventsError");
            map.remove("_warning");

            removeIdRecursiveMap(map);

        } else if (result instanceof ListExt) {
            for (Object item : (ListExt<?>) result) {
                removeIdRecursiveMap((MapExt) item);
            }
        }

        return result;
    }

    /**
     * Removes the generated item id, parent references and calculated properties from the entity
     * and, recursively, from every nested {@link MapExt} / {@link ListExt} value; afterward empty
     * nested maps are dropped. The entity is mutated in place.
     *
     * @param entity entity to clean
     */
    public static void removeIdRecursiveMap(MapExt entity) {
        removeModelIds(entity);
        removeNestedIds(entity);
        entity.entrySet().removeIf(entry ->
                entry.getValue() instanceof Map && ((Map) entry.getValue()).isEmpty()
        );
    }

    /**
     * Removes the identifiers derived from the entity model: the generated item id, every parent
     * reference and every calculated property.
     *
     * @param entity entity to clean
     */
    private static void removeModelIds(MapExt entity) {
        DslObject model = entity.getModel();
        removeGeneratedItemId(entity, model);
        removeParentIds(entity, model);
        removeCalculatedProperties(entity, model);
    }

    /**
     * Removes the generated item id property, when the model declares one.
     *
     * @param entity entity to clean
     * @param model  model of the entity
     */
    private static void removeGeneratedItemId(MapExt entity, DslObject model) {
        DslProperty itemId = model.getItemIdGenerated();
        if (itemId != null) {
            entity.remove(itemId.getPropertyId());
        }
    }

    /**
     * Removes every parent reference property declared by the model.
     *
     * @param entity entity to clean
     * @param model  model of the entity
     */
    private static void removeParentIds(MapExt entity, DslObject model) {
        List<DslProperty> parentIds = model.getParentIdProperties();
        if (parentIds == null) {
            return;
        }
        for (DslProperty parentId : parentIds) {
            entity.remove(parentId.getPropertyId());
        }
    }

    /**
     * Removes every property the model marks as calculated.
     *
     * @param entity entity to clean
     * @param model  model of the entity
     */
    private static void removeCalculatedProperties(MapExt entity, DslObject model) {
        Map<String, DslModelItem> props = model.getObjectProperties();
        if (props == null) {
            return;
        }
        for (DslModelItem prop : props.values()) {
            if (prop.isCalculated()) {
                entity.remove(prop.getPropertyId());
            }
        }
    }

    /**
     * Recursively cleans the nested {@link MapExt} and {@link ListExt} values of the entity.
     *
     * @param entity entity whose nested values are cleaned
     */
    private static void removeNestedIds(MapExt entity) {
        for (Map.Entry<String, Object> entry : entity.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof MapExt) {
                removeIdRecursiveMap((MapExt) value);
            } else if (value instanceof ListExt) {
                removeListIds((ListExt<?>) value);
            }
        }
    }

    /**
     * Recursively cleans every {@link MapExt} item of the list.
     *
     * @param list list of entities to clean
     */
    private static void removeListIds(ListExt<?> list) {
        for (Object item : list) {
            removeIdRecursiveMap((MapExt) item);
        }
    }

    /**
     * Deep-copies the entity with fresh identity caches.
     *
     * @param entity entity to clone
     * @param <T>    entity type
     * @return deep copy, or the entity itself when it is not a map, list or set
     */
    public static <T> T clone(T entity) {
        return clone(entity, new HashMap<Integer, List<CloneTree>>(), new HashMap<Integer, List<CloneTree>>(), new HashMap<Integer, List<CloneTree>>());
    }

    /**
     * Identity-cache entry pairing an original container with its clone.
     */
    @Getter
    @Setter
    @AllArgsConstructor
    public static class CloneTree {
        /**
         * Original container instance (compared by identity).
         */
        private Object orig;

        /**
         * Clone created for {@link #orig}.
         */
        private Object cloned;
    }

    /**
     * Creates the empty target map: a model-aware {@link MapExt} clone for a {@link MapExt},
     * otherwise an empty {@link LinkedHashMap}.
     *
     * @param entity source map
     * @return empty target map
     */
    public static Map createMap(Map entity) {
        if (entity instanceof MapExt) {
            return ((MapExt) entity).cloneEmptyMap();
        } else {
            return new LinkedHashMap<>(entity.size());
        }
    }

    /**
     * Creates the empty target list: a model-aware {@link ListExt} clone for a {@link ListExt},
     * otherwise an empty {@link LinkedList}.
     *
     * @param list source list
     * @return empty target list
     * @throws ClassCastException when the source is a {@link ListExt} whose model is neither a
     *                            {@link DslObject} nor a {@link DslOneOf}
     */
    public static List createList(List list) {
        if (list instanceof ListExt) {
            return ((ListExt<?>) list).createEmpty();
        } else {
            return new LinkedList();
        }
    }

    /**
     * Deep-copies the entity using the supplied identity caches.
     *
     * @param entity     entity to clone
     * @param clonedMap  identity cache for maps, may be {@code null}
     * @param clonedList identity cache for lists, may be {@code null}
     * @param clonedSet  identity cache for sets, may be {@code null}
     * @param <T>        entity type
     * @return deep copy, or the entity itself when it is not a map, list or set
     */
    public static <T> T clone(T entity, Map<Integer, List<CloneTree>> clonedMap, Map<Integer, List<CloneTree>> clonedList, Map<Integer, List<CloneTree>> clonedSet) {
        if (entity instanceof Map) {
            return cloneMap((Map) entity, clonedMap, clonedList, clonedSet);
        } else if (entity instanceof List) {
            return cloneList((List) entity, clonedMap, clonedList, clonedSet);
        } else if (entity instanceof Set) {
            return cloneSet((Set) entity, clonedMap, clonedList, clonedSet);
        }
        return entity;
    }

    /**
     * Clones a map, reusing a previously cached clone for the same instance and registering the new
     * clone before its values are copied so cycles terminate.
     *
     * @param entity     map to clone
     * @param clonedMap  identity cache for maps, may be {@code null}
     * @param clonedList identity cache for lists
     * @param clonedSet  identity cache for sets
     * @param <T>        entity type
     * @return clone, or the cached clone of the same instance
     */
    @SuppressWarnings("unchecked")
    private static <T> T cloneMap(Map entity, Map<Integer, List<CloneTree>> clonedMap, Map<Integer, List<CloneTree>> clonedList, Map<Integer, List<CloneTree>> clonedSet) {
        List<CloneTree> ctCache = bucket(clonedMap, entity);
        CloneTree cached = findCached(ctCache, entity);
        if (cached != null) {
            return (T) cached.getCloned();
        }

        Map map = createMap(entity);
        if (ctCache != null) {
            ctCache.add(new CloneTree(entity, map));
        }

        for (Object item : entity.entrySet()) {
            Map.Entry entry = (Map.Entry) item;
            map.put(entry.getKey(), clone(entry.getValue(), clonedMap, clonedList, clonedSet));
        }
        return (T) map;
    }

    /**
     * Clones a list, reusing a previously cached clone for the same instance and registering the
     * new clone before its items are copied so cycles terminate.
     *
     * @param entity     list to clone
     * @param clonedMap  identity cache for maps
     * @param clonedList identity cache for lists, may be {@code null}
     * @param clonedSet  identity cache for sets
     * @param <T>        entity type
     * @return clone, or the cached clone of the same instance
     */
    @SuppressWarnings("unchecked")
    private static <T> T cloneList(List entity, Map<Integer, List<CloneTree>> clonedMap, Map<Integer, List<CloneTree>> clonedList, Map<Integer, List<CloneTree>> clonedSet) {
        List<CloneTree> ctCache = bucket(clonedList, entity);
        CloneTree cached = findCached(ctCache, entity);
        if (cached != null) {
            return (T) cached.getCloned();
        }

        List list = createList(entity);
        if (ctCache != null) {
            ctCache.add(new CloneTree(entity, list));
        }

        for (Object obj : entity) {
            list.add(clone(obj, clonedMap, clonedList, clonedSet));
        }
        return (T) list;
    }

    /**
     * Clones a set into a {@link HashSet}, reusing a previously cached clone for the same instance
     * and registering the new clone before its elements are copied so cycles terminate.
     *
     * @param entity     set to clone
     * @param clonedMap  identity cache for maps
     * @param clonedList identity cache for lists
     * @param clonedSet  identity cache for sets, may be {@code null}
     * @param <T>        entity type
     * @return clone, or the cached clone of the same instance
     */
    @SuppressWarnings("unchecked")
    private static <T> T cloneSet(Set entity, Map<Integer, List<CloneTree>> clonedMap, Map<Integer, List<CloneTree>> clonedList, Map<Integer, List<CloneTree>> clonedSet) {
        List<CloneTree> ctCache = bucket(clonedSet, entity);
        CloneTree cached = findCached(ctCache, entity);
        if (cached != null) {
            return (T) cached.getCloned();
        }

        Set<Object> set = new HashSet<>(entity.size());
        if (ctCache != null) {
            ctCache.add(new CloneTree(entity, set));
        }

        for (Object obj : entity) {
            set.add(clone(obj, clonedMap, clonedList, clonedSet));
        }
        return (T) set;
    }

    /**
     * Returns the identity-cache bucket for the entity, creating and registering an empty bucket
     * when caching is enabled and none exists yet.
     *
     * @param cache  identity cache, may be {@code null} to disable caching
     * @param entity container being cloned
     * @return bucket of cached clones, or {@code null} when caching is disabled
     */
    private static List<CloneTree> bucket(Map<Integer, List<CloneTree>> cache, Object entity) {
        if (cache == null) {
            return null;
        }
        int ic = System.identityHashCode(entity);
        List<CloneTree> ctCache = cache.get(ic);
        if (ctCache == null) {
            ctCache = new ArrayList<>(1);
            cache.put(ic, ctCache);
        }
        return ctCache;
    }

    /**
     * Finds the cached clone of the exact entity instance in the bucket.
     *
     * @param ctCache bucket to search, may be {@code null}
     * @param entity  container being cloned
     * @return cached entry, or {@code null} when the instance has not been cloned yet
     */
    private static CloneTree findCached(List<CloneTree> ctCache, Object entity) {
        if (ctCache == null) {
            return null;
        }
        for (CloneTree ct : ctCache) {
            if (ct.getOrig() == entity) {
                return ct;
            }
        }
        return null;
    }

    /**
     * Reports whether the entity is a native {@link MapObject} or, for a {@link MapExt} /
     * {@link ListExt}, contains one as a (recursively reached) {@link ObjectExt} value. Plain
     * {@link Map} or {@link List} values are not descended into.
     *
     * @param entity entity to inspect
     * @return {@code true} when a native object is present
     */
    public static boolean containsNative(Object entity) {
        if (entity instanceof MapObject) {
            return true;
        }
        if (entity instanceof MapExt) {
            return mapContainsNative((MapExt) entity);
        }
        if (entity instanceof ListExt) {
            return listContainsNative((ListExt<?>) entity);
        }
        return false;
    }

    /**
     * Scans the map values for a native object, descending into nested {@link ObjectExt} values.
     *
     * @param map map to inspect
     * @return {@code true} when a native object is found
     */
    private static boolean mapContainsNative(MapExt map) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object val = entry.getValue();
            if (val instanceof ObjectExt && containsNative(val)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Scans the list items for a native object.
     *
     * @param list list to inspect
     * @return {@code true} when a native object is found
     */
    private static boolean listContainsNative(ListExt<?> list) {
        for (Object item : list) {
            if (containsNative(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Rebuilds a copy that keeps the model of every nested {@link ObjectExt}: {@link MapExt} and
     * {@link ListExt} containers are recreated with their model and their {@link ObjectExt} values
     * are cloned recursively, while scalars are shared. Any other {@link ObjectExt} is returned
     * unchanged.
     *
     * @param entity entity to copy
     * @param <T>    entity type
     * @return model-preserving copy
     */
    @SuppressWarnings("unchecked")
    public static <T extends ObjectExt> T cloneToExt(T entity) {
        if (entity instanceof MapExt) {
            return (T) cloneToExtMap((MapExt) entity);
        }
        if (entity instanceof ListExt) {
            return (T) cloneToExtList((ListExt) entity);
        }
        return entity;
    }

    /**
     * Rebuilds a {@link MapExt} with the same model and recursively cloned {@link ObjectExt}
     * values; all other values are shared by reference.
     *
     * @param map map to copy
     * @return model-preserving copy
     */
    private static MapExt cloneToExtMap(MapExt map) {
        MapExt clone = new MapExt(map.getModel());
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object val = entry.getValue();
            if (val instanceof ObjectExt) {
                clone.put(entry.getKey(), cloneToExt((ObjectExt) val));
            } else {
                clone.put(entry.getKey(), val);
            }
        }
        return clone;
    }

    /**
     * Rebuilds a {@link ListExt} with the same model and recursively cloned items.
     *
     * @param list list to copy
     * @return model-preserving copy
     * @throws ClassCastException when the list model is neither a {@link DslObject} nor a
     *                            {@link DslOneOf}
     */
    private static ListExt cloneToExtList(ListExt list) {
        DslModelItem modelItem = list.getModel();
        ListExt clone;
        if (modelItem instanceof DslObject) {
            clone = new ListExt((DslObject) modelItem);
        } else {
            clone = new ListExt((DslOneOf) modelItem);
        }

        for (Object item : list) {
            clone.add((MapExt) cloneToExt((ObjectExt) item));
        }
        return clone;
    }
}
