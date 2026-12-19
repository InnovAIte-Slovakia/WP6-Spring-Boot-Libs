// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.context.CoreRuleContext;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.interfaces.RuleContext;
import lombok.experimental.UtilityClass;

import java.util.*;
import java.util.function.Function;

/**
 * Applies one traversal step to the properties of a single map node.
 *
 * <p>This visitor preserves the traversal contract of {@link ObjectTraverse}: the same push/pop
 * sequence, pre-/post-order closure evaluation, one-of double evaluation, removal markers and
 * {@code removeNull} save/restore.</p>
 */
@UtilityClass
class ObjectTraversePropertyVisitor {

    /**
     * Applies the property traversal step to one map node.
     *
     * <p>Captures and restores the owner's {@code removeNull} flag around the traversal, snapshots
     * the keys before iterating, and writes all collected replacements/removals back after the
     * loop so the visited map is not modified while iterating.</p>
     *
     * @param owner traverse that owns the configuration and helpers
     * @param ctx   current rule context
     * @param rec   map node being traversed
     * @param node  model node for the map; may be {@code null}
     */
    static void applyProperties(ObjectTraverse owner, CoreRuleContext ctx, Map rec, DslObject node) {
        Map<String, DslModelItem> props = null;
        Object original = ctx.getOriginalValue();
        boolean oldRemoveNull = owner.isRemoveNull();

        if (node != null) {
            props = node.getObjectProperties();
            if (node.isSaveNullValues()) {
                owner.setRemoveNull(false);
            }
        }

        Map originalMap = original instanceof Map ? (Map) original : null;
        Map modified = new LinkedHashMap();
        List keys = new ArrayList(rec.keySet());
        for (Object key : keys) {
            visitProperty(owner, ctx, rec, node, props, originalMap, modified, (String) key);
        }

        applyModified(rec, modified);
        owner.setRemoveNull(oldRemoveNull);
    }

    /**
     * Visits one property of a map node.
     *
     * <p>Null values are removed immediately when {@code removeNull} is enabled. Otherwise, the
     * property model is resolved, the value is converted, and a context frame is pushed. When
     * {@code removeByModel} removes the property, closure evaluation and child traversal are
     * skipped; the frame is always popped before returning.</p>
     *
     * @param owner       traverse that owns the configuration and helpers
     * @param ctx         current rule context
     * @param rec         map node being traversed
     * @param node        model node for the map; may be {@code null}
     * @param props       modeled properties of the node; may be {@code null}
     * @param originalMap original value map; may be {@code null}
     * @param modified    collector of replacements and removals
     * @param key         property key
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static void visitProperty(ObjectTraverse owner,
                                      CoreRuleContext ctx,
                                      Map rec,
                                      DslObject node,
                                      Map<String, DslModelItem> props,
                                      Map originalMap,
                                      Map modified,
                                      String key) {
        Object v = rec.get(key);
        if (v == null && owner.isRemoveNull()) {
            modified.put(key, null);
            return;
        }

        DslModelItem prop = resolveProperty(node, props, key);
        boolean additionalProperties = isAdditionalProperty(node, prop);
        Object orig = originalMap == null ? null : originalMap.get(key);
        if (prop != null) {
            v = owner.lazyConvertValue(rec, prop, v);
        }

        ctx.push(v, orig, prop, key);

        boolean setNull = isRemovedByModel(owner, prop, additionalProperties);
        if (!setNull) {
            setNull = visitValue(owner, ctx, prop, v, orig, key, modified);
        }
        if (setNull) {
            modified.put(key, null);
        }

        ctx.pop();
    }

    /**
     * Resolves the model item for a property key.
     *
     * <p>A modeled property is returned as-is. When the key is not modeled and the node is
     * present, the node's additional-properties item is returned (which may itself be
     * {@code null}).</p>
     *
     * @param node  model node for the map; may be {@code null}
     * @param props modeled properties of the node; may be {@code null}
     * @param key   property key
     * @return the resolved property model, or {@code null}
     */
    private static DslModelItem resolveProperty(DslObject node,
                                                Map<String, DslModelItem> props,
                                                String key) {
        DslModelItem prop = props == null ? null : props.get(key);
        if (prop == null && node != null) {
            return node.getAdditionalProperties();
        }
        return prop;
    }

    /**
     * Returns whether the property should be treated as an additional (unmodeled) property.
     *
     * <p>A missing node means every property is additional. A resolved property is not additional;
     * otherwise the property is additional when the node accepts any additional properties or
     * declares an additional-properties model.</p>
     *
     * <p>The caller currently passes the already-resolved property. The result is only consumed
     * when that property is {@code null}, so the resolved fallback case remains behaviorally
     * irrelevant.</p>
     *
     * @param node model node for the map; may be {@code null}
     * @param prop resolved property model; may be {@code null}
     * @return {@code true} when the property is an additional property
     */
    private static boolean isAdditionalProperty(DslObject node, DslModelItem prop) {
        if (node == null) {
            return true;
        }
        if (prop != null) {
            return false;
        }
        return node.isAdditionalPropertiesAny() || node.getAdditionalProperties() != null;
    }

    /**
     * Returns whether {@code removeByModel} should drop the property.
     *
     * <p>A property is removed when it is unmodeled and not an additional property, or when its
     * model item is marked internal.</p>
     *
     * @param owner                traverse that owns the {@code removeByModel} flag
     * @param prop                 resolved property model; may be {@code null}
     * @param additionalProperties whether the property is an additional property
     * @return {@code true} when the property should be removed
     */
    private static boolean isRemovedByModel(ObjectTraverse owner,
                                            DslModelItem prop,
                                            boolean additionalProperties) {
        if (!owner.isRemoveByModel()) {
            return false;
        }
        return (prop == null && !additionalProperties) || (prop != null && prop.isInternal());
    }

    /**
     * Evaluates closures and child traversal for a single property value.
     *
     * <p>In pre-order mode the closure runs first and a recorded non-{@code REMOVE} result replaces
     * the value used for child traversal. Children are then traversed, and in post-order mode the
     * closure runs only when the children did not mark the property for removal.</p>
     *
     * @param owner    traverse that owns the configuration and helpers
     * @param ctx      current rule context
     * @param prop     property model; may be {@code null}
     * @param value    property value
     * @param orig     original property value; may be {@code null}
     * @param key      property key
     * @param modified collector of replacements and removals
     * @return {@code true} when the property should be set to {@code null}
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static boolean visitValue(ObjectTraverse owner,
                                      CoreRuleContext ctx,
                                      DslModelItem prop,
                                      Object value,
                                      Object orig,
                                      String key,
                                      Map modified) {
        Object v = value;
        if (owner.isPreOrderClosureEval()) {
            Object cv = evalClosure(owner, ctx, prop, v, orig, key, modified, true);
            if (cv != null) {
                v = cv;
            }
        }

        boolean setNull = visitChildren(owner, ctx, prop, v);
        if (!setNull && !owner.isPreOrderClosureEval()) {
            evalClosure(owner, ctx, prop, v, orig, key, modified, false);
        }
        return setNull;
    }

    /**
     * Recursively traverses map and collection values.
     *
     * <p>Reference properties are left expanded in RQL mode and are not traversed. The method
     * reports whether the value became empty and should be removed under {@code removeNull}.</p>
     *
     * @param owner traverse that owns the configuration and helpers
     * @param ctx   current rule context
     * @param prop  property model; may be {@code null}
     * @param v     value whose children are traversed
     * @return {@code true} when the value is empty and {@code removeNull} is enabled
     */
    private static boolean visitChildren(ObjectTraverse owner,
                                         CoreRuleContext ctx,
                                         DslModelItem prop,
                                         Object v) {
        if (v instanceof Map) {
            if (owner.isRqlMode() && prop instanceof DslProperty && ((DslProperty) prop).getRef() != null) {
                return false;
            }
            owner.recursiveApply(ctx, v, prop);
            return owner.isRemoveNull() && ((Map) v).isEmpty();
        }
        if (v instanceof Collection) {
            owner.recursiveApply(ctx, v, prop);
            return owner.isRemoveNull() && ((Collection) v).isEmpty();
        }
        return false;
    }

    /**
     * Evaluates the configured closure for a property value.
     *
     * <p>For a {@link DslOneOf} the closure runs twice: once against the resolved one-of model and
     * once against the property model. The first result is recorded, and a
     * {@link ObjectTraverse.ReturnValue#REMOVE} result stops further evaluation for that value. In
     * pre-order mode a recorded, non-{@code REMOVE} result is returned so the caller can replace
     * the value used for child traversal.</p>
     *
     * @param owner    traverse that owns the closure
     * @param ctx      current rule context
     * @param prop     property model; may be {@code null}
     * @param v        property value
     * @param orig     original property value; may be {@code null}
     * @param key      property key
     * @param modified collector of replacements and removals
     * @param preOrder whether pre-order evaluation is active
     * @return the replacement value in pre-order mode, otherwise {@code null}
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static Object evalClosure(ObjectTraverse owner,
                                      CoreRuleContext ctx,
                                      DslModelItem prop,
                                      Object v,
                                      Object orig,
                                      String key,
                                      Map modified,
                                      boolean preOrder) {
        boolean removed = false;
        if (prop instanceof DslOneOf) {
            DslObject nodeObj = owner.resolveModel(ctx, (Map) v, prop);
            if (nodeObj != null) {
                ctx.pop();
                ctx.push(v, orig, nodeObj, key);
                Object cv = applyClosure(owner, ctx);
                recordClosureResult(modified, key, cv);
                removed = ObjectTraverse.ReturnValue.REMOVE == cv;
                ctx.pop();
                ctx.push(v, orig, prop, key);
            }
        }

        if (removed) {
            return null;
        }

        Object cv = applyClosure(owner, ctx);
        boolean recorded = recordClosureResult(modified, key, cv);
        return preOrder && recorded && cv != ObjectTraverse.ReturnValue.REMOVE ? cv : null;
    }

    /**
     * Evaluates the owner's closure, tolerating a missing closure.
     *
     * @param owner traverse that owns the closure
     * @param ctx   current rule context
     * @return the closure result, or {@code null} when no closure is configured
     */
    private static Object applyClosure(ObjectTraverse owner, CoreRuleContext ctx) {
        Function<RuleContext, Object> closure = owner.getClosure();
        return closure != null ? closure.apply(ctx) : null;
    }

    /**
     * Records a closure result in the modified map when it is non-empty.
     *
     * <p>{@link ObjectTraverse.ReturnValue#REMOVE} is recorded as a {@code null} value, which the
     * final apply step turns into a removal.</p>
     *
     * @param modified collector of replacements and removals
     * @param key      property key
     * @param cv       closure result; may be {@code null}
     * @return {@code true} when a result was recorded
     */
    private static boolean recordClosureResult(Map modified, String key, Object cv) {
        if (MapUtils.isNullOrEmpty(cv)) {
            return false;
        }
        modified.put(key, ObjectTraverse.ReturnValue.REMOVE == cv ? null : cv);
        return true;
    }

    /**
     * Writes collected replacements and removals back into the traversed map.
     *
     * @param rec      map to update
     * @param modified collector of replacements and removals
     */
    private static void applyModified(Map rec, Map modified) {
        for (Object entryObj : modified.entrySet()) {
            Map.Entry entry = (Map.Entry) entryObj;
            Object v = entry.getValue();
            if (v != null) {
                rec.put(entry.getKey(), v);
            } else {
                rec.remove(entry.getKey());
            }
        }
    }
}
