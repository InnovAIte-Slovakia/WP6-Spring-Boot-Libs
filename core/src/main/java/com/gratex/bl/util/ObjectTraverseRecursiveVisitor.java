// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.context.CoreRuleContext;
import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import lombok.experimental.UtilityClass;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Applies the recursive descent of {@link ObjectTraverse}.
 *
 * <p>The visitor keeps the original traversal order and the established context behavior,
 * including the skipped {@code ctx.pop()} when an empty array item is removed under
 * {@code removeNull}.</p>
 */
@UtilityClass
class ObjectTraverseRecursiveVisitor {

    /**
     * Applies the recursive descent to a map or list value.
     *
     * <p>When {@code ruleType} is configured and the model node does not declare a rule of that
     * type, traversal stops immediately. Maps are resolved to their object model before their
     * properties are visited; lists are iterated item by item.</p>
     *
     * @param owner traverse that owns the configuration and helpers
     * @param ctx   current rule context
     * @param rec   value to traverse
     * @param node  model node for the value
     */
    static void apply(ObjectTraverse owner, CoreRuleContext ctx, Object rec, DslModelItem node) {
        if (owner.getRuleType() != null && (node == null || !node.containsRule(owner.getRuleType()))) {
            return;
        }

        if (rec instanceof Map) {
            applyMap(owner, ctx, (Map) rec, node);
        } else if (rec instanceof List) {
            applyList(owner, ctx, (List) rec, node);
        }
    }

    /**
     * Resolves the object model for a map and applies the property traversal step.
     *
     * @param owner traverse that owns the configuration and helpers
     * @param ctx   current rule context
     * @param map   map value to traverse
     * @param node  model node for the map
     */
    private static void applyMap(ObjectTraverse owner, CoreRuleContext ctx, Map map, DslModelItem node) {
        DslObject nodeObj = owner.resolveModel(ctx, map, node);
        if (nodeObj != null) {
            owner.applyProperties(ctx, map, nodeObj);
        }
    }

    /**
     * Iterates a list value and visits each item in order.
     *
     * <p>Items that become empty under {@code removeNull} are removed without popping their context
     * frame, preserving the original traversal quirk.</p>
     *
     * @param owner traverse that owns the configuration and helpers
     * @param ctx   current rule context
     * @param col   list value to traverse
     * @param node  model node for the list
     */
    private static void applyList(ObjectTraverse owner, CoreRuleContext ctx, List col, DslModelItem node) {
        DslArray nodeArray = owner.asArray(node, ctx);
        DslModelItem mapNode = null;
        boolean isExtArray = false;
        if (nodeArray != null) {
            mapNode = nodeArray.getItems();
            isExtArray = !nodeArray.isSimpleTypeArray();
        }

        Object originalCollection = ctx.getOriginalValue();
        int i = 0;
        while (i < col.size()) {
            if (visitItem(owner, ctx, col, i, originalCollection, mapNode, isExtArray)) {
                col.remove(i);
            } else {
                ctx.pop();
                i++;
            }
        }
    }

    /**
     * Visits one list item.
     *
     * <p>Resolves the item model for extended arrays, looks up the original item by id when both
     * the current item and the original collection are extended types, pushes the item context,
     * evaluates the pre-order closure, traverses children and evaluates the post-order closure.</p>
     *
     * @param owner              traverse that owns the configuration and helpers
     * @param ctx                current rule context
     * @param col                list containing the item
     * @param i                  item index
     * @param originalCollection original value of the list; may be {@code null}
     * @param mapNode            item model from the array definition; may be {@code null}
     * @param isExtArray         whether the array holds modeled objects
     * @return {@code true} when the item became empty and must be removed
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static boolean visitItem(ObjectTraverse owner,
                                     CoreRuleContext ctx,
                                     List col,
                                     int i,
                                     Object originalCollection,
                                     DslModelItem mapNode,
                                     boolean isExtArray) {
        Object v = col.get(i);
        DslObject nodeObject = null;
        Object orig = null;
        Map map = null;
        if (isExtArray) {
            map = (Map) v;
            nodeObject = owner.resolveModel(ctx, map, mapNode);
            if (v instanceof MapExt && originalCollection instanceof ListExt) {
                orig = ((ListExt) originalCollection).lookupId(((MapExt) v).getItemId());
            }
        }

        DslModelItem itemNode = isExtArray ? nodeObject : mapNode;
        ctx.push(v, orig, itemNode, "[" + i + "]");

        if (owner.isPreOrderClosureEval()) {
            applyItemClosure(owner, ctx, col, i);
        }

        if (visitChildren(owner, ctx, v, itemNode, isExtArray, map)) {
            return true;
        }

        if (!owner.isPreOrderClosureEval()) {
            applyItemClosure(owner, ctx, col, i);
        }

        return false;
    }

    /**
     * Recursively traverses the children of one list item.
     *
     * <p>Extended arrays delegate to the item map with the resolved object model. Other list items
     * are traversed when they hold a nested collection. The method reports whether the item became
     * empty and should be removed under {@code removeNull}.</p>
     *
     * @param owner      traverse that owns the configuration and helpers
     * @param ctx        current rule context
     * @param v          item value whose children are traversed
     * @param node       model node for the item
     * @param isExtArray whether the array holds modeled objects
     * @param map        item map for extended arrays; may be {@code null}
     * @return {@code true} when the item is empty and {@code removeNull} is enabled
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    private static boolean visitChildren(ObjectTraverse owner,
                                         CoreRuleContext ctx,
                                         Object v,
                                         DslModelItem node,
                                         boolean isExtArray,
                                         Map map) {
        if (isExtArray) {
            owner.recursiveApply(ctx, v, node);
            return owner.isRemoveNull() && map.isEmpty();
        }
        if (v instanceof Collection) {
            owner.recursiveApply(ctx, v, node);
            return owner.isRemoveNull() && ((Collection) v).isEmpty();
        }
        return false;
    }

    /**
     * Evaluates the closure for one list item and replaces the item when the result is non-null.
     *
     * @param owner traverse that owns the closure
     * @param ctx   current rule context
     * @param col   list containing the item
     * @param i     item index
     */
    private static void applyItemClosure(ObjectTraverse owner, CoreRuleContext ctx, List col, int i) {
        Object cv = applyClosure(owner, ctx);
        if (cv != null) {
            col.set(i, cv);
        }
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
}
