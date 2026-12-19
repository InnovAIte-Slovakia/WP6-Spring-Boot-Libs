// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash

package com.gratex.bl.interfaces.persistence;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.object.MapExt;
import org.bson.conversions.Bson;

import java.util.List;
import java.util.Map;

/**
 * Extension point for repository-specific behaviour not part of the core
 * {@link EntityRepository} contract.
 *
 * <p>Implemented by {@code CoreEntityRepositoryExtension} and invoked by
 * {@code CoreEntityRepository} to delegate security filtering, data-change detection
 * and apply-change logic.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash</p>
 */
public interface EntityRepositoryExtension {

    /** Result of evaluating whether an entity changed during an operation. */
    enum ApplyChangeEnum {
        SKIP_CHANGE,
        ENTITY_CHANGED,
        ENTITY_UNCHANGED
    }

    /**
     * @param tctx transaction context
     * @return security filter for the current user, or {@code null} when no filtering is needed
     */
    Bson securityFilter(TransactionContext tctx);

    /**
     * @param tctx transaction context
     * @return mandatory filter applied to every query, or {@code null} when none
     */
    Bson requiredFilter(TransactionContext tctx);

    /**
     * Validates that entity versions do not overlap.
     *
     * @param tctx transaction context
     * @return {@code true} when overlapping versions are valid
     */
    boolean validateOverlappingVersions(TransactionContext tctx);

    /**
     * @param tctx transaction context
     * @return filter selecting versions overlapping with the current transaction time
     */
    Bson overlappingVersionsFilter(TransactionContext tctx);

    /**
     * Notifies the extension that data was changed for the given action.
     *
     * @param action persistence action performed
     * @param entity entity that was changed
     */
    void onDataChanged(EntityRepository.PersistAction action, MapExt entity);

    /**
     * Wraps the given finder with aggregate-query logic.
     *
     * @param finder aggregate finder to extend
     * @return wrapped finder, or the original when no wrapping is needed
     */
    EntityAggregateFinder aggregateQuery(EntityAggregateFinder finder);

    /**
     * Loads raw data the legacy way; the framework converts it to {@link MapExt}.
     *
     * @return list of raw maps
     */
    List<MapExt> loadData();

    /**
     * Applies an insert and reports whether the entity changed.
     *
     * @param entity entity to insert
     * @param sub    persistence contexts of sub-entities
     * @return whether the entity changed
     */
    ApplyChangeEnum applyInsert(MapExt entity, List<PersistenceContext> sub);

    /**
     * Applies an update and reports whether the entity changed.
     *
     * @param entity  entity to update
     * @param original original entity value before changes
     * @param dbDiff  database diff map
     * @param sub     persistence contexts of sub-entities
     * @return whether the entity changed
     */
    ApplyChangeEnum applyUpdate(MapExt entity, MapExt original, Map dbDiff, List<PersistenceContext> sub);

    /**
     * Applies a delete and reports whether the entity changed.
     *
     * @param entity entity to delete
     * @return whether the entity changed
     */
    ApplyChangeEnum applyDelete(MapExt entity);

    /**
     * Handles a database exception thrown during persistence.
     *
     * @param entity entity that caused the error
     * @param ex     the exception
     */
    void handleDatabaseException(MapExt entity, Exception ex);

    /**
     * Computes the historical diff between two versions of an entity.
     *
     * @param entity   current entity value
     * @param original original entity value
     * @param action   persistence action
     * @return diff map suitable for the journal
     */
    Map historyDiff(MapExt entity, MapExt original, EntityRepository.PersistAction action);
}
