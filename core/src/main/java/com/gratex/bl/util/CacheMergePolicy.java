// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import lombok.RequiredArgsConstructor;

import java.util.Map;

/**
 * Merge policy used when refreshing an entity that is already cached.
 *
 * <p>The patch is treated as a fresh read of the entity: only values that are missing in the cache
 * are filled in, existing values are never overwritten. Paths listed in the owner's
 * {@link MergeCacheObjectTraverse} projection are skipped entirely. Complex lists
 * are merged by item id; unmatched patch items are ignored and the cached list is never extended or
 * shrunk.</p>
 *
 * <p>Existing simple-type lists and {@code null} patch values are never refreshed: the cache keeps
 * whatever it already contains. A simple-type list that is missing in the cache is still copied raw
 * as a whole.</p>
 */
@RequiredArgsConstructor
public final class CacheMergePolicy implements MergePolicy {

    /**
     * Traverse that supplies the projection and the traversal stack.
     */
    private final MergeCacheObjectTraverse owner;

    /**
     * {@inheritDoc}
     *
     * <p>No root path is pushed, so only actual property keys appear on the traversal stack.</p>
     */
    @Override
    public String rootPath() {
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Recursive list item merges therefore leave the parent path on the stack.</p>
     */
    @Override
    public boolean addPathWhenNull() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Scalar patch values pop their path so the stack stays balanced after every property.</p>
     */
    @Override
    public boolean popOnFallThrough() {
        return true;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The cache policy never treats a property as opaque JSON.</p>
     */
    @Override
    public boolean isJson(DslModelItem meta) {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A {@code null} patch value never removes a cached value.</p>
     */
    @Override
    public boolean removeNullValues() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Raw values that are missing in the cache are stored as they are.</p>
     */
    @Override
    public boolean removeKeysFromMissingValue() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Missing values are copied raw instead of being converted to modelled children.</p>
     */
    @Override
    public boolean convertMissingValues() {
        return false;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The key is temporarily pushed on the stack so {@link #pathCovered()} can be evaluated for
     * the property path; the value is assigned only when the path is not projected and the current
     * value is {@code null}.</p>
     */
    @Override
    public void assign(Map to, String key, Object value, Object current) {
        owner.getStack().add(key);
        if (!owner.pathCovered() && current == null) {
            to.put(key, value);
        }
        owner.getStack().removeLast();
    }

    /**
     * {@inheritDoc}
     *
     * <p>Delegates to {@link MergeCacheObjectTraverse#pathCovered()} so the owner's projection and
     * stack remain the single source of truth.</p>
     */
    @Override
    public boolean pathCovered() {
        return owner.pathCovered();
    }

    /**
     * {@inheritDoc}
     *
     * @param path current traversal path
     * @return message naming the path whose patch map has no map in the cache
     */
    @Override
    public String mapMismatchMessage(String path) {
        return "Recursive merge cache error. Expected map in target object for path in patch : " + path;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A one-of model is resolved by the patch value; a missing one-of arm is rejected. When
     * {@code meta} is {@code null} the result is {@code null}, so the existing raw map is used as the
     * merge target.</p>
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
                assertion.message("OneOf type not found on path: " + path);
            }
            return metaMap;
        }
        return meta == null ? null : meta.asObject();
    }

    /**
     * {@inheritDoc}
     *
     * <p>An empty list is created only when the patch itself is a {@link ListExt}; otherwise the
     * caller keeps using the existing target list.</p>
     *
     * @param from      patch list
     * @param metaArray array model of the patched property
     * @return a new empty list, or {@code null} when the patch is not a {@link ListExt}
     */
    @Override
    public ListExt<MapExt> newTargetList(Object from, DslArray metaArray) {
        if (from instanceof ListExt) {
            return new ListExt<MapExt>(metaArray);
        }
        return null;
    }

    /**
     * {@inheritDoc}
     *
     * <p>A one-of item model is resolved by the item value; a missing one-of arm is rejected.</p>
     *
     * @param items item model of the array
     * @param item  patch list item used to select a one-of arm
     * @param path  current traversal path used in the error message
     * @param index item index (not used by this policy)
     * @return resolved object model
     */
    @Override
    public DslObject resolveListItemModel(DslModelItem items, Map item, String path, int index) {
        if (items instanceof DslOneOf) {
            DslObject metaMap = ((DslOneOf) items).findType(item);
            Assert assertion = Assert.notNull(metaMap);
            if (assertion != null) {
                assertion.message("OneOf type not found for path: " + path);
            }
            return metaMap;
        }
        return items.asObject();
    }

    /**
     * {@inheritDoc}
     *
     * <p>An already modelled item is reused; a raw map is wrapped in a {@link MapExt} bound to the
     * item model.</p>
     *
     * @param item    patch list item
     * @param metaMap item model used for the wrapped map
     * @return the existing {@link MapExt} or a newly created one
     */
    @Override
    public Object prepareListItem(Map item, DslObject metaMap) {
        return item instanceof MapExt ? item : MapExt.create(metaMap, item);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The prepared item must be a {@link MapExt}; its own item id is used for matching.</p>
     *
     * @param prepared prepared patch item
     * @param metaMap  item model (not used by this policy)
     * @return the prepared item's item id
     */
    @Override
    public Object itemId(Object prepared, DslObject metaMap) {
        return ((MapExt) prepared).getItemId();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The patch item is merged into the cached item with a {@code null} path, so only missing
     * values are filled and the stack is not extended.</p>
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    @Override
    public void onMatchedItem(MergeWalker walker, ListExt<MapExt> list, Object toItem, Object prepared, Map item, DslObject metaMap, int index) {
        walker.recursiveApply(prepared, toItem, metaMap, null);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Unmatched patch items are ignored: a cache refresh never adds new list items.</p>
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    @Override
    public void onUnmatchedItem(MergeWalker walker, ListExt<MapExt> list, Object prepared, Map item, DslObject metaMap, int index) {
    }

    /**
     * {@inheritDoc}
     *
     * <p>Present simple-type lists in the cache are never refreshed.</p>
     */
    @Override
    public boolean replaceSimpleList() {
        return false;
    }
}
