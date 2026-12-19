// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.dsl.DslReference;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.utils.Pair;
import org.bson.conversions.Bson;

import java.time.temporal.Temporal;
import java.util.Collection;
import java.util.Map;

/**
 * Repository for versioned entities, where each entity has a validity interval and a group id
 * identifying all versions belonging together.
 *
 * <p>Extends {@link EntityRepository} with methods for querying entities valid at a given
 * point in time and for validating that version intervals do not overlap.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityVersionedRepository extends EntityRepository {

    /**
     * Returns the version group id that identifies all versions of the given entity.
     *
     * @param entity entity map
     * @return version group id
     */
    String versionGroupId(MapExt entity);

    /**
     * @return property name holding the version group id
     */
    String versionGroupIdField();

    /**
     * Returns the validity interval (from, to) of the given entity.
     *
     * @param entity entity map
     * @return pair of temporal bounds, both {@code LocalDate} or {@code LocalDateTime}
     */
    Pair<Temporal, Temporal> versionInterval(MapExt entity);

    /**
     * @return property name holding the validity interval object with {@code from} and {@code to} fields
     */
    String versionIntervalField();

    /**
     * Finds entities by version group id that are valid at the given time.
     *
     * @param versionGroupIds collection of version group ids
     * @param validOn         time to check validity against
     * @param ref             reference to the entity model field
     * @param projection      projection filter
     * @return map of group id to entity
     */
    Map<Object, MapExt> findEntityByGroupId(Collection<Object> versionGroupIds, Temporal validOn, DslReference ref, Bson projection);

    /**
     * Finds entities by version group id that are valid at the given time.
     *
     * @param versionGroupIds collection of version group ids
     * @param validOn         time to check validity against
     * @param ref             reference to the entity model field
     * @return map of group id to entity
     */
    Map<Object, MapExt> findEntityByGroupId(Collection<Object> versionGroupIds, Temporal validOn, DslReference ref);

    /**
     * Finds entity ids by version group id that are valid at the given time.
     *
     * @param versionGroupIds collection of version group ids
     * @param validOn         time to check validity against
     * @param ref             reference to the entity model field
     * @return map of group id to entity id
     */
    Map<Object, Object> findEntityIdByGroupId(Collection<Object> versionGroupIds, Temporal validOn, DslReference ref);

    /**
     * Finds an entity by version group id that is valid at the given time.
     *
     * @param versionGroupId version group id
     * @param validOn        time to check validity against
     * @param ref            reference to the entity model field
     * @param projection     projection filter
     * @return entity valid at the given time
     */
    MapExt findEntityByGroupId(Object versionGroupId, Temporal validOn, DslReference ref, Bson projection);

    /**
     * Finds an entity by version group id that is valid at the given time.
     *
     * @param versionGroupId version group id
     * @param validOn        time to check validity against
     * @param ref            reference to the entity model field
     * @return entity valid at the given time
     */
    MapExt findEntityByGroupId(Object versionGroupId, Temporal validOn, DslReference ref);

    /**
     * Finds an entity id by version group id that is valid at the given time.
     *
     * @param versionGroupId version group id
     * @param validOn        time to check validity against
     * @param ref            reference to the entity model field
     * @return entity id valid at the given time
     */
    Object findEntityIdByGroupId(Object versionGroupId, Temporal validOn, DslReference ref);

    /**
     * @return projection filter selecting only version fields
     */
    Bson versionProjection();

    /**
     * Validates that the entity's version interval does not overlap with existing versions.
     *
     * @param entity entity map
     * @param tctx   transaction context
     */
    void validateOverlappingVersions(MapExt entity, TransactionContext tctx);

    /**
     * @param validOn time to check validity against
     * @return filter matching entities valid at the given time
     */
    Bson validOnFilter(Temporal validOn);

    /**
     * @param validFrom start of the validity range
     * @param validTo   end of the validity range
     * @return filter matching entities whose validity interval intersects the given range
     */
    Bson validOnFilter(Temporal validFrom, Temporal validTo);

    /**
     * @param validOn time to check validity against
     * @return finder for entities valid at the given time
     */
    EntityFinder findValidOn(Temporal validOn);
}
