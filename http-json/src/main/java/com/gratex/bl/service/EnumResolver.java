// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.service;

import com.gratex.bl.application.ApplicationEnvironment.SchemaEnumMode;
import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslFactory;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.dsl.DslReference;
import com.gratex.bl.interfaces.RuleContext;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.EntityRepository;
import com.gratex.bl.meta.MapObject;
import com.gratex.bl.object.ListExt;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.util.MapUtils;
import com.gratex.bl.util.ObjectTraverse;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;

import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * Expands reference/enum properties in JSON read output.
 *
 * <p>Resolution runs in three phases: {@link #resolveEnum(RuleContext)} collects pending values
 * during an {@code ObjectTraverse} walk, {@link #apply()} batch-loads the referenced records from
 * the enum cache or a repository (delegated to {@code EnumResolverApplier}), and
 * {@link #applyRecord(EnumResolverValue, MapExt)} / {@link #processEnumList(Map, EnumResolverValue)}
 * write the resolved data back into the in-memory response maps. The database is only read, never
 * written.</p>
 *
 * <p>Each pending value is kept in an {@link EnumResolverValue} grouped by the reference
 * repository's bean name (or {@code "data"} when the reference has no repository), which allows
 * all values of one repository to be fetched in a single batch.</p>
 *
 * <p>Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model
 * litellm/deepseek-v4.1-flash</p>
 */
@Getter
@Setter
public class EnumResolver {

    /**
     * Pending resolution entry for one reference value.
     *
     * <p>Exactly one of the id-based ({@code entityId}, {@code entityIdList}) or the
     * pre-resolved ({@code refEntity}, {@code refEntityList}) variants is populated, depending on
     * how the reference is declared.</p>
     */
    @Getter
    @Setter
    @Builder
    public static class EnumResolverValue {

        /**
         * Whether this entry represents a list of references instead of a single value.
         */
        @Setter(AccessLevel.NONE)
        private boolean isArray;
        /**
         * Single referenced entity id to resolve.
         */
        private Object entityId;
        /**
         * Referenced entity ids when {@code isArray} is set.
         */
        private List<Object> entityIdList;
        /**
         * Validity date used to query versioned repositories.
         */
        private Temporal validOn;
        /**
         * Map that receives the resolved value.
         */
        private MapExt parent;
        /**
         * Property in {@code parent} that receives the resolved value.
         */
        private String parentProperty;
        /**
         * Metadata of the property being resolved.
         */
        private DslProperty meta;
        /**
         * Already resolved entity for a single value (parent is a map).
         */
        private MapExt refEntity;
        /**
         * Already resolved entities for a list value (parent is a list of refs).
         */
        private List<MapExt> refEntityList;
    }

    /**
     * Batched valid-on lookup result for one filter.
     */
    @Getter
    @Setter
    public static class ValidOnResult {
        /**
         * Entity ids sharing this valid-on date and filter identity.
         */
        private Set<Object> ids;
        /**
         * Resolved records keyed by entity id.
         */
        private Map<Object, MapExt> result;
    }

    /**
     * Pending references grouped by resolution group name (repository bean name or {@code "data"}).
     */
    private Map<String, List<EnumResolverValue>> toResolve = new HashMap<>();
    /**
     * Output convention used when writing resolved values ({@code object} or {@code underscore}).
     */
    private SchemaEnumMode schemaEnumMode;
    /**
     * Transaction used to flag an in-progress resolution pass and avoid re-entrant loops.
     */
    private TransactionContext transactionContext;

    /**
     * Creates a resolver for one read request.
     *
     * @param schemaEnumMode     output convention for resolved values
     * @param transactionContext transaction used for the re-entrancy flag
     */
    public EnumResolver(SchemaEnumMode schemaEnumMode, TransactionContext transactionContext) {
        this.schemaEnumMode = schemaEnumMode;
        this.transactionContext = transactionContext;
    }

    /**
     * Returns the pending list for {@code name}, creating it on first use.
     *
     * @param name resolution group name (repository bean name or {@code "data"})
     * @return mutable list of pending values for the group
     */
    public List<EnumResolverValue> initResolveData(String name) {
        List<EnumResolverValue> data = toResolve.get(name);
        if (data == null) {
            data = new ArrayList<>();
            toResolve.put(name, data);
        }
        return data;
    }

    /**
     * Resolves the referenced entity id from the current value.
     *
     * @param rctx current traversal context
     * @param ref  reference being resolved
     * @return current context value when the reference has a repository but no select function,
     * otherwise {@code null}
     */
    public Object partialResolveId(RuleContext rctx, DslReference ref) {
        if (ref.getSelectEntity() == null && ref.getRepository() != null) {
            return rctx.getValue();
        }
        return null;
    }

    /**
     * Resolves the valid-on timestamp through the declared function.
     *
     * @param rctx current traversal context
     * @param ref  reference being resolved
     * @return evaluated valid-on timestamp, or {@code null} when the reference declares none
     */
    public Temporal partialResolveValidOn(RuleContext rctx, DslReference ref) {
        if (ref.getValidOn() != null) {
            return rctx.safeCallValidOn(ref);
        }
        return null;
    }

    /**
     * Resolves the referenced entity from an inline select function or inline data.
     *
     * @param rctx current traversal context
     * @param ref  reference being resolved
     * @return entity produced by the select function, entity looked up by id in inline data, or
     * {@code null} when neither is configured
     */
    public MapExt partialResolveEntity(RuleContext rctx, DslReference ref) {
        if (ref.getSelectEntity() != null) {
            return rctx.safeCallSelectEntity(ref);
        }
        ListExt<? extends MapExt> data = ref.getData();
        if (ref.getData() != null) {
            return data.lookupId(rctx.getValue());
        }
        return null;
    }

    /**
     * Collects one pending reference from the current traversal context.
     *
     * <p>Does nothing for non-property metadata, properties without a reference, and references
     * whose resolved-property set is unavailable. The entry is added to the group identified by
     * {@code resolveGroupName(EntityRepository)}; collection differs for map and list parents.</p>
     *
     * @param rctx current traversal context
     */
    public void resolveEnum(RuleContext rctx) {
        DslModelItem meta = rctx.getMeta();
        DslProperty property = meta instanceof DslProperty value ? value : null;
        DslReference ref = property != null ? property.getRef() : null;

        if (ref == null || ref.getResolvedProperties() == null) {
            return;
        }

        List<EnumResolverValue> data = initResolveData(resolveGroupName(ref.getRepository()));
        Object parent = rctx.getParent();
        EnumResolverValue collected = null;
        if (parent instanceof MapExt parentMap) {
            collected = collectMapParentValue(rctx, property, parentMap);
        } else if (parent instanceof List<?> listVal) {
            collected = collectListParentValues(rctx, property, listVal);
        }

        if (collected != null) {
            data.add(collected);
        }
    }

    /**
     * Returns the pending-resolution group name for a reference repository.
     *
     * @param repo reference repository, may be {@code null}
     * @return repository bean name, or {@code "data"} when no repository or bean name is configured
     */
    private static String resolveGroupName(EntityRepository repo) {
        String beanName = repo != null ? repo.getBeanName() : null;
        return beanName != null && !beanName.isEmpty() ? beanName : "data";
    }

    /**
     * Builds the pending entry for a single reference whose parent is a map.
     *
     * @param rctx     current traversal context
     * @param property metadata of the resolved property
     * @param parent   map that will receive the resolved value
     * @return pending entry, or {@code null} when the current value is already a map (it was
     * produced by a lookup and must not be resolved again)
     */
    private EnumResolverValue collectMapParentValue(RuleContext rctx, DslProperty property, MapExt parent) {
        if (rctx.getValue() instanceof MapExt) {
            // lookup can resolve value to Map, so skip resolving
            return null;
        }
        DslReference ref = property.getRef();
        return EnumResolverValue.builder()
                .isArray(false)
                .meta(property)
                .entityId(partialResolveId(rctx, ref))
                .validOn(partialResolveValidOn(rctx, ref))
                .refEntity(partialResolveEntity(rctx, ref))
                .parent(parent)
                .parentProperty(rctx.getName())
                .build();
    }

    /**
     * Builds the pending entry for a reference list.
     *
     * <p>Collection happens only when the traversal is positioned on the first list item; the rule
     * context value is temporarily moved through every item and restored afterwards.</p>
     *
     * @param rctx     current traversal context
     * @param property metadata of the resolved property
     * @param listVal  parent list of reference values
     * @return pending entry, or {@code null} when the current value is not the first list item
     */
    private EnumResolverValue collectListParentValues(RuleContext rctx, DslProperty property, List<?> listVal) {
        Object firstVal = listVal.getFirst();
        if (rctx.getValue() != firstVal) {
            return null;
        }
        DslReference ref = property.getRef();
        EnumResolverValue res = EnumResolverValue.builder()
                .isArray(true)
                .meta(property)
                .validOn(partialResolveValidOn(rctx, ref))
                .parent((MapExt) rctx.parent(2))
                .parentProperty(rctx.name(1))
                .build();

        for (Object lVal : listVal) {
            rctx.setValue(lVal);
            Object entityId = partialResolveId(rctx, ref);
            MapExt refEntity = partialResolveEntity(rctx, ref);
            addResolvedEntry(res, entityId, refEntity);
        }
        rctx.setValue(firstVal);
        return res;
    }

    /**
     * Adds one resolved id or already-resolved entity to a pending array entry, allocating the
     * backing list lazily.
     *
     * @param res       pending array entry
     * @param entityId  resolved entity id, takes precedence when non-{@code null}
     * @param refEntity already resolved entity, used only when {@code entityId} is {@code null}
     */
    private static void addResolvedEntry(EnumResolverValue res, Object entityId, MapExt refEntity) {
        if (entityId != null) {
            if (res.getEntityIdList() == null) {
                res.setEntityIdList(new ArrayList<>());
            }
            res.getEntityIdList().add(entityId);
        } else if (refEntity != null) {
            if (res.getRefEntityList() == null) {
                res.setRefEntityList(new ArrayList<>());
            }
            res.getRefEntityList().add(refEntity);
        }
    }

    /**
     * Runs a resolution pass with the transaction-scoped re-entrancy flag set.
     *
     * @param tctx    transaction that stores the {@code enumResolverInProgress} flag
     * @param closure resolution pass to execute
     * @return value returned by the closure
     */
    @SneakyThrows
    public Object withEnumResolverInProgress(TransactionContext tctx, Callable<Object> closure) {
        try {
            tctx.set("enumResolverInProgress", true);
            return closure.call();
        } finally {
            tctx.set("enumResolverInProgress", false);
        }
    }

    /**
     * Resolves every pending reference and writes the results back into the maps.
     *
     * <p>Empty groups are skipped and each non-empty group runs inside
     * {@link #withEnumResolverInProgress(TransactionContext, Callable)}.</p>
     */
    public void apply() {
        for (List<EnumResolverValue> evList : toResolve.values()) {
            if (evList.isEmpty()) {
                continue;
            }

            withEnumResolverInProgress(transactionContext, () -> {
                applyGroup(evList);
                return null;
            });
        }
    }

    /**
     * Applies one non-empty resolution group through {@link EnumResolverApplier}.
     *
     * @param evList pending values belonging to one resolution group
     */
    private void applyGroup(List<EnumResolverValue> evList) {
        new EnumResolverApplier(this).apply(evList);
    }

    /**
     * Groups one entity id under its valid-on date and filter identity.
     *
     * <p>A result is reused when an existing reference has the same
     * {@link DslReference#getFilterByValidOn()} instance, so one repository query can serve
     * several references.</p>
     *
     * @param validOnSet accumulator of valid-on lookups
     * @param validOn    validity date of the lookup
     * @param ref        reference whose filter identity is matched
     * @param entityId   entity id to add to the group
     */
    public void addToValidOnSet(Map<Temporal, Map<DslReference, ValidOnResult>> validOnSet,
                                Temporal validOn,
                                DslReference ref,
                                Object entityId) {
        Map<DslReference, ValidOnResult> val = validOnSet.get(validOn);
        if (val == null) {
            val = new LinkedHashMap<>();
            validOnSet.put(validOn, val);
        }

        ValidOnResult result = null;
        for (Map.Entry<DslReference, ValidOnResult> refEntry : val.entrySet()) {
            if (ref.getFilterByValidOn() == refEntry.getKey().getFilterByValidOn()) {
                result = refEntry.getValue();
                break;
            }
        }

        if (result == null) {
            result = new ValidOnResult();
            result.setIds(new HashSet<>());
            val.put(ref, result);
        }
        result.getIds().add(entityId);
    }

    /**
     * Returns whether resolving the item requires another traversal pass.
     *
     * @param model model item to inspect
     * @return {@code true} for a reference property, an array whose item model is recursive, or an
     * object; {@code false} otherwise
     */
    public boolean isRecursiveProp(DslModelItem model) {
        if (model instanceof DslProperty property && property.getRef() != null) {
            return true;
        }
        if (model instanceof DslArray array) {
            return isRecursiveProp(array.getItems());
        }
        return model instanceof DslObject;
    }

    /**
     * Writes one resolved record into the parent map.
     *
     * <p>Dispatches by {@code schemaEnumMode}; an unknown or {@code null} mode is a no-op.</p>
     *
     * @param ev  pending entry describing where the value belongs
     * @param rec resolved record, may be {@code null} when the entity was not found
     */
    public void applyRecord(EnumResolverValue ev, MapExt rec) {
        if (schemaEnumMode == SchemaEnumMode.underscore) {
            applyRecordUnderscore(ev, rec);
        } else if (schemaEnumMode == SchemaEnumMode.object) {
            applyRecordObject(ev, rec);
        }
    }

    /**
     * Writes resolved properties into the parent using flattened {@code property_name} keys.
     *
     * <p>Falsy values are skipped and dots in property names are replaced by underscores. Does
     * nothing for a missing or empty record.</p>
     *
     * @param ev  pending entry describing where the value belongs
     * @param rec resolved record, may be {@code null}
     */
    private void applyRecordUnderscore(EnumResolverValue ev, MapExt rec) {
        if (rec == null || rec.isEmpty()) {
            return;
        }
        DslReference ref = ev.getMeta().getRef();
        for (String name : ref.getResolvedProperties().keySet()) {
            Object prop = rec.getAt(name);
            if (MapUtils.isTruthy(prop)) {
                ev.getParent().put(ev.getParentProperty() + "_" + name.replace('.', '_'), prop);
            }
        }
    }

    /**
     * Writes the record as a nested object under the parent property.
     *
     * <p>When the record is missing, only the entity id (or version group id for versioned
     * references) is written from the original parent value.</p>
     *
     * @param ev  pending entry describing where the value belongs
     * @param rec resolved record, may be {@code null}
     */
    private void applyRecordObject(EnumResolverValue ev, MapExt rec) {
        DslReference ref = ev.getMeta().getRef();
        MapExt map = new MapExt(ref.getModel());

        if (rec == null) {
            putMissingRecordId(ref, ev, map);
        } else {
            putRecordValues(ref, rec, map);
        }

        ev.getParent().put(ev.getParentProperty(), map);
    }

    /**
     * Writes the original parent value into the id (or version group) property when the referenced
     * record was not found.
     *
     * @param ref reference being resolved
     * @param ev  pending entry describing where the value belongs
     * @param map target object being built
     */
    private static void putMissingRecordId(DslReference ref, EnumResolverValue ev, MapExt map) {
        String enumIdProperty = ref.isRepositoryVersioned()
                ? ref.getVersionGroupIdField()
                : ref.getEntityIdField();

        map.put(enumIdProperty, ev.getParent().getAt(ev.getParentProperty()));
    }

    /**
     * Copies the id, version group and resolved properties of a found record into the target map,
     * then runs recursive resolution for object/array properties that contain references.
     *
     * @param ref reference being resolved
     * @param rec resolved record
     * @param map target object being built
     */
    private void putRecordValues(DslReference ref, MapExt rec, MapExt map) {
        String idProperty = ref.getEntityIdField();
        map.put(idProperty, rec.getAt(idProperty));

        if (ref.isRepositoryVersioned()) {
            Object groupVal = rec.getAt(ref.getVersionGroupIdField());
            if (groupVal != null) {
                map.put(ref.getVersionGroupIdField(), groupVal);
            }
        }

        Map<String, DslModelItem> resolvedProperties = ref.getResolvedProperties();
        if (resolvedProperties == null) {
            return;
        }

        Map<String, DslModelItem> recursiveModel = new LinkedHashMap<>();
        for (Map.Entry<String, DslModelItem> entry : resolvedProperties.entrySet()) {
            addResolvedProperty(rec, map, entry, recursiveModel);
        }
        applyRecursiveModel(ref, map, recursiveModel);
    }

    /**
     * Copies one resolved property into the target map.
     *
     * <p>Nested-array paths ({@code a.#.b}) are truncated to their root name, {@link ListExt}
     * values are converted to plain lists, and recursive models are recorded for the follow-up
     * traversal.</p>
     *
     * @param rec            source record
     * @param map            target object being built
     * @param entry          resolved-property definition (path and model item)
     * @param recursiveModel accumulator of root names whose models must be traversed
     */
    private void addResolvedProperty(MapExt rec,
                                     MapExt map,
                                     Map.Entry<String, DslModelItem> entry,
                                     Map<String, DslModelItem> recursiveModel) {
        int firstArray = entry.getKey().indexOf(".#.");

        String name = firstArray == -1 ? entry.getKey() : entry.getKey().substring(0, firstArray);
        DslModelItem model = entry.getValue();

        if (isRecursiveProp(model)) {
            recursiveModel.put(name, model);
        }
        Object val = rec.getAt(name);
        if (val instanceof ListExt<?> listExt) {
            val = convertListExt(listExt);
        }
        MapUtils.put(map, name, val);
    }

    /**
     * Runs a nested resolution pass for object/array properties that themselves contain references.
     *
     * <p>The pending queue is replaced by a fresh map before traversal, and
     * {@link #apply()} runs the pass for the newly collected references.</p>
     *
     * @param ref            reference whose model is traversed
     * @param map            resolved object to traverse
     * @param recursiveModel root properties that require traversal
     */
    private void applyRecursiveModel(DslReference ref, MapExt map, Map<String, DslModelItem> recursiveModel) {
        if (recursiveModel.isEmpty()) {
            return;
        }
        toResolve = new HashMap<>();

        ObjectTraverse resolveReferences = new ObjectTraverse(ref.getModel())
                .closure(rctx -> {
                    resolveEnum(rctx);
                    return null;
                });
        resolveReferences.apply(null, map, map);

        apply();
    }

    /**
     * Writes a batch of resolved records for an array reference into the parent map.
     *
     * <p>Dispatches by {@code schemaEnumMode}; an unknown or {@code null} mode is a no-op.</p>
     *
     * @param recs resolved records keyed by entity id
     * @param ev   pending array entry describing where the values belong
     */
    public void processEnumList(Map<Object, MapExt> recs, EnumResolverValue ev) {
        if (schemaEnumMode == SchemaEnumMode.underscore) {
            processEnumListUnderscore(recs, ev);
        } else if (schemaEnumMode == SchemaEnumMode.object) {
            processEnumListObject(recs, ev);
        }
    }

    /**
     * Writes one flattened list per resolved property, e.g. {@code items_name}.
     *
     * <p>An empty record map still produces empty lists for every resolved property.</p>
     *
     * @param recs resolved records keyed by entity id
     * @param ev   pending array entry describing where the values belong
     */
    private void processEnumListUnderscore(Map<Object, MapExt> recs, EnumResolverValue ev) {
        DslReference ref = ev.getMeta().getRef();
        Map<String, DslModelItem> resolvedProperties = ref.getResolvedProperties();
        if (resolvedProperties == null) {
            return;
        }
        for (Map.Entry<String, DslModelItem> entry : resolvedProperties.entrySet()) {
            String prop = entry.getKey();
            List<Object> listVal = new ArrayList<>();
            for (MapExt recMap : recs.values()) {
                listVal.add(recMap.get(prop));
            }
            ev.getParent().put(ev.getParentProperty() + "_" + entry.getKey().replace('.', '_'), listVal);
        }
    }

    /**
     * Builds a {@link ListExt} of resolved objects.
     *
     * <p>For every record the pending entry is temporarily re-parented to a fresh map holding the
     * record id, the record is applied, and the produced object is appended to the result list.
     * The original parent is restored afterwards.</p>
     *
     * @param recs resolved records keyed by entity id
     * @param ev   pending array entry describing where the values belong
     */
    private void processEnumListObject(Map<Object, MapExt> recs, EnumResolverValue ev) {
        DslReference ref = ev.getMeta().getRef();
        MapExt originalParent = ev.getParent();
        ListExt<MapExt> list = new ListExt<>(DslFactory.array(ref.getModel()));

        for (Map.Entry<Object, MapExt> entry : recs.entrySet()) {
            MapExt recMap = entry.getValue();
            MapExt parent = new MapExt(originalParent.getModel());
            parent.put(ev.getParentProperty(), entry.getKey());
            ev.setParent(parent);
            applyRecord(ev, recMap);
            list.add((MapExt) parent.values().iterator().next());
        }
        ev.setParent(originalParent);
        originalParent.put(ev.getParentProperty(), list);
    }

    /**
     * Converts {@link MapObject} list items to {@link MapExt} copies; other items are kept as-is.
     *
     * @param source list whose items may be native map objects
     * @return plain list suitable for embedding in the response
     */
    private static List<Object> convertListExt(ListExt<?> source) {
        List<Object> converted = new ArrayList<>(source.size());
        for (Object item : source) {
            if (item instanceof MapObject mapObject) {
                MapExt convertedItem = new MapExt(mapObject.getModel());
                convertedItem.putAll(mapObject);
                converted.add(convertedItem);
            } else {
                converted.add(item);
            }
        }
        return converted;
    }
}
