// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.util;

import com.gratex.bl.context.CoreRuleContext;
import com.gratex.bl.dsl.*;
import com.gratex.bl.interfaces.EntityContext;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.persistence.EntityTraverse;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.object.SetModelMode;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Walks an entity tree together with its {@link DslObject} model and evaluates a closure at each
 * visited node.
 *
 * <p>The traverse is configured fluently and is mutable; it is not thread-safe. The closure runs
 * either before or after a node's children are visited, depending on
 * {@code preOrderClosureEval}. A non-{@code null} closure result can replace a property or list
 * item, while {@link ReturnValue#REMOVE} is the removal marker; the exact handling per traversal
 * step is described on the individual methods.</p>
 *
 * <p>{@code removeNull} removes null and empty values, {@code removeByModel} removes properties
 * absent from the model, {@code rqlMode} keeps reference properties expanded, and
 * {@code ruleType} prunes traversal to nodes declaring rules of that type. The optional
 * {@code repository} supplies entity ids to the rule context.</p>
 *
 * <p>The property and recursive traversal steps are implemented by
 * {@link ObjectTraversePropertyVisitor} and {@link ObjectTraverseRecursiveVisitor}.</p>
 */
@Getter
@Setter
public class ObjectTraverse implements EntityTraverse {

    /**
     * Values with special meaning returned from object traversal closure
     */
    public static class ReturnValue {
        /**
         * Special value used to remove node
         */
        public static final DslModelItem<?> REMOVE = new DslModelItem<Object>() {
            @Override
            public DslBase copy(DslCopyFlag... flags) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected <T extends DslModelItem> Map<String, T> findAll(Class<T> cls, List<String> path, Predicate<T> closure) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected DslModelItem applyAll(List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure) {
                throw new UnsupportedOperationException();
            }

            @Override
            protected <T extends DslModelItem> void traverseAll(DslModelContext<T> ctx, Function<DslModelContext<T>, Boolean> closure) {
                throw new UnsupportedOperationException();
            }
        };
    }

    /**
     * Model used for traversal when no explicit model is passed to {@code apply}.
     */
    private DslObject model;
    /**
     * Closure evaluated at visited nodes; may be {@code null}.
     */
    private Function<RuleContext, Object> closure;
    /**
     * When set, only nodes declaring rules of this type are traversed.
     */
    private DslRuleType ruleType;
    /**
     * Whether null and empty values are removed during traversal.
     */
    private boolean removeNull;
    /**
     * Whether properties absent from the model are removed during traversal.
     */
    private boolean removeByModel;
    /**
     * Whether reference properties stay expanded instead of being transformed to objects.
     */
    private boolean rqlMode;
    /**
     * Whether the closure runs before visiting children instead of after.
     */
    private boolean preOrderClosureEval;
    /**
     * Repository used to resolve entity ids and build the rule context; may be {@code null}.
     */
    private EntityRepository repository;

    /**
     * Creates a traverse for the given model. All flags default to {@code false} and no closure is
     * installed.
     *
     * @param model model used for traversal when no explicit model is passed to {@code apply}
     */
    public ObjectTraverse(DslObject model) {
        this.model = model;
    }

    /**
     * Enables or disables removal of null and empty values.
     *
     * @param enable {@code true} to remove null and empty values
     * @return this traverse for chaining
     */
    public ObjectTraverse removeNull(boolean enable) {
        removeNull = enable;
        return this;
    }

    /**
     * Enables removal of null and empty values.
     *
     * @return this traverse for chaining
     */
    public ObjectTraverse removeNull() {
        return removeNull(true);
    }

    /**
     * Enables or disables removal of properties absent from the model.
     *
     * @param enable {@code true} to remove properties absent from the model
     * @return this traverse for chaining
     */
    public ObjectTraverse removeByModel(boolean enable) {
        removeByModel = enable;
        return this;
    }

    /**
     * Enables removal of properties absent from the model.
     *
     * @return this traverse for chaining
     */
    public ObjectTraverse removeByModel() {
        return removeByModel(true);
    }

    /**
     * Restricts traversal to nodes that declare rules of the given type.
     *
     * @param ruleType rule type used to prune the traversal; {@code null} disables pruning
     * @return this traverse for chaining
     */
    public ObjectTraverse ruleType(DslRuleType ruleType) {
        this.ruleType = ruleType;
        return this;
    }

    /**
     * Installs the closure evaluated at visited nodes.
     *
     * @param closure closure to evaluate; may be {@code null}
     * @return this traverse for chaining
     */
    public ObjectTraverse closure(Function<RuleContext, Object> closure) {
        this.closure = closure;
        return this;
    }

    /**
     * Removes all properties absent from the model by traversing the entity with
     * {@code removeByModel} enabled.
     *
     * @param entity  entity to traverse and modify
     * @param model   model defining the properties to keep
     * @param ctx     transaction context; may be {@code null}
     * @param closure optional closure to evaluate during traversal; may be {@code null}
     * @return the supplied entity, with non-model properties removed
     */
    public static Object removeByModel(MapExt entity, DslObject model, TransactionContext ctx, Function<RuleContext, Object> closure) {
        ObjectTraverse traverse = new ObjectTraverse(model).removeByModel();
        if (closure != null) {
            traverse.closure(closure);
        }
        traverse.apply(ctx, entity, entity);
        return entity;
    }

    /**
     * Removes all properties absent from the model without an additional closure.
     *
     * @param entity entity to traverse and modify
     * @param model  model defining the properties to keep
     * @param ctx    transaction context; may be {@code null}
     * @return the supplied entity, with non-model properties removed
     */
    public static Object removeByModel(MapExt entity, DslObject model, TransactionContext ctx) {
        return removeByModel(entity, model, ctx, null);
    }

    /**
     * Removes all properties absent from the model without a transaction context or closure.
     *
     * @param entity entity to traverse and modify
     * @param model  model defining the properties to keep
     * @return the supplied entity, with non-model properties removed
     */
    public static Object removeByModel(MapExt entity, DslObject model) {
        return removeByModel(entity, model, null, null);
    }

    /**
     * Traverses a record using an explicit root model.
     *
     * <p>Creates the rule context, registers the entity and its id (when a repository is
     * configured), pushes the root value and runs the traversal.</p>
     *
     * @param ctx       transaction context
     * @param rec       record to traverse
     * @param entity    entity owning the record
     * @param rootModel model used for the root node
     * @return the populated rule context
     */
    @Override
    public RuleContext apply(TransactionContext ctx, Map rec, MapExt entity, DslObject rootModel) {
        CoreRuleContext rctx = new CoreRuleContext(ctx, repository, rootModel);
        rctx.setEntity(entity);
        if (repository != null) {
            rctx.setEntityId(repository.entityId(entity));
        }
        rctx.push(rec, null, rootModel, "$");
        return rootApply(rctx, rec);
    }

    /**
     * Traverses a record using the configured {@code model}.
     *
     * <p>Creates the rule context, registers the entity and its id (when a repository is
     * configured), pushes the root value and runs the traversal.</p>
     *
     * @param ctx    transaction context
     * @param rec    record to traverse
     * @param entity entity owning the record
     * @return the populated rule context
     */
    @Override
    public RuleContext apply(TransactionContext ctx, Map rec, MapExt entity) {
        CoreRuleContext rctx = new CoreRuleContext(ctx, repository, model);
        rctx.setEntity(entity);
        if (repository != null) {
            rctx.setEntityId(repository.entityId(entity));
        }
        rctx.push(rec, null, model, "$");
        return rootApply(rctx, rec);
    }

    /**
     * Traverses entity data from an {@link EntityContext}.
     *
     * <p>Pushes the entity and its original value against the configured model. When the entity is
     * the request of an update, the root schema type is marked as
     * {@link JsonSchemaGenerator.SchemaType#update}.</p>
     *
     * @param ctx  entity context of the operation
     * @param data data to traverse
     * @return the populated rule context
     */
    @Override
    public RuleContext apply(EntityContext ctx, Map data) {
        CoreRuleContext rctx = new CoreRuleContext(ctx);

        rctx.push(ctx.getEntity(), ctx.getOriginal(), model, "$");
        if (ctx.getEntity() == ctx.getRequest() && ctx.isUpdate()) {
            rctx.getCurrent().setSchemaType(JsonSchemaGenerator.SchemaType.update);
        }
        return rootApply(rctx, data);
    }

    /**
     * Evaluates the configured closure for the current record.
     *
     * <p>When the closure returns {@link ReturnValue#REMOVE}, the record is cleared if it is a
     * {@link Map} or {@link Collection}; other results are ignored here. A {@code null} closure is
     * a no-op.</p>
     *
     * @param rctx rule context pushed for the current record
     * @param rec  record whose closure is evaluated
     */
    protected void applyClosure(CoreRuleContext rctx, Object rec) {
        if (closure == null) {
            return;
        }

        Object result = closure.apply(rctx);

        if (ReturnValue.REMOVE == result) {
            if (rec instanceof Map) {
                ((Map) rec).clear();
            } else if (rec instanceof Collection) {
                ((Collection) rec).clear();
            }
        }
    }

    /**
     * Applies the root closure and starts the recursive traversal.
     *
     * <p>With {@code preOrderClosureEval} the closure runs before the children; otherwise it runs
     * after them.</p>
     *
     * @param rctx rule context with the root already pushed
     * @param rec  root record
     * @return the same rule context
     */
    protected CoreRuleContext rootApply(CoreRuleContext rctx, Map rec) {
        if (preOrderClosureEval) {
            applyClosure(rctx, rec);
        }

        recursiveApply(rctx, rec, rctx.getModel());

        if (!preOrderClosureEval) {
            applyClosure(rctx, rec);
        }

        return rctx;
    }

    /**
     * Converts raw {@link Map} and {@link List} values into {@link MapExt} and {@link ListExt} for
     * modeled properties.
     *
     * <p>Conversion is skipped for non-{@link MapExt} parents, simple properties without a
     * reference, and untyped additional-properties objects. The conversion mode is selected by
     * {@link #conversionMode()}.</p>
     *
     * @param parent parent map that owns the property
     * @param prop   property model for the value
     * @param value  value to convert
     * @return the converted value, or the original value when no conversion applies
     */
    protected Object lazyConvertValue(Map parent, DslModelItem prop, Object value) {
        if (!shouldConvert(parent, prop)) {
            return value;
        }
        if (value instanceof Map && !(value instanceof MapExt)) {
            return ((MapExt) parent).convertMap(prop.getPropertyId(), conversionMode());
        }
        if (value instanceof List && !(value instanceof ListExt) && !prop.asArray().isSimpleTypeArray()) {
            return ((MapExt) parent).convertList(prop.getPropertyId(), conversionMode());
        }
        return value;
    }

    /**
     * Returns whether lazy conversion should be attempted for the given property.
     *
     * @param parent parent map that owns the property
     * @param prop   property model for the value
     * @return {@code true} when the parent is a {@link MapExt} and the property is modelable
     */
    private boolean shouldConvert(Map parent, DslModelItem prop) {
        if (!(parent instanceof MapExt)) {
            return false;
        }
        if (prop instanceof DslProperty && ((DslProperty) prop).getRef() == null) {
            return false;
        }
        return !(prop instanceof DslObject && ((DslObject) prop).isAdditionalPropertiesAny());
    }

    /**
     * Returns the conversion mode implied by {@code removeByModel}.
     *
     * @return {@link SetModelMode#remove} when removing by model, otherwise
     * {@link SetModelMode#validate}
     */
    private SetModelMode conversionMode() {
        return removeByModel ? SetModelMode.remove : SetModelMode.validate;
    }

    /**
     * Applies the property traversal step to a map node.
     *
     * @param ctx  current rule context
     * @param rec  map node being traversed
     * @param node model node for the map
     */
    protected void applyProperties(CoreRuleContext ctx, Map rec, DslObject node) {
        ObjectTraversePropertyVisitor.applyProperties(this, ctx, rec, node);
    }

    /**
     * Resolves the object model for a node value.
     *
     * <p>A {@link DslOneOf} resolves through the value, a {@link DslProperty} resolves through its
     * reference, and a {@link DslObject} resolves to itself. JSON and localized string properties
     * return {@code null} directly. Otherwise, when a non-null node yields no model, an assertion
     * message records the path.</p>
     *
     * @param ctx  current rule context, used in assertion messages
     * @param map  value being resolved
     * @param node model node to resolve
     * @return the resolved object model, or {@code null}
     */
    protected DslObject resolveModel(CoreRuleContext ctx, Map map, DslModelItem node) {
        DslObject nodeObj = null;
        if (node instanceof DslOneOf) {
            nodeObj = ((DslOneOf) node).findType(map);
        } else if (node instanceof DslProperty) {
            DslProperty property = (DslProperty) node;
            if (property.getType() == DslType.Json) {
                return null;
            }

            if (property.getRef() != null) {
                nodeObj = property.getRef().getModel();
            } else if (property.getType() == DslType.String && property.isLocalized()) {
                return null;
            }
        } else if (node instanceof DslObject) {
            nodeObj = (DslObject) node;
        }

        if (node != null) {
            Optional.ofNullable(Assert.notNull(nodeObj))
                    .ifPresent(anAssert -> anAssert.message(
                            "Expected object in model on path %s but %s found.".formatted(ctx.getPath(), node.getClass().getSimpleName())
                    ));
        }
        return nodeObj;
    }

    /**
     * Returns the node as a {@link DslArray}.
     *
     * @param node model node to inspect; may be {@code null}
     * @param ctx  current rule context, used in the error message
     * @return the node as an array, or {@code null} when the node is {@code null}
     * @throws IllegalArgumentException when the node is not an array
     */
    protected DslArray asArray(DslModelItem node, CoreRuleContext ctx) {
        if (node == null) {
            return null;
        }
        if (node instanceof DslArray) {
            return (DslArray) node;
        }
        throw new IllegalArgumentException(
                "Expected array in model on path %s but %s found.".formatted(ctx.getPath(), node.getClass().getSimpleName())
        );
    }

    /**
     * Recursively traverses a map or list value against its model node.
     *
     * <p>When {@code ruleType} is set and the node does not declare a rule of that type, traversal
     * stops immediately.</p>
     *
     * @param ctx  current rule context
     * @param rec  value to traverse
     * @param node model node for the value
     */
    protected void recursiveApply(CoreRuleContext ctx, Object rec, DslModelItem node) {
        ObjectTraverseRecursiveVisitor.apply(this, ctx, rec, node);
    }
}
