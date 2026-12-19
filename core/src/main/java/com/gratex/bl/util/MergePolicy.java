// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;

import java.util.Map;

/**
 * Strategy controlling how {@link MergeWalker} applies a patch tree onto an entity tree.
 *
 * <p>The walker itself is model agnostic and delegates every policy-specific decision (path
 * tracking, JSON handling, null removal, missing value conversion, list construction, model
 * resolution and list item matching) to this interface. Two implementations exist:
 * {@link ObjectMergePolicy} for regular entity merges and {@link CacheMergePolicy} for refreshing
 * cached entities.</p>
 *
 * <p>Both implementations hold no mutable state of their own beyond their owning traverse; the
 * mutable traversal state stays in the walker and its owner. The walker calls the policy for every
 * property, so implementations must be fast and must not mutate the traversal stack. The only
 * exception is {@link #assign(Map, String, Object, Object)}, which may temporarily push the current
 * key to evaluate {@link #pathCovered()}.</p>
 */
public interface MergePolicy {

    /**
     * Root path pushed on the traversal stack before the first (root) value is merged.
     *
     * @return initial path, or {@code null} when no root path is used
     */
    String rootPath();

    /**
     * Controls whether a {@code null} path is pushed on the traversal stack.
     *
     * <p>When {@code false}, a recursive call with a {@code null} path (for example the recursive
     * merge of a matched list item) leaves the stack untouched.</p>
     *
     * @return {@code true} when a {@code null} path still has to be pushed
     */
    boolean addPathWhenNull();

    /**
     * Controls how the walker cleans the stack when the patch value is a scalar and therefore
     * cannot be merged recursively.
     *
     * @return {@code true} when the path pushed for the scalar value has to be removed before the
     * walker returns
     */
    boolean popOnFallThrough();

    /**
     * Decides whether the property is stored as an opaque JSON tree and must not be traversed.
     *
     * @param meta model item of the patched property, may be {@code null}
     * @return {@code true} when the value is stored as an opaque JSON tree
     */
    boolean isJson(DslModelItem meta);

    /**
     * Controls the handling of {@code null} patch values.
     *
     * @return {@code true} when {@code null} patch values remove the target property
     */
    boolean removeNullValues();

    /**
     * Controls whether {@code _keys} markers are stripped from a value that is missing in the
     * target.
     *
     * @return {@code true} when {@code _keys} markers are removed before the value is assigned
     */
    boolean removeKeysFromMissingValue();

    /**
     * Controls whether missing modelled objects and lists are created from the patch instead of
     * being assigned as raw maps or lists.
     *
     * <p>The walker only converts when the target itself is a modelled map, the property has a
     * model and (for lists) the array model is not a simple-type array.</p>
     *
     * @return {@code true} when missing modelled values are converted to {@link MapExt} /
     * {@link ListExt} children
     */
    boolean convertMissingValues();

    /**
     * Assigns one patch value to the target map.
     *
     * <p>The value can be a scalar, an opaque JSON tree, or a raw map/list that was not converted to
     * a modelled child. The policy decides whether the assignment actually happens; for example, a
     * cache refresh policy only fills values that are still missing in the target.</p>
     *
     * @param to      target map
     * @param key     property name
     * @param value   patch value
     * @param current current target value, may be {@code null}
     */
    void assign(Map to, String key, Object value, Object current);

    /**
     * Checks whether the current traversal path is excluded from the merge.
     *
     * @return {@code true} when the current stack path is covered by a projection
     */
    boolean pathCovered();

    /**
     * Builds the error message used when the patch contains a map but the target value is not a
     * map.
     *
     * @param path current traversal path
     * @return message used when the patch contains a map but the target does not
     */
    String mapMismatchMessage(String path);

    /**
     * Resolves the object model to use for a map patch.
     *
     * <p>A one-of model is resolved to the arm selected by the patch value; other models are
     * converted with {@link DslModelItem#asObject()}. When {@code meta} is {@code null} the result is
     * {@code null}.</p>
     *
     * @param meta    model item, may be {@code null}
     * @param fromMap patch map
     * @param path    current traversal path
     * @return resolved object model, may be {@code null}
     */
    DslObject resolveMapModel(DslModelItem meta, Map fromMap, String path);

    /**
     * Creates the list the patch list is merged into when the target is not a {@link ListExt}.
     *
     * @param from      patch list
     * @param metaArray array model of the patched property
     * @return list to merge into, or {@code null} when one cannot be created
     */
    ListExt<MapExt> newTargetList(Object from, DslArray metaArray);

    /**
     * Resolves the item model to use for one list item.
     *
     * <p>A one-of item model is resolved to the arm selected by the item value; other models are
     * converted with {@link DslModelItem#asObject()}.</p>
     *
     * @param items item model of the array
     * @param item  patch list item
     * @param path  current traversal path
     * @param index item index
     * @return resolved object model
     */
    DslObject resolveListItemModel(DslModelItem items, Map item, String path, int index);

    /**
     * Prepares a patch list item before it is matched against the target items.
     *
     * <p>Implementations may convert marker data (such as {@code _keys}) into real property values
     * or wrap the raw map in a modelled {@link MapExt}.</p>
     *
     * @param item    patch list item
     * @param metaMap item model
     * @return prepared item
     */
    Object prepareListItem(Map item, DslObject metaMap);

    /**
     * Resolves the identity used to match a prepared patch item against the target items.
     *
     * @param prepared prepared patch item
     * @param metaMap  item model
     * @return item identity used for matching
     */
    Object itemId(Object prepared, DslObject metaMap);

    /**
     * Handles a patch item that matched a target item by its identity.
     *
     * <p>Typical implementations merge the patch item into the matched target item or remove the
     * target item when a delete marker is present.</p>
     *
     * <p>The parameter list mirrors the original Groovy callback signature; it is intentionally
     * kept flat instead of introducing a parameter object.</p>
     *
     * @param walker   walker that performs the recursive merge
     * @param list     target list containing the matched item
     * @param toItem   matched target item
     * @param prepared prepared patch item
     * @param item     raw patch item
     * @param metaMap  item model
     * @param index    index of the patch item in the patch list
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    void onMatchedItem(MergeWalker walker, ListExt<MapExt> list, Object toItem, Object prepared, Map item, DslObject metaMap, int index);

    /**
     * Handles a patch item that has no matching target item.
     *
     * <p>Typical implementations add the item to the target list, or reject it when it carries a
     * delete marker.</p>
     *
     * <p>The parameter list mirrors the original Groovy callback signature; it is intentionally
     * kept flat instead of introducing a parameter object.</p>
     *
     * @param walker   walker that performs the recursive merge
     * @param list     target list
     * @param prepared prepared patch item
     * @param item     raw patch item
     * @param metaMap  item model
     * @param index    index of the patch item in the patch list
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    void onUnmatchedItem(MergeWalker walker, ListExt<MapExt> list, Object prepared, Map item, DslObject metaMap, int index);

    /**
     * Controls the handling of a patch list that is not a complex (modelled object) array, i.e. a
     * simple-type array or an unmodelled list property.
     *
     * @return {@code true} when such a list patch replaces the target content in place
     */
    boolean replaceSimpleList();
}
