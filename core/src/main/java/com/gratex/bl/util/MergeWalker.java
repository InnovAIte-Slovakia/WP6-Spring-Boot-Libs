// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Recursive patch walker shared by {@link MergeObjectTraverse} and
 * {@link MergeCacheObjectTraverse}.
 *
 * <p>The walker applies every entry of a patch tree onto the corresponding target node in place.
 * All behavior that differs between a regular merge and a cache refresh lives in the supplied
 * {@link MergePolicy}. The traversal keeps the current path in its stack; policies use
 * it for projection lookups and error messages.</p>
 *
 * <p>Several historically established quirks are preserved: a JSON property returns before the
 * path is popped, scalar patches pop the path only when the policy asks for it, and a complex
 * list patch into a plain (non {@link ListExt}) target does not update the stored list: the merge
 * targets a policy-created temporary list, or fails with a {@link NullPointerException} when the
 * policy creates none.</p>
 *
 * <p>The walker is mutable and not thread-safe: the stack is shared with the owning traverse and
 * grows/shrinks during a merge.</p>
 */
@Getter
@RequiredArgsConstructor
public class MergeWalker {

    /**
     * Root model item passed to {@link #recursiveApply(Object, Object, DslModelItem, String)} for
     * the root value. Its content (not only its presence) drives the root model resolution; nested
     * models are resolved through the policy.
     */
    private final DslObject model;
    /**
     * Current traversal path, shared with the owning traverse. A pushed segment is normally removed
     * when the corresponding value has been merged; the quirk cases described on the class may leave
     * an entry behind.
     */
    private final List<String> stack;
    /**
     * Policy that decides how values are assigned, converted and matched.
     */
    private final MergePolicy policy;

    /**
     * Applies the patch onto the entity in place and returns the resulting target map.
     *
     * @param entity target entity
     * @param patch  patch tree
     * @return the merged target map (possibly a new {@link MapExt} for a plain root map)
     */
    public MapExt apply(Map entity, Map patch) {
        return (MapExt) recursiveApply(patch, entity, model, policy.rootPath());
    }

    /**
     * Applies every entry of {@code from} onto {@code to}.
     *
     * <p>Properties are processed in patch iteration order. Each property is handled by
     * {@link #applyProperty(String, Object, Map, DslObject)}; the target map is updated in
     * place.</p>
     *
     * @param from patch map
     * @param to   target map, updated in place
     * @param meta object model of the target, may be {@code null}
     */
    public void applyProperties(Map from, Map to, DslObject meta) {
        for (Object entryObject : from.entrySet()) {
            Map.Entry entry = (Map.Entry) entryObject;
            applyProperty((String) entry.getKey(), entry.getValue(), to, meta);
        }
    }

    /**
     * Applies one patch property onto the target map.
     *
     * <p>The handling order is: {@code null} removal, opaque JSON assignment, recursive merge of
     * structured values, and finally a plain assignment.</p>
     *
     * @param key   property name
     * @param value patch value
     * @param to    target map, updated in place
     * @param meta  object model of the target, may be {@code null}
     */
    private void applyProperty(String key, Object value, Map to, DslObject meta) {
        DslModelItem prop = meta == null ? null : meta.selectOne(key);
        Object current = to.get(key);

        if (value == null && policy.removeNullValues()) {
            to.remove(key);
            return;
        }
        if (policy.isJson(prop)) {
            policy.assign(to, key, value, current);
            return;
        }
        if (value instanceof Map || value instanceof List) {
            applyStructuredProperty(key, value, to, prop);
            return;
        }
        policy.assign(to, key, value, current);
    }

    /**
     * Applies a map or list patch value that is not opaque JSON.
     *
     * <p>When the target already has a value, the patch is merged recursively into it. Otherwise,
     * the policy may create a modelled child from the patch; if it does not, the value is assigned
     * as it is.</p>
     *
     * @param key   property name
     * @param value patch value (a {@link Map} or a {@link List})
     * @param to    target map, updated in place
     * @param prop  model item of the property, may be {@code null}
     */
    private void applyStructuredProperty(String key, Object value, Map to, DslModelItem prop) {
        Object current = to.get(key);
        if (current != null) {
            recursiveApply(value, current, prop, key);
            return;
        }
        if (policy.removeKeysFromMissingValue()) {
            removeKeys(value);
        }
        if (to instanceof MapExt && applyMissingValue(key, value, (MapExt) to, prop)) {
            return;
        }
        policy.assign(to, key, value, current);
    }

    /**
     * Converts a structured value that is missing in the target into a modelled child when the
     * policy allows it.
     *
     * @param key   property name
     * @param value patch value (a {@link Map} or a {@link List})
     * @param to    target entity
     * @param prop  model item of the property, may be {@code null}
     * @return {@code true} when the value was converted and stored; {@code false} when the caller
     * has to assign it as it is
     */
    private boolean applyMissingValue(String key, Object value, MapExt to, DslModelItem prop) {
        if (!policy.convertMissingValues() || prop == null) {
            return false;
        }
        if (value instanceof List) {
            return applyMissingList(key, (List) value, to, prop);
        }
        if (value instanceof MapExt) {
            return false;
        }
        to.makeMap(key, (Map) value);
        return true;
    }

    /**
     * Converts a list patch that is missing in the target into a modelled list.
     *
     * <p>The conversion is skipped when the patch is already a {@link ListExt} or when the array
     * model holds simple values; in both cases the caller assigns the raw list.</p>
     *
     * @param key   property name
     * @param value patch list
     * @param to    target entity
     * @param prop  model item of the property, must be an array model
     * @return {@code true} when the list was converted and stored; {@code false} when the caller
     * has to assign it as it is
     */
    private boolean applyMissingList(String key, List value, MapExt to, DslModelItem prop) {
        DslArray array = prop.asArray();
        if (value instanceof ListExt || array.isSimpleTypeArray()) {
            return false;
        }
        to.makeList(key, value);
        return true;
    }

    /**
     * Recursively merges one patch value into the target value.
     *
     * <p>The current path is pushed first and removed again before the method returns, except for
     * the documented quirks: an opaque JSON value returns while its path is still on the stack, and
     * a scalar value pops the path only when the policy requires it. A path covered by a projection
     * is skipped without touching the target.</p>
     *
     * @param from patch value (map, list or scalar)
     * @param to   target value
     * @param meta model item of the property, may be {@code null}
     * @param path current property path
     * @return merged target value, or {@code null} when the value is not handled recursively
     */
    public Object recursiveApply(Object from, Object to, DslModelItem meta, String path) {
        boolean pushed = (path != null || policy.addPathWhenNull());
        if (pushed) {
            stack.add(path);
        }

        if (policy.isJson(meta)) {
            return null;
        }

        if (policy.pathCovered()) {
            stack.removeLast();
            return null;
        }

        Object result;
        if (from instanceof Map) {
            result = applyMap((Map) from, to, meta);
        } else if (from instanceof List) {
            result = applyList((List) from, to, meta);
        } else {
            if (policy.popOnFallThrough() && pushed) {
                stack.removeLast();
            }
            return null;
        }

        if (pushed) {
            stack.removeLast();
        }
        return result;
    }

    /**
     * Merges a map patch into a map target.
     *
     * <p>The target must be a map; a mismatch is reported through the policy message. A plain map
     * target is converted to a {@link MapExt} when the model resolves one, and the model is rebound
     * when it differs from the model of the existing {@link MapExt}.</p>
     *
     * <p>The returned map is the merge target. When a nested plain map was converted, the returned
     * {@link MapExt} is discarded by the caller, so the plain map stored in the parent keeps its
     * original content.</p>
     *
     * @param from patch map
     * @param to   target value, must be a {@link Map}
     * @param meta model item of the property, may be {@code null}
     * @return the merged target map
     */
    private Object applyMap(Map from, Object to, DslModelItem meta) {
        Assert assertion = Assert.isTrue(to instanceof Map);
        if (assertion != null) {
            assertion.message(policy.mapMismatchMessage(String.join(".", stack)));
        }

        Map toMap = (Map) to;
        DslObject metaMap = policy.resolveMapModel(meta, from, String.join(".", stack));
        if (!(toMap instanceof MapExt) && metaMap != null) {
            toMap = MapExt.create(metaMap, (Map) to);
        }
        applyProperties(from, toMap, metaMap);
        rebindModel(toMap, metaMap);
        return toMap;
    }

    /**
     * Rebinds a modelled target map to the resolved model when it is bound to a different model.
     *
     * <p>Re-binding uses the policy's remove mode, which drops properties that do not exist in the
     * new model.</p>
     *
     * @param toMap   target map
     * @param metaMap model the target map should be bound to
     */
    private void rebindModel(Map toMap, DslObject metaMap) {
        if (toMap instanceof MapExt && ((MapExt) toMap).getModel() != metaMap) {
            ((MapExt) toMap).setModelRemove(metaMap);
        }
    }

    /**
     * Merges a list patch into a list target.
     *
     * <p>Complex lists are reconciled by item id. Simple-type arrays and unmodelled list properties
     * (where the array model is {@code null}) are replaced in place when the policy allows it.</p>
     *
     * @param from patch list
     * @param to   target value, must be a {@link List}
     * @param meta model item of the property, may be {@code null}
     * @return the resulting target list
     */
    private Object applyList(List from, Object to, DslModelItem meta) {
        DslArray metaArray = (DslArray) meta;
        List toCol = (List) to;
        boolean isComplex = metaArray != null && !metaArray.isSimpleTypeArray();
        if (isComplex) {
            toCol = applyComplexList(from, toCol, metaArray);
        }
        if (!isComplex && policy.replaceSimpleList()) {
            toCol.clear();
            toCol.addAll(from);
        }
        return toCol;
    }

    /**
     * Reconciles a complex list patch item by item.
     *
     * <p>An existing {@link ListExt} target is reused; otherwise the policy may create a new target
     * list. Because the effective target can be a different list from the original one, a plain
     * (non {@link ListExt}) target is never extended: the patch merges into the policy-created list
     * and the original list keeps its content. When the policy creates no list either, the first
     * item lookup fails with a {@link NullPointerException}.</p>
     *
     * @param from      patch list
     * @param toCol     current target list
     * @param metaArray array model of the patched property
     * @return the effective target list (possibly a new list created by the policy)
     */
    private List applyComplexList(List from, List toCol, DslArray metaArray) {
        ListExt<MapExt> toList = toCol instanceof ListExt ? (ListExt<MapExt>) toCol : null;
        if (toList == null) {
            toList = policy.newTargetList(from, metaArray);
            if (toList != null) {
                toCol = toList;
            }
        }
        int index = 0;
        for (Object itemObject : from) {
            applyListItem((Map) itemObject, toList, metaArray, index);
            index++;
        }
        return toCol;
    }

    /**
     * Applies one list patch item.
     *
     * <p>The item model is resolved first, the item is prepared by the policy and matched by id
     * against the target list. The policy handles the matched and unmatched cases.</p>
     *
     * @param item      raw patch item, must be a {@link Map}
     * @param list      target list, may be {@code null} when the policy could not create one
     * @param metaArray array model of the patched property
     * @param index     index of the item in the patch list
     */
    private void applyListItem(Map item, ListExt<MapExt> list, DslArray metaArray, int index) {
        String currentPath = String.join(".", stack);
        DslObject metaMap = policy.resolveListItemModel(metaArray.getItems(), item, currentPath, index);
        Object prepared = policy.prepareListItem(item, metaMap);
        Object toItem = list.lookupId(policy.itemId(prepared, metaMap));
        if (toItem != null) {
            policy.onMatchedItem(this, list, toItem, prepared, item, metaMap, index);
        } else {
            policy.onUnmatchedItem(this, list, prepared, item, metaMap, index);
        }
    }

    /**
     * Removes all {@code _keys} markers from maps nested in the given value.
     *
     * <p>Lists are scanned one level deep; maps are scanned recursively through their values.</p>
     *
     * @param val list or map to clean, anything else is ignored
     */
    public void removeKeys(Object val) {
        if (val instanceof List) {
            for (Object item : (List) val) {
                if (item instanceof Map) {
                    ((Map) item).remove("_keys");
                }
            }
        } else if (val instanceof Map) {
            for (Object v : ((Map) val).values()) {
                removeKeys(v);
            }
        }
    }

    /**
     * Resolves the identity of one map row: the entity id, a single item id or a composite key map.
     *
     * <p>The entity id property takes precedence; item id properties (including a single
     * {@code itemId}) are used only when no entity id property is declared.</p>
     *
     * @param from map whose identity is resolved
     * @param meta object model carrying the id properties, must not be {@code null}
     * @return id value, key map, or {@code null} when the model declares no id
     */
    public Object getItemId(Map from, DslObject meta) {
        if (meta.getEntityIdProperty() != null) {
            return from.get(meta.getEntityIdProperty().getPropertyId());
        } else if (meta.getItemIdProperties() != null) {
            if (meta.getItemIdProperties().size() == 1) {
                return from.get(meta.getItemIdProperties().getFirst().getPropertyId());
            }
            Map result = new LinkedHashMap();
            for (DslProperty prop : meta.getItemIdProperties()) {
                result.put(prop.getPropertyId(), from.get(prop.getPropertyId()));
            }
            return result;
        }
        return null;
    }
}
