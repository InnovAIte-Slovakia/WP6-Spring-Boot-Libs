// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.object.MapExt;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Applies a patch tree onto a modelled entity in place.
 *
 * <p>Scalar values are added, overwritten or removed, missing objects and lists are created from
 * the patch, complex lists are reconciled by item id and one-of subtypes are resolved per value.
 * See {@link ObjectMergePolicy} for the exact policy. The root entity is always a {@link MapExt}
 * and is mutated in place; the returned value is the same instance passed to
 * {@link #apply(MapExt, Map)}.</p>
 *
 * <p>The traverse is mutable and not thread-safe: the stack is shared with the internal
 * {@link MergeWalker} and changes while the merge runs.</p>
 */
@Getter
@Setter
public class MergeObjectTraverse {

    /**
     * Entity model used to resolve property models, one-of arms and the models of created children.
     */
    private DslObject model;
    /**
     * Entity id used in error messages. Falls back to {@code "undefined"} when the supplied value is
     * falsy under Groovy truth semantics.
     */
    private Object entityId;
    /**
     * Current traversal path, shared with the internal walker.
     */
    private List<String> stack = new ArrayList<>();
    /**
     * Walker performing the actual recursive merge; it uses an {@link ObjectMergePolicy} bound to
     * this traverse.
     */
    private final MergeWalker walker;

    /**
     * Creates a merger without an entity id.
     *
     * @param model entity model
     */
    public MergeObjectTraverse(DslObject model) {
        this(model, null);
    }

    /**
     * Creates a merger for one entity.
     *
     * <p>A falsy entity id (Groovy truth semantics) is replaced with {@code "undefined"} so error
     * messages always contain a value.</p>
     *
     * @param model    entity model
     * @param entityId entity id used in error messages, may be {@code null}
     */
    public MergeObjectTraverse(DslObject model, Object entityId) {
        this.model = model;
        this.entityId = MapUtils.isTruthy(entityId) ? entityId : "undefined";
        this.walker = new MergeWalker(model, stack, new ObjectMergePolicy(this));
    }

    /**
     * Merges the patch into the entity.
     *
     * <p>Convenience factory creating a short-lived traverse around this merge.</p>
     *
     * @param entity   target entity, updated in place
     * @param patch    patch tree
     * @param model    entity model
     * @param entityId entity id used in error messages
     * @return merged entity
     */
    public static MapExt merge(MapExt entity, Map patch, DslObject model, Object entityId) {
        MergeObjectTraverse merger = new MergeObjectTraverse(model, entityId);
        return merger.apply(entity, patch);
    }

    /**
     * Merges the patch into the entity without an entity id.
     *
     * @param entity target entity, updated in place
     * @param patch  patch tree
     * @param model  entity model
     * @return merged entity
     */
    public static MapExt merge(MapExt entity, Map patch, DslObject model) {
        return merge(entity, patch, model, null);
    }

    /**
     * Applies all changes from the patch to the entity.
     *
     * @param entity target entity, updated in place
     * @param patch  patch tree containing only changed properties
     * @return merged entity
     */
    public MapExt apply(MapExt entity, Map patch) {
        return (MapExt) walker.apply(entity, patch);
    }

    /**
     * Removes all {@code _keys} markers from maps nested in the given value.
     *
     * @param val list or map to clean, anything else is ignored
     */
    public void removeKeys(Object val) {
        walker.removeKeys(val);
    }

    /**
     * Delegates the property merge to the internal walker.
     *
     * <p>Kept as a public hook so callers and tests can drive one merge step directly.</p>
     *
     * @param from patch map
     * @param to   target map, updated in place
     * @param meta object model of the target, may be {@code null}
     */
    public void applyProperties(Map from, Map to, DslObject meta) {
        walker.applyProperties(from, to, meta);
    }

    /**
     * Resolves the identity of one map row.
     *
     * @param from map whose identity is resolved
     * @param meta object model carrying the id properties, must not be {@code null}
     * @return id value, composite key map, or {@code null} when the model declares no id
     */
    public Object getItemId(Map from, DslObject meta) {
        return walker.getItemId(from, meta);
    }

    /**
     * Delegates one recursive merge step to the internal walker.
     *
     * <p>Kept as a public hook so callers and tests can drive one merge step directly.</p>
     *
     * @param from patch value
     * @param to   target value
     * @param meta model item of the property, may be {@code null}
     * @param path current property path
     * @return merged target value, or {@code null} when the value is not handled recursively
     */
    public Object recursiveApply(Object from, Object to, DslModelItem meta, String path) {
        return walker.recursiveApply(from, to, meta, path);
    }
}
