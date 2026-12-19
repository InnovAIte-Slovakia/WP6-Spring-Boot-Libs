// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.*;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * Merge policy used when applying an API patch onto a modelled entity.
 *
 * <p>Missing modelled objects and lists are created from the patch, {@code null} values remove the
 * corresponding property, JSON properties are assigned as opaque trees, and complex lists are
 * reconciled by item id. {@code _keys} markers are converted into real key values. On a matched
 * list item, a {@code _delete} marker equal to the boolean {@code true} removes the target item; on
 * an unmatched item, any truthy {@code _delete} marker is rejected.</p>
 *
 * <p>The policy is used by {@link MergeObjectTraverse}; it keeps a reference to the owner so error
 * messages can include the entity id and the current traversal path.</p>
 */
@RequiredArgsConstructor
public final class ObjectMergePolicy implements MergePolicy {

    /**
     * Traverse that supplies the entity id and the traversal stack.
     */
    private final MergeObjectTraverse owner;

    /**
     * {@inheritDoc}
     *
     * <p>The walker starts with the JSON-path style root ({@code $}).</p>
     */
    @Override
    public String rootPath() {
        return "$";
    }

    /**
     * {@inheritDoc}
     *
     * <p>A {@code null} path (for example a recursive list item merge) is pushed as well, so the
     * stack keeps the same depth; a {@code null} segment joins as the text {@code null}.</p>
     */
    @Override
    public boolean addPathWhenNull() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Scalar values leave their path on the stack; the stale entry is part of the established
     * behavior pinned by the tests.</p>
     */
    @Override
    public boolean popOnFallThrough() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Only modelled properties of type {@link DslType#Json} are treated as opaque JSON.</p>
     */
    @Override
    public boolean isJson(DslModelItem meta) {
        return meta instanceof DslProperty && ((DslProperty) meta).getType() == DslType.Json;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A {@code null} patch value removes the target property.</p>
     */
    @Override
    public boolean removeNullValues() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Values missing in the target are cleaned before they are converted or assigned.</p>
     */
    @Override
    public boolean removeKeysFromMissingValue() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Missing modelled objects and lists are created from the patch instead of being stored as
     * raw maps or lists.</p>
     */
    @Override
    public boolean convertMissingValues() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The value always overwrites the current target value.</p>
     */
    @Override
    public void assign(Map to, String key, Object value, Object current) {
        to.put(key, value);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A regular entity merge has no projections, so no path is ever covered.</p>
     */
    @Override
    public boolean pathCovered() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * @param path current traversal path
     * @return message including the entity id and the path whose patch map has no map target
     */
    @Override
    public String mapMismatchMessage(String path) {
        return "Recursive merge error. Expected map in target object for entity : %s path in patch : %s"
                .formatted(owner.getEntityId(), path);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A one-of model is resolved by the patch value; a missing one-of arm is rejected with an
     * error naming the entity and path. When {@code meta} is {@code null} the result is
     * {@code null}, so the existing raw map is used as the merge target.</p>
     *
     * @param meta    model item, may be {@code null}
     * @param fromMap patch map used to select a one-of arm
     * @param path    current traversal path used in the error message
     * @return resolved object model, may be {@code null}
     */
    @Override
    public DslObject resolveMapModel(DslModelItem meta, Map fromMap, String path) {
        if (meta instanceof DslOneOf) {
            DslObject metaMap = ((DslOneOf) meta).findType(fromMap);
            Assert assertion = Assert.notNull(metaMap);
            if (assertion != null) {
                assertion.message("OneOf type not found for entity : %s on path: %s".formatted(owner.getEntityId(), path));
            }
            return metaMap;
        }
        return meta == null ? null : meta.asObject();
    }

    /**
     * {@inheritDoc}
     *
     * @param from      patch list
     * @param metaArray array model of the patched property
     * @return a new empty list bound to the array model
     */
    @Override
    public ListExt<MapExt> newTargetList(Object from, DslArray metaArray) {
        return new ListExt<MapExt>(metaArray);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A one-of item model is resolved by the item value; a missing one-of arm is rejected with an
     * error naming the entity, path and item index.</p>
     *
     * @param items item model of the array
     * @param item  patch list item used to select a one-of arm
     * @param path  current traversal path used in the error message
     * @param index item index used in the error message
     * @return resolved object model
     */
    @Override
    public DslObject resolveListItemModel(DslModelItem items, Map item, String path, int index) {
        if (items instanceof DslOneOf) {
            DslObject metaMap = ((DslOneOf) items).findType(item);
            Assert assertion = Assert.notNull(metaMap);
            if (assertion != null) {
                assertion.message("OneOf type not found for entity : %s on path: %s[%d]".formatted(owner.getEntityId(), path, index));
            }
            return metaMap;
        }
        return items.asObject();
    }

    /**
     * {@inheritDoc}
     *
     * <p>A {@code _keys} marker is converted into real key values using the key property models and
     * then removed from the item. The item itself is prepared in place.</p>
     *
     * @param item    patch list item, updated in place
     * @param metaMap item model used to resolve the key property models
     * @return the same item instance
     */
    @Override
    public Object prepareListItem(Map item, DslObject metaMap) {
        Map keys = (Map) item.get("_keys");
        if (keys != null && !keys.isEmpty()) {
            for (Object entryObject : keys.entrySet()) {
                Map.Entry entry = (Map.Entry) entryObject;
                DslModelItem keyProp = metaMap.selectOne(entry.getKey().toString());
                item.put(entry.getKey(), ModelUtils.convertByProperty(keyProp, entry.getValue(), null));
            }
            item.remove("_keys");
        }
        return item;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The identity is resolved through {@link MergeObjectTraverse#getItemId(Map, DslObject)}.</p>
     *
     * @param prepared prepared patch item
     * @param metaMap  item model carrying the id properties
     * @return the prepared item's identity
     */
    @Override
    public Object itemId(Object prepared, DslObject metaMap) {
        return owner.getItemId((Map) prepared, metaMap);
    }

    /**
     * {@inheritDoc}
     *
     * <p>When the raw item's {@code _delete} marker is the boolean {@code true}, the matched target
     * item is removed. Any other marker value (including a truthy non-boolean such as
     * {@code "yes"}) falls through to the recursive merge under the {@code [index]} path segment.</p>
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    @Override
    public void onMatchedItem(MergeWalker walker, ListExt<MapExt> list, Object toItem, Object prepared, Map item, DslObject metaMap, int index) {
        if (Boolean.TRUE.equals(item.get("_delete"))) {
            list.remove(toItem);
        } else {
            walker.recursiveApply(item, toItem, metaMap, "[" + index + "]");
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>An item with a truthy {@code _delete} marker is rejected because there is no target item to
     * delete; otherwise the item is appended to the target list.</p>
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    @Override
    public void onUnmatchedItem(MergeWalker walker, ListExt<MapExt> list, Object prepared, Map item, DslObject metaMap, int index) {
        Assert assertion = Assert.isTrue(!MapUtils.isTruthy(item.get("_delete")));
        if (assertion != null) {
            assertion.message("Deleted id not found: %s on entity: %s on path: %s[%d]\""
                    .formatted(owner.getItemId(item, metaMap), owner.getEntityId(), String.join(".", owner.getStack()), index));
        }
        list.addMap(item);
    }

    /**
     * {@inheritDoc}
     *
     * <p>A simple-type array or an unmodelled list property replaces the target list content in
     * place.</p>
     */
    @Override
    public boolean replaceSimpleList() {
        return true;
    }
}
