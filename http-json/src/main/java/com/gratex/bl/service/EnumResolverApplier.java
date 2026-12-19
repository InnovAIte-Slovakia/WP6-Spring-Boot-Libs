// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.service;

import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslReference;
import com.gratex.bl.interfaces.cache.EnumSearchMode;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository;
import com.gratex.bl.interfaces.persistence.EnumCacheRepository;
import com.gratex.bl.object.MapExt;
import com.mongodb.client.model.Projections;
import lombok.RequiredArgsConstructor;
import org.bson.conversions.Bson;

import java.time.temporal.Temporal;
import java.util.*;

/**
 * Batch application phase of {@link EnumResolver}: loads pending reference values from the enum
 * cache or a repository and writes them back through the resolver.
 *
 * <p>One applier is created per non-empty resolution group. Pre-resolved entities are written
 * first; the remaining values are then either read from the enum cache (non-versioned cached
 * repositories) or fetched from the repository in two batches: direct id lookups and valid-on
 * (versioned) lookups. The database is only read, never written.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@RequiredArgsConstructor
final class EnumResolverApplier {

    /**
     * Resolver that owns the pending queue and performs the actual value writing.
     */
    private final EnumResolver resolver;

    /**
     * Applies one resolution group.
     *
     * <p>Already resolved entities are written first, then the group is resolved through the enum
     * cache or the repository, depending on the reference repository type. When the repository is
     * {@code null}, only the pre-resolved values are written.</p>
     *
     * @param evList pending values belonging to one resolution group; must not be empty
     */
    void apply(List<EnumResolver.EnumResolverValue> evList) {
        EntityRepository repo = evList.getFirst().getMeta().getRef().getRepository();

        applyPreResolvedValues(evList);

        boolean isCachedRepo = repo instanceof EnumCacheRepository;
        boolean isVersionedRepo = repo instanceof EntityVersionedRepository;
        if (isCachedRepo && !(isVersionedRepo)) {
            applyFromEnumCache((EnumCacheRepository) repo, evList);
        } else if (repo != null) {
            applyFromRepository(repo, evList);
        }
    }

    /**
     * Writes all values that were already resolved during collection (inline data or select
     * function).
     *
     * @param evList pending values belonging to one resolution group
     */
    private void applyPreResolvedValues(List<EnumResolver.EnumResolverValue> evList) {
        for (EnumResolver.EnumResolverValue ev : evList) {
            applyPreResolvedValue(ev);
        }
    }

    /**
     * Writes one pre-resolved value: arrays go through the list writer, single values are applied
     * directly.
     *
     * @param ev pending value to apply
     */
    private void applyPreResolvedValue(EnumResolver.EnumResolverValue ev) {
        if (ev.isArray()) {
            applyPreResolvedArray(ev);
        } else if (ev.getRefEntity() != null) {
            resolver.applyRecord(ev, ev.getRefEntity());
        }
    }

    /**
     * Indexes pre-resolved array entities by id and writes them as a batch.
     *
     * <p>Does nothing when the entry carries no pre-resolved entity list.</p>
     *
     * @param ev pending array value to apply
     */
    private void applyPreResolvedArray(EnumResolver.EnumResolverValue ev) {
        if (ev.getRefEntityList() == null) {
            return;
        }
        String idField = ev.getMeta().getRef().getEntityIdField();
        Map<Object, MapExt> recs = new LinkedHashMap<>();
        for (MapExt rec : ev.getRefEntityList()) {
            recs.put(rec.get(idField), rec);
        }
        resolver.processEnumList(recs, ev);
    }

    /**
     * Resolves the group from the enum cache.
     *
     * @param enumRepo cached repository to read from
     * @param evList   pending values belonging to one resolution group
     */
    private void applyFromEnumCache(EnumCacheRepository enumRepo,
                                    List<EnumResolver.EnumResolverValue> evList) {
        for (EnumResolver.EnumResolverValue ev : evList) {
            if (ev.isArray()) {
                applyCachedArray(enumRepo, ev);
            } else if (ev.getEntityId() != null) {
                MapExt rec = enumRepo.cache().find(searchModes(), ev.getEntityId());
                resolver.applyRecord(ev, rec);
            }
        }
    }

    /**
     * Resolves one array entry through a single batch cache lookup.
     *
     * <p>Does nothing when the entry carries no entity ids.</p>
     *
     * @param enumRepo cached repository to read from
     * @param ev       pending array value to apply
     */
    private void applyCachedArray(EnumCacheRepository enumRepo, EnumResolver.EnumResolverValue ev) {
        if (ev.getEntityIdList() == null) {
            return;
        }
        Set<Object> ids = new HashSet<>(ev.getEntityIdList());
        Map<Object, MapExt> recs = enumRepo.cache().get(searchModes(), ids);
        resolver.processEnumList(recs, ev);
    }

    /**
     * Returns the cache search modes used for every enum lookup.
     *
     * @return modifiable enum set with {@code Current}, {@code Past} and {@code Future}
     */
    private static EnumSet<EnumSearchMode> searchModes() {
        return EnumSet.of(EnumSearchMode.Current, EnumSearchMode.Past, EnumSearchMode.Future);
    }

    /**
     * Resolves the group from a repository in two batches: direct id lookups and valid-on
     * (versioned) lookups.
     *
     * <p>First collects the projection properties, ids and valid-on filters of every pending value,
     * then executes both lookups with the shared projection.</p>
     *
     * @param repo   repository to read from
     * @param evList pending values belonging to one resolution group
     */
    private void applyFromRepository(EntityRepository repo, List<EnumResolver.EnumResolverValue> evList) {
        Set<String> projectionProps = new HashSet<>();
        Set<Object> getIds = new HashSet<>();
        Map<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> validOnSet = new LinkedHashMap<>();

        // optimize projection by ev.resolveProperties
        // special case is empty resolveProperties which means whole query is skipped
        for (EnumResolver.EnumResolverValue ev : evList) {
            collectLookupParameters(ev, projectionProps, getIds, validOnSet);
        }

        Bson projection = Projections.include(new ArrayList<>(projectionProps));
        applyDirectLookup(repo, evList, getIds, projection);
        applyValidOnLookup(repo, evList, validOnSet, projection);
    }

    /**
     * Accumulates the projection properties and routes one pending value to either the direct id
     * lookup or the valid-on lookup.
     *
     * @param ev              pending value to inspect
     * @param projectionProps accumulator of projected property names
     * @param getIds          accumulator of entity ids for a direct lookup
     * @param validOnSet      accumulator of valid-on lookups grouped by date and filter
     */
    private void collectLookupParameters(EnumResolver.EnumResolverValue ev,
                                         Set<String> projectionProps,
                                         Set<Object> getIds,
                                         Map<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> validOnSet) {
        DslReference ref = ev.getMeta().getRef();

        projectionProps.add(ref.getEntityIdField());
        if (ref.isRepositoryVersioned()) {
            projectionProps.add(ref.getVersionGroupIdField());
        }
        Map<String, DslModelItem> resolvedProperties = ref.getResolvedProperties();
        if (resolvedProperties != null) {
            projectionProps.addAll(resolvedProperties.keySet());
        }

        if (ev.isArray()) {
            collectArrayLookupParameters(ev, ref, getIds, validOnSet);
        } else if (ev.getValidOn() != null) {
            resolver.addToValidOnSet(validOnSet, ev.getValidOn(), ref, ev.getEntityId());
        } else if (ev.getEntityId() != null) {
            getIds.add(ev.getEntityId());
        }
    }

    /**
     * Routes one array pending value to either the valid-on lookup (one entry per entity id) or the
     * direct id lookup.
     *
     * @param ev         pending array value to inspect
     * @param ref        reference being resolved
     * @param getIds     accumulator of entity ids for a direct lookup
     * @param validOnSet accumulator of valid-on lookups grouped by date and filter
     */
    private void collectArrayLookupParameters(EnumResolver.EnumResolverValue ev,
                                              DslReference ref,
                                              Set<Object> getIds,
                                              Map<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> validOnSet) {
        if (ev.getValidOn() != null) {
            if (ev.getEntityIdList() != null) {
                for (Object entityId : ev.getEntityIdList()) {
                    resolver.addToValidOnSet(validOnSet, ev.getValidOn(), ref, entityId);
                }
            }
        } else if (ev.getEntityIdList() != null) {
            getIds.addAll(ev.getEntityIdList());
        }
    }

    /**
     * Fetches all direct-id records in one query and writes them back.
     *
     * <p>The {@code _id} field is removed from each record and deleted reference entities are
     * included ({@code validityFilter(false)}). Does nothing when there are no ids to fetch.</p>
     *
     * @param repo       repository to read from
     * @param evList     pending values belonging to one resolution group
     * @param getIds     entity ids to fetch
     * @param projection projection to apply
     */
    private void applyDirectLookup(EntityRepository repo,
                                   List<EnumResolver.EnumResolverValue> evList,
                                   Set<Object> getIds,
                                   Bson projection) {
        if (getIds.isEmpty()) {
            return;
        }
        List<MapExt> recordsList = repo.findByEntityIds(getIds)
                .projection(projection)
                .validityFilter(false) // include also deleted ref entities
                .toArray();
        Map<Object, MapExt> records = new LinkedHashMap<>();
        for (MapExt rec : recordsList) {
            rec.remove("_id"); // TODO: should be removed by mongo entity cursor, one day
            records.put(repo.entityId(rec), rec);
        }

        for (EnumResolver.EnumResolverValue ev : evList) {
            if (ev.getValidOn() == null) {
                applyResolvedRecords(records, ev);
            }
        }
    }

    /**
     * Executes the valid-on (versioned) lookups and writes their results back.
     *
     * <p>One query is executed per valid-on date and filter identity; each pending dated value then
     * receives the records of the matching filter. Values with an unregistered date or filter are
     * skipped. Does nothing when no valid-on lookup was collected.</p>
     *
     * @param repo       versioned repository to read from
     * @param evList     pending values belonging to one resolution group
     * @param validOnSet accumulated valid-on lookups
     * @param projection projection to apply
     */
    private void applyValidOnLookup(EntityRepository repo,
                                    List<EnumResolver.EnumResolverValue> evList,
                                    Map<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> validOnSet,
                                    Bson projection) {
        if (validOnSet.isEmpty()) {
            return;
        }
        EntityVersionedRepository versionedRepository = (EntityVersionedRepository) repo;
        for (Map.Entry<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> entry : validOnSet.entrySet()) {
            for (Map.Entry<DslReference, EnumResolver.ValidOnResult> entryRef : entry.getValue().entrySet()) {
                entryRef.getValue().setResult(versionedRepository.findEntityByGroupId(
                        entryRef.getValue().getIds(),
                        entry.getKey(),
                        entryRef.getKey(),
                        projection
                ));
            }
        }

        for (EnumResolver.EnumResolverValue ev : evList) {
            if (ev.getValidOn() == null) {
                continue;
            }
            Map<Object, MapExt> records = findValidOnRecords(validOnSet, ev);
            if (records == null || records.isEmpty()) {
                continue;
            }
            applyResolvedRecords(records, ev);
        }
    }

    /**
     * Finds the valid-on result collected for the pending value's date and filter identity.
     *
     * @param validOnSet accumulated valid-on lookups
     * @param ev         pending dated value
     * @return resolved records for the matching filter, or {@code null} when no date or filter
     * matches
     */
    private static Map<Object, MapExt> findValidOnRecords(
            Map<Temporal, Map<DslReference, EnumResolver.ValidOnResult>> validOnSet,
            EnumResolver.EnumResolverValue ev) {
        Map<DslReference, EnumResolver.ValidOnResult> resultMap = validOnSet.get(ev.getValidOn());
        if (resultMap == null) {
            return null;
        }
        for (Map.Entry<DslReference, EnumResolver.ValidOnResult> entryRef : resultMap.entrySet()) {
            if (entryRef.getKey().getFilterByValidOn() == ev.getMeta().getRef().getFilterByValidOn()) {
                return entryRef.getValue().getResult();
            }
        }
        return null;
    }

    /**
     * Writes fetched records for one pending value: an array entry gets the matching subset of the
     * records, a single entry gets its record by id (which may be {@code null} when not found).
     *
     * @param records fetched records keyed by entity id
     * @param ev      pending value to write
     */
    private void applyResolvedRecords(Map<Object, MapExt> records, EnumResolver.EnumResolverValue ev) {
        if (ev.isArray()) {
            if (ev.getEntityIdList() != null) {
                resolver.processEnumList(subMap(records, ev.getEntityIdList()), ev);
            }
        } else if (ev.getEntityId() != null) {
            resolver.applyRecord(ev, records.get(ev.getEntityId()));
        }
    }

    /**
     * Returns the subset of {@code source} whose keys appear in {@code keys}, preserving the
     * iteration order of {@code keys}.
     *
     * @param source records keyed by entity id
     * @param keys   requested entity ids
     * @return filtered records in {@code keys} order
     */
    private static Map<Object, MapExt> subMap(Map<Object, MapExt> source, Collection<?> keys) {
        Map<Object, MapExt> result = new LinkedHashMap<>();
        for (Object key : keys) {
            if (source.containsKey(key)) {
                result.put(key, source.get(key));
            }
        }
        return result;
    }
}
