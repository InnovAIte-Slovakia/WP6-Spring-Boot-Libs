// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslReference;
import com.gratex.bl.interfaces.http.JsonSchemaGenerator;
import com.gratex.bl.object.MapExt;

import java.time.temporal.Temporal;

/**
 * Context of a rule, validation or predicate evaluated over the metadata model.
 *
 * <p>Evaluation walks the entity recursively; every visited value is pushed on a stack frame that
 * keeps the current value, its original value, the metadata of the value, the property name, the
 * schema type and whether the value is calculated. The stack therefore holds the path of all
 * parents from the current scope up to the root.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
public interface RuleContext extends DynamicContext, EntityContext {

    /**
     * Replaces the value of the current scope and marks it as a new value when it differs from the
     * previous one.
     *
     * @param value new value of the current scope
     */
    void setValue(Object value);

    /**
     * @return {@code true} when a rule replaced the value of the current scope
     */
    boolean isNewValue();

    /**
     * @return {@code true} when the current property is marked as calculated in the metadata
     */
    boolean isCalculated();

    /**
     * @return property name of the current scope, or {@code null} when the scope has none
     */
    String getName();

    /**
     * @return path of the current scope including the values of {@code oneOf} ids; unlike
     * {@link #getPath()} it also describes array and object variants
     */
    String getConditionalPath();

    /**
     * @return original (pre-change) value of the 1st-level parent, or {@code null} at the root
     */
    Object getOriginalParent();

    /**
     * @return {@link #getOriginalParent()} cast to {@link MapExt}
     */
    MapExt getOriginalParentMap();

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return value of the n-th ancestor, or {@code null} when the level is above the root
     */
    Object parent(int levelUp);

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return {@link #parent(int)} cast to {@link MapExt}
     */
    MapExt parentMap(int levelUp);

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return original (pre-change) value of the n-th ancestor, or {@code null} when the level is
     * above the root
     */
    Object originalParent(int levelUp);

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return {@link #originalParent(int)} cast to {@link MapExt}
     */
    MapExt originalParentMap(int levelUp);

    /**
     * @return original (pre-change) root entity
     */
    MapExt getOriginalEntity();

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return metadata of the n-th ancestor, or {@code null} when the level is above the root
     */
    DslModelItem meta(int levelUp);

    /**
     * @param levelUp parent level, {@code 1} is the direct parent
     * @return property name of the n-th ancestor, or {@code null} when the level is above the root
     */
    String name(int levelUp);

    /**
     * @return entity resolved from the reference of the current property or object, loaded lazily
     */
    MapExt getRefEntity();

    /**
     * @return id of the entity resolved from the reference of the current property or object; it may
     * be resolved without loading the whole entity
     */
    String getRefEntityId();

    /**
     * @return size of the evaluation stack, i.e. the depth of the current execution scope
     */
    int size();

    /**
     * @return {@code true} when the current value differs from its original value
     */
    boolean isChanged();

    /**
     * Evaluates the {@code selectEntity} rule of the reference and converts its result to an entity
     * map.
     *
     * @param ref reference whose {@code selectEntity} is evaluated
     * @return selected entity, or {@code null} when the rule returned nothing
     * @throws RuntimeException wrapping the original exception with the current path when the rule
     *                          fails
     */
    MapExt safeCallSelectEntity(DslReference ref);

    /**
     * Evaluates the {@code validOn} rule of the reference.
     *
     * @param ref reference whose {@code validOn} is evaluated
     * @return validity date returned by the rule
     * @throws RuntimeException wrapping the original exception with the current path when the rule
     *                          fails
     */
    Temporal safeCallValidOn(DslReference ref);

    /**
     * @return {@code true} when an object in the current path allows arbitrary additional properties
     */
    boolean isAdditionalPropertiesAny();

    /**
     * @return schema type ({@code create}, {@code update} or {@code get}) of the current scope
     */
    JsonSchemaGenerator.SchemaType getSchemaType();
}
