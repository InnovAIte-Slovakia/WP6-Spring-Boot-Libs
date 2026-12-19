// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.mongo.mapper;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.context.CoreRuleContext;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.util.ObjectTraverse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Mongo-specific {@link ObjectTraverse} that prepares entity data for generic reads.
 *
 * <p>It materializes missing object properties so the traversal can visit them (removing them
 * again when they stay empty) and uses a pre-order closure to lazily load nested sub-collections
 * into their nearest sub-collection parent.</p>
 */
public class DbGenericLazyLoader extends ObjectTraverse {

    /**
     * Returns the effective limit for array or map items.
     *
     * <p>Non-zero values, including negative ones, are returned unchanged; {@code 0} falls back to
     * {@link ApplicationEnvironment#getLimitMaxItems()}.</p>
     *
     * @param maxItems configured limit; {@code 0} means "use the application default"
     * @return the configured limit or the application default
     */
    public static Integer getMaxItemsLimit(int maxItems) {
        if (maxItems != 0) {
            return maxItems;
        }
        return ApplicationEnvironment.getLimitMaxItems();
    }

    /**
     * Materializes missing object properties before the standard traversal and removes the ones
     * that remain empty afterward.
     *
     * <p>Only keys added by this method are removed. An empty object that already exists in
     * {@code rec} is left untouched, and pre-existing non-empty objects are preserved.</p>
     *
     * @param ctx  current rule context
     * @param rec  entity being traversed
     * @param node model node for {@code rec}; may be {@code null}
     */
    @Override
    public void applyProperties(CoreRuleContext ctx, Map rec, DslObject node) {
        List<String> addKeys = new ArrayList<>();
        if (rec instanceof MapExt && node != null && node.getObjectProperties() != null) {
            for (var entry : node.getObjectProperties().entrySet()) {
                DslModelItem nodeItem = entry.getValue();
                if (nodeItem instanceof DslObject && !rec.containsKey(entry.getKey())) { // test empty object
                    ((MapExt) rec).makeMap(entry.getKey()); // create empty object
                    addKeys.add(entry.getKey());
                }
            }
        }

        super.applyProperties(ctx, rec, node);

        for (String key : addKeys) {
            MapExt map = (MapExt) rec.get(key);
            if (map.isEmpty()) {
                rec.remove(key);
            }
        }
    }

    /**
     * Creates a loader for the given model and installs the pre-order lazy-loading closure.
     *
     * @param model root DSL model
     */
    public DbGenericLazyLoader(DslObject model) {
        super(model);
        setPreOrderClosureEval(true);
        closure(ctx -> {
            lazyLoadSubCollections(ctx);
            // return null if value was not modified
            return null;
        });
    }

    /**
     * Lazily loads sub-collections of the current value when it is an object-like {@link MapExt}.
     *
     * <p>The value must have an object or one-of model, lazy loading must be enabled, and its
     * loaded-state array must be initialized. The parent lookup is delegated to
     * {@link #loadIntoNearestSubCollectionParent(RuleContext, MapExt)}.</p>
     *
     * @param ctx current rule context
     */
    private void lazyLoadSubCollections(RuleContext ctx) {
        Object value = ctx.getValue();
        DslModelItem meta = ctx.getMeta();
        if (!(meta instanceof DslObject || meta instanceof DslOneOf) || !(value instanceof MapExt)) {
            return;
        }

        MapExt map = (MapExt) value;
        if (map.getLazyLoadOff() || map.getLoaded() == null) {
            return;
        }

        loadIntoNearestSubCollectionParent(ctx, map);
    }

    /**
     * Loads the value's sub-collections using the nearest parent that is a sub-collection item.
     *
     * <p>Parents are inspected from the current level upwards. The first {@link MapExt} whose model
     * declares a sub-collection is used as the parent; sub-collections are taken from the tracked
     * sub-entities only, the storage is never queried from here. The search stops after that
     * candidate.</p>
     *
     * @param ctx   current rule context
     * @param value value whose sub-collections should be loaded
     */
    private void loadIntoNearestSubCollectionParent(RuleContext ctx, MapExt value) {
        for (int i = 0; i < ctx.size(); i++) {
            Object parent = ctx.parent(i);
            if (parent instanceof MapExt && ((MapExt) parent).getModel().getSubCollection() != null) {
                value.load((MapExt) parent, false);
                return;
            }
        }
    }
}
