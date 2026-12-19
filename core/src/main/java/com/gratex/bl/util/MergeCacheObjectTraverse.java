// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.object.MapExt;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Refreshes an entity that is already cached by merging a freshly read entity into it.
 *
 * <p>Only missing values are filled from the patch and projected paths are skipped; see
 * {@link CacheMergePolicy}. A {@link MapExt} entity is mutated in place and returned; a plain root
 * map cannot be mutated as a modelled entity, so a converted {@link MapExt} is returned instead.</p>
 *
 * <p>The traverse is mutable and not thread-safe: the stack is shared with the internal
 * {@link MergeWalker} and changes while the merge runs.</p>
 */
@Getter
@Setter
public class MergeCacheObjectTraverse {

    /**
     * Root entity model passed to the walker; used to resolve one-of arms and to bind models to
     * wrapped list items. The cache policy does not convert missing values into modelled children.
     */
    private DslObject model;
    /**
     * Current traversal path, shared with the internal walker.
     */
    private List<String> stack = new ArrayList<>();
    /**
     * Dotted paths that must not be refreshed from the patch. A path is skipped together with its
     * whole subtree when it equals the current stack path.
     */
    private Collection<String> projection;
    /**
     * Walker performing the actual recursive merge; it uses a {@link CacheMergePolicy} bound to
     * this traverse.
     */
    private final MergeWalker walker;

    /**
     * Creates a merger for one cache refresh.
     *
     * @param model      entity model
     * @param projection dotted paths that must not be refreshed; may be empty but not {@code null}
     */
    public MergeCacheObjectTraverse(DslObject model, Collection<String> projection) {
        this.model = model;
        this.projection = projection;
        this.walker = new MergeWalker(model, stack, new CacheMergePolicy(this));
    }

    /**
     * Merges the patch into the entity and returns the cached result.
     *
     * <p>Convenience factory creating a short-lived traverse around this merge.</p>
     *
     * @param entity     cached entity; a {@link MapExt} is updated in place, a plain map is
     *                   converted and the new {@link MapExt} is returned
     * @param patch      freshly read entity
     * @param model      entity model
     * @param projection paths that must not be refreshed
     * @return merged cached entity
     */
    public static MapExt merge(Map entity, Map patch, DslObject model, Collection<String> projection) {
        MergeCacheObjectTraverse merger = new MergeCacheObjectTraverse(model, projection);
        return merger.apply(entity, patch);
    }

    /**
     * Checks whether the current stack path is excluded from the refresh.
     *
     * <p>The stack is joined with dots and compared for equality against the projection; a prefix of
     * a projected path does not count as covered.</p>
     *
     * @return {@code true} when the current stack path is in the projection
     */
    public boolean pathCovered() {
        String path = String.join(".", stack);
        return projection.contains(path);
    }

    /**
     * Applies all changes from the patch to the cached entity.
     *
     * @param entity cached entity; a {@link MapExt} is updated in place, a plain map is converted
     *               and the new {@link MapExt} is returned
     * @param patch  freshly read entity containing the values to refresh
     * @return merged cached entity
     */
    public MapExt apply(Map entity, Map patch) {
        return (MapExt) walker.apply(entity, patch);
    }

    /**
     * Delegates the property merge to the internal walker.
     *
     * <p>Kept as a protected hook so subclasses can observe or override the merge step.</p>
     *
     * @param from patch map
     * @param to   target map, updated in place
     * @param meta object model of the target, may be {@code null}
     */
    protected void applyProperties(Map from, Map to, DslObject meta) {
        walker.applyProperties(from, to, meta);
    }

    /**
     * Delegates one recursive merge step to the internal walker.
     *
     * <p>Kept as a protected hook so subclasses can observe or override the merge step.</p>
     *
     * @param from patch value
     * @param to   target value
     * @param meta model item of the property, may be {@code null}
     * @param path current property path
     * @return merged target value, or {@code null} when the value is not handled recursively
     */
    protected Object recursiveApply(Object from, Object to, DslModelItem meta, String path) {
        return walker.recursiveApply(from, to, meta, path);
    }
}
