// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.util;

import com.gratex.bl.boot.utils.Mode;
import com.gratex.bl.dsl.DslObject;
import lombok.experimental.UtilityClass;
import org.bson.BsonNumber;
import org.bson.BsonValue;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.mongodb.client.model.Projections.exclude;
import static com.mongodb.client.model.Projections.fields;
import static com.mongodb.client.model.Projections.include;

/**
 * Utilities for building and reading MongoDB projections of entity models.
 *
 * <p>This is a non-instantiable utility holder: all members are static and the class has a private
 * generated constructor.</p>
 */
@UtilityClass
public class BsonUtils {

    /**
     * Default projection excluding the {@code _history} field; {@code null} in SQL mode.
     */
    public static final Bson defaultProjection = Mode.isSql ? null : fields(exclude("_history"));

    /**
     * Builds the default projection configured on the model.
     *
     * <p>When {@code isRead} is set, the projection-exclude-read properties are used, otherwise the
     * regular projection-exclude properties. The class-level {@link #defaultProjection} is used when
     * the model does not define the corresponding list.</p>
     *
     * @param model  entity model
     * @param isRead {@code true} to use the read projection
     * @return projection configured on the model, or the class-level default projection
     */
    public static Bson defaultProjection(DslObject model, boolean isRead) {
        if (isRead) {
            List<String> projectionExcludeReadProperties = model.getProjectionExcludeReadProperties();
            return projectionExcludeReadProperties != null
                    ? fields(exclude(projectionExcludeReadProperties))
                    : defaultProjection;
        } else {
            List<String> projectionExcludeProperties = model.getProjectionExcludeProperties();
            return projectionExcludeProperties != null
                    ? fields(exclude(projectionExcludeProperties))
                    : defaultProjection;
        }
    }

    /**
     * Builds an include projection containing the entity id property (when the model defines one)
     * followed by the model's projection-include properties.
     *
     * @param model entity model
     * @return include projection of the entity id and the configured include properties
     */
    public static Bson defaultIncludeProjection(DslObject model) {
        List<String> projectionIncludeProperties = model.getEntityIdProperty() == null
                ? new ArrayList<>()
                : new ArrayList<>(List.of(model.getEntityIdProperty().getPropertyId()));
        if (model.getProjectionIncludeProperties() != null) {
            projectionIncludeProperties.addAll(model.getProjectionIncludeProperties());
        }
        return fields(include(projectionIncludeProperties));
    }

    /**
     * Converts a projection to a typed map. A {@link Map} is returned as-is; any other BSON
     * projection is converted to its {@code BsonDocument} form.
     *
     * @param projection projection to convert
     * @return projection as a map
     * @throws IllegalArgumentException when the converted projection is not a map
     */
    public static Map<String, Object> projectionToMap(Bson projection) {
        Object bson = projection instanceof Map ? projection : projection.toBsonDocument(null, null);

        if (!(bson instanceof Map)) {
            throw new IllegalArgumentException("Projection must be instance of Map");
        }
        return (Map<String, Object>) bson;
    }

    /**
     * Returns the set of properties marked as included by the projection.
     *
     * <p>{@code null} is returned when the projection is {@code null} or is the exact default
     * projection instance for the model (compared by reference identity). When the projection
     * excludes sub-collections, the non-excluded sub-collections are added as included ones (their
     * complement).</p>
     *
     * @param model      entity model
     * @param isRead     {@code true} when the read projection applies
     * @param projection projection to inspect
     * @return included properties, or {@code null} when the default projection applies
     */
    public static Set<String> propertyListFromBson(DslObject model, boolean isRead, Bson projection) {
        if (projection == null || defaultProjection(model, isRead) == projection) {
            return null;
        }

        Set<String> include = new HashSet<>();
        Set<String> exclude = new HashSet<>();
        collectProjectionFields(projectionToMap(projection), include, exclude);
        addSubCollectionComplement(model, include, exclude);

        return include;
    }

    /**
     * Splits the projection fields into included (non-zero flag) and excluded (zero flag) ones.
     *
     * @param map     projection fields
     * @param include output set receiving the included fields
     * @param exclude output set receiving the excluded fields
     */
    private static void collectProjectionFields(Map<String, Object> map, Set<String> include, Set<String> exclude) {
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (projectionFlag(entry.getKey(), entry.getValue()) == 0) {
                exclude.add(entry.getKey());
            } else {
                include.add(entry.getKey());
            }
        }
    }

    /**
     * Returns the numeric projection flag of a field (0 = excluded, non-zero = included), unwrapping
     * BSON numbers.
     *
     * @param key   field name
     * @param value projection value
     * @return numeric flag of the field
     * @throws IllegalArgumentException when the value is not numeric (projection expressions are not
     *                                  supported by the entity cache)
     */
    private static int projectionFlag(String key, Object value) {
        Object val = value instanceof BsonNumber ? ((BsonNumber) value).intValue() : value;
        if (!(val instanceof Integer)) {
            throw new IllegalArgumentException(
                    "Expressions in projection are not supported by entity cache, property: %s , value: %s".formatted(key, value)
            );
        }
        return (Integer) val;
    }

    /**
     * Adds every model sub-collection that is not excluded to the included set, turning excluded
     * sub-collections into their included complement.
     *
     * @param model   entity model
     * @param include output set receiving the included sub-collections
     * @param exclude excluded fields
     */
    private static void addSubCollectionComplement(DslObject model, Set<String> include, Set<String> exclude) {
        // transform exclude sub collections to include sub collections as a complement
        if (exclude.isEmpty() || model.getSubCollectionProperties() == null) {
            return;
        }
        for (String subCol : model.getSubCollectionProperties()) {
            if (!exclude.contains(subCol)) {
                include.add(subCol);
            }
        }
    }

    /**
     * Returns whether the projection is an include projection.
     *
     * <p>The numeric flags of the projection are scanned and {@code false} is returned as soon as an
     * evaluated flag is zero; {@code true} is returned otherwise. Only Java numbers and BSON int32
     * values are evaluated; other BSON value types are ignored.</p>
     *
     * @param projection projection to inspect
     * @return {@code true} when the projection does not exclude any evaluated field
     */
    public static boolean isInclude(Bson projection) {
        Map<String, Object> map = projectionToMap(projection);
        boolean include = true;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof Number) {
                include = ((Number) entry.getValue()).intValue() != 0;
            } else {
                BsonValue bval = (BsonValue) entry.getValue();
                if (bval.isInt32()) {
                    include = bval.asInt32().getValue() != 0;
                }
            }
            if (!include) {
                break;
            }
        }

        return include;
    }
}
