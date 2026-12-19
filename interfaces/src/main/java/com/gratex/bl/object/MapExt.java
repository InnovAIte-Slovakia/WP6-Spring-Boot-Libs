package com.gratex.bl.object;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.database.CreateEmpty;
import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.ValidationExceptions;
import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.persistence.CoreClientFactory;
import com.gratex.bl.interfaces.persistence.MapperTraverse;
import com.gratex.bl.meta.MapObject;
import com.gratex.bl.util.DbUtils;
import com.gratex.bl.util.StringUtils;
import com.gratex.bl.utils.Pair;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.Filters;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.Binary;
import org.bson.types.ObjectId;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Map-backed dynamic instance of a DSL entity model - the runtime representation of one entity
 * (or sub-entity) of the GDF3 object tree.
 *
 * <p>{@code MapExt} extends {@link LinkedHashMap} with a {@link DslObject} model and keeps the
 * insertion order of its keys. The model defines what the map may contain; the
 * {@link SetModelMode} of a model-binding pass decides how content is reconciled with it (see
 * {@link #setModel}): {@code create} drops null-valued and unknown properties and rejects unknown
 * non-null ones, {@code validate} keeps modelled nulls but still rejects unknown non-null
 * properties, {@code merge} is the tolerant mode used for partial content, and {@code remove}
 * prunes everything the model does not know.
 *
 * <p>Beyond plain map storage the class provides dotted-path access ({@link #getAt} and the typed
 * accessors), child construction ({@link #makeList}, {@link #makeMap}, {@link #preparePath}),
 * identity helpers ({@link #getItemId}, {@link #getUniqueId}, {@link #getItemKeys}) and lazy
 * loading of sub-collections from the entity storage ({@link #load(MapExt, boolean)}), driven by
 * per-property {@code loaded} flags.
 *
 * <p>Subclasses ({@link MapObject} and generated model natives) add typed accessors; the static
 * factory {@link #create} returns such natives when the model declares their Java classes. Several
 * established and deliberately preserved quirks are documented on the individual members; the
 * {@code MapExtTest} suite pins the whole behavior.
 *
 * <p>The map is mutable and not thread-safe; most methods mutate it in place or alias stored child
 * instances instead of copying them.
 */
@Slf4j
@Getter
@Setter
public class MapExt extends LinkedHashMap<String, Object> implements ObjectExt, Cloneable, CreateEmpty<MapExt> { // NOPMD - aggregate size metrics of a central Map-like type; method-level rules stay active

    /**
     * Model of this entity; {@code null} for modelless maps.
     */
    private DslObject model;
    /**
     * Per-sub-collection loaded flags, aligned with {@code model.getSubCollectionProperties()};
     * {@code null} when the model declares no sub-collections (everything then reports as loaded).
     */
    private boolean[] loaded;
    /**
     * While {@code true} the lazy sub-collection loading is suspended.
     */
    private boolean lazyLoadOff;

    /**
     * Creates an empty instance bound to the model and allocates the sub-collection loaded flags
     * when the model declares sub-collections.
     *
     * @param model entity model, may be {@code null} for a modelless map
     */
    public MapExt(DslObject model) {
        this.model = model;
        if (model == null) {
            return;
        }
        initLoaded();
    }

    /**
     * Detaches the model ({@code null}s it). Content and the loaded bookkeeping are left untouched.
     */
    public void resetModel() {
        this.model = null;
    }

    /**
     * (Re)allocates the per-sub-collection loaded flags from the model's sub-collection property
     * list; nothing is allocated when the model declares none.
     *
     * @throws NullPointerException when the model is {@code null} (an error is logged first)
     */
    public void initLoaded() {
        if (getModel() == null) {
            log.error("ERROR: Model is null for : {}", this);
        }
        String[] subColProps = getModel().getSubCollectionProperties();
        if (subColProps == null) {
            return;
        }
        loaded = new boolean[subColProps.length];
    }

    /**
     * Creates an empty entity for the given model item in {@link SetModelMode#create create} mode.
     *
     * @param meta model item, normally a {@link DslObject}
     * @return empty entity - a generated native when the model declares its Java class, otherwise
     * a plain {@code MapExt}
     */
    public static MapExt create(DslModelItem meta) {
        return create(meta, null, SetModelMode.create, null);
    }

    /**
     * Creates an entity from raw content in {@link SetModelMode#create create} mode: null values
     * and unknown properties are dropped, nested raw maps and object lists are converted into
     * modelled {@code MapExt} / {@code ListExt} children.
     *
     * @param meta model item, normally a {@link DslObject}
     * @param map  raw content, may be {@code null} or empty for an empty entity
     * @return the created entity
     */
    public static MapExt create(DslModelItem meta, Map map) {
        return create(meta, map, SetModelMode.create, null);
    }

    /**
     * Creates an entity from raw content in the given mode.
     *
     * @param meta      model item, normally a {@link DslObject}
     * @param map       raw content, may be {@code null} or empty for an empty entity
     * @param mode      mode used to reconcile the content with the model
     * @param rootClass root class selecting the generated native hierarchy to instantiate when the
     *                  model does not declare a Java root class itself, may be {@code null}
     * @return the created entity
     */
    public static MapExt create(DslModelItem meta, Map map, SetModelMode mode, Class<? extends MapObject> rootClass) {
        return create(meta, map, mode, rootClass, null);
    }

    /**
     * Creates an entity from raw content in the given mode, with the given path prefix for error
     * messages.
     *
     * @param meta      model item: a {@link DslObject}, or a {@link DslOneOf} resolved to the arm
     *                  matching the content's discriminator
     * @param map       raw content, may be {@code null} or empty for an empty entity
     * @param mode      mode used to reconcile the content with the model
     * @param rootClass root class selecting the generated native hierarchy, may be {@code null}
     * @param path      property path prefix used in error messages, may be {@code null}
     * @return the created entity
     * @throws IllegalArgumentException when the meta is {@code null} or no one-of arm matches the
     *                                  content's discriminator
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public static MapExt create(DslModelItem meta,
                                Map map,
                                SetModelMode mode,
                                Class<? extends MapObject> rootClass,
                                List<String> path) {
        DslObject model = resolveModel(meta, map, path);
        MapExt result = instantiateFor(model, rootClass);

        if (map == null || map.isEmpty()) {
            return result;
        }
        if (path == null) {
            path = new ArrayList<>();
        }
        result.resetModel();
        result.setModel(model, mode, path, map);
        return result;
    }

    /**
     * Resolves the concrete object model: a {@link DslObject} is used as is, a {@link DslOneOf} is
     * resolved to the arm selected by the content's discriminator value.
     *
     * @param meta model item to resolve
     * @param map  content providing the one-of discriminator, may be {@code null}
     * @param path property path used in error messages, may be {@code null}
     * @return the resolved object model
     * @throws IllegalArgumentException when the meta is {@code null}/unsupported or no one-of arm
     *                                  matches the content
     */
    private static DslObject resolveModel(DslModelItem meta, Map map, List<String> path) {
        if (meta instanceof DslObject) {
            return meta.asObject();
        }
        if (meta instanceof DslOneOf) {
            DslObject model = ((DslOneOf) meta).findType(map);
            Assert.notNull(model, "One of type not found on path: " + path);
            return model;
        }
        Assert.notNull(meta, "Incorrect model type on path: " + path);
        return null;
    }

    /**
     * Instantiates the entity for the model: the model's declared Java root class wins, then the
     * Java class matching {@code rootClass}, and finally a plain {@code MapExt}.
     *
     * @param model     resolved object model, may be {@code null}
     * @param rootClass requested root class, may be {@code null}
     * @return the instantiated entity
     */
    private static MapExt instantiateFor(DslObject model, Class<? extends MapObject> rootClass) {
        if (model == null) {
            return new MapExt(null);
        }
        Class<? extends MapObject> javaRoot = model.getJavaRootClass();
        if (javaRoot != null) {
            return instantiate(javaRoot);
        }
        if (rootClass == null) {
            return new MapExt(model);
        }
        Class<? extends MapObject> javaClass = model.getJavaClass(rootClass);
        return javaClass != null ? instantiate(javaClass) : new MapExt(model);
    }

    /**
     * Instantiates a generated native model class through its no-argument constructor.
     *
     * @param javaClass native class to instantiate
     * @return the new native instance
     */
    @SneakyThrows(ReflectiveOperationException.class)
    private static MapExt instantiate(Class<? extends MapObject> javaClass) {
        return javaClass.getDeclaredConstructor().newInstance();
    }

    /**
     * Builds an instance from raw content in create mode (null values are dropped).
     *
     * @param model entity model
     * @param map   raw content to adopt, may be {@code null}
     * @see #MapExt(DslObject, Map, boolean)
     */
    protected MapExt(DslObject model, Map map) {
        this(model, map, true);
    }

    /**
     * Builds an instance from raw content: all entries are put first, then the model pass runs
     * over them.
     *
     * @param model      entity model
     * @param map        raw content to adopt, may be {@code null}
     * @param removeNull {@code true} to reconcile in create mode through {@link #setModelCreate}
     *                   (null values dropped, nested raw maps become modelled children),
     *                   {@code false} for validate mode through {@link #setModelValidate}
     */
    protected MapExt(DslObject model, Map map, boolean removeNull) {
        this(null);
        if (map != null) {
            this.putAll(map);
        }

        if (removeNull) {
            setModelCreate(model);
        } else {
            setModelValidate(model);
        }
    }

    /**
     * Re-binds the entity to the model in {@link SetModelMode#merge merge} mode.
     *
     * @param model model to attach
     */
    public void setModelMerge(DslObject model) {
        setModel(model, SetModelMode.merge);
    }

    /**
     * Re-binds the entity to the model in {@link SetModelMode#create create} mode.
     *
     * @param model model to attach
     */
    public void setModelCreate(DslObject model) {
        setModel(model, SetModelMode.create);
    }

    /**
     * Re-binds the entity to the model in {@link SetModelMode#validate validate} mode.
     *
     * @param model model to attach
     */
    public void setModelValidate(DslObject model) {
        setModel(model, SetModelMode.validate);
    }

    /**
     * Re-binds the entity to the model in {@link SetModelMode#remove remove} mode.
     *
     * @param model model to attach
     */
    public void setModelRemove(DslObject model) {
        setModel(model, SetModelMode.remove);
    }

    /**
     * Re-binds the entity to the model in the given mode, walking the map's own content.
     *
     * <p>Unknown keys are handled per mode: {@code merge} keeps them, {@code validate} and
     * {@code create} reject them, {@code remove} deletes them. Re-binding to the same model
     * instance is a no-op.
     *
     * @param model model to attach
     * @param mode  reconciliation mode
     */
    public void setModel(DslObject model, SetModelMode mode) {
        setModel(model, mode, new ArrayList<>(), null);
    }

    /**
     * State of one {@link #setModel} walk.
     *
     * @param mode     reconciliation mode
     * @param path     property path walked so far, used in error messages and child conversion
     * @param values   external value map being applied, {@code null} when walking the map's own
     *                 entries
     * @param toRemove keys to delete after the walk
     */
    private record WalkContext(SetModelMode mode,
                               List<String> path,
                               Map values,
                               List<String> toRemove) {

        /**
         * Creates a walk context with an empty removal list.
         *
         * @param mode   reconciliation mode
         * @param path   property path walked so far
         * @param values external value map being applied, {@code null} for own entries
         */
        private WalkContext(SetModelMode mode, List<String> path, Map values) {
            this(mode, path, values, new ArrayList<>());
        }
    }

    /**
     * Binds the entity to the model and reconciles content in the given mode.
     *
     * <p>The walk visits the keys of {@code values} when a value map is supplied (putting the
     * visited entries into this map) or the map's own keys otherwise. Per key it resolves the
     * property model (one-of arms by the value's discriminator), converts nested raw maps into
     * modelled {@code MapExt} children and raw object lists into {@code ListExt} (simple-type
     * arrays stay plain lists) and puts scalars. Unknown properties are handled per mode: create
     * and validate reject non-null values with {@code FrameworkException}
     * (MODEL_UNWANTED_PROPERTY_ERROR) and silently drop null ones, merge ignores unknown values
     * coming from a value map but keeps unknown keys of its own content, remove deletes them. The
     * reserved {@code _delete} key always bypasses the unknown check. Lazy loading is suspended
     * during the walk.
     *
     * <p>Re-binding to the same model instance is a no-op. The model is attached even when the map
     * is empty, but no walk happens then.
     *
     * @param model  model to attach
     * @param mode   reconciliation mode
     * @param path   property path prefix for error messages and child conversion, may be empty
     * @param values external values to apply, {@code null} to reconcile the map's own entries
     */
    public void setModel(DslObject model, SetModelMode mode, List<String> path, Map values) {
        if (model == this.getModel()) {
            return;
        }
        this.model = model;
        if (this.loaded == null) {
            initLoaded();
        }
        if (isEmpty() && values == null) {
            return;
        }
        lazyLoadOff = true;

        WalkContext ctx = new WalkContext(mode, path, values);
        for (String key : keysToWalk(values)) {
            Object val = values != null ? values.get(key) : get(key);
            DslModelItem subModel = resolveSubModel(key, val);
            path.add(key);
            applyValue(key, val, subModel, ctx);
            path.removeLast();
        }

        for (String key : ctx.toRemove()) {
            remove(key);
        }
        lazyLoadOff = false;
    }

    /**
     * Keys of the walk: the supplied value map's keys, or this map's own keys when no values are
     * given.
     *
     * @param values external value map, may be {@code null}
     * @return the keys to walk
     */
    private Set<String> keysToWalk(Map values) {
        return values != null ? values.keySet() : keySet();
    }

    /**
     * Resolves the property model; for a map value under a one-of property the arm model is
     * selected by the map's discriminator.
     *
     * @param key property name
     * @param val value being applied
     * @return the property model, {@code null} when the property is unknown
     */
    private DslModelItem resolveSubModel(String key, Object val) {
        DslModelItem subModel = model.selectOne(key);
        if (val instanceof Map && subModel instanceof DslOneOf) {
            subModel = ((DslOneOf) subModel).findType((Map) val);
        }
        return subModel;
    }

    /**
     * Dispatches one entry: marks create-mode nulls for removal, then applies the value as
     * object, array, unknown property or coerced scalar.
     *
     * @param key      property name
     * @param val      value being applied
     * @param subModel property model, {@code null} when unknown
     * @param ctx      walk state
     */
    private void applyValue(String key, Object val, DslModelItem subModel, WalkContext ctx) {
        if (isCreateModeNull(val, ctx)) {
            ctx.toRemove().add(key);
        }

        if (subModel instanceof DslObject && val instanceof Map) {
            applyObjectValue(key, val, (DslObject) subModel, ctx);
        } else if (subModel instanceof DslArray && val instanceof List) {
            applyArrayValue(key, val, (DslArray) subModel, ctx);
        } else if (subModel == null && !model.getAdditionalPropertiesAny() && !"_delete".equals(key)) {
            applyUnknownProperty(key, val, ctx);
        } else {
            //coerce basic types
            putCoerced(key, val, ctx);
        }
    }

    /**
     * Create mode drops null values of known properties; returns {@code true} when the entry has
     * to be deleted after the walk.
     *
     * @param val value being applied
     * @param ctx walk state
     * @return {@code true} when the entry must be removed
     */
    private static boolean isCreateModeNull(Object val, WalkContext ctx) {
        return val == null && ctx.mode() == SetModelMode.create;
    }

    /**
     * Applies an object value: a reusable {@code MapExt} child (a {@code MapObject} too when this
     * map is a {@code MapObject}) is re-modelled in place, anything else is converted through
     * {@link #create} into a modelled child. Children of an external value map are (re)put;
     * entries of the map's own walk already sit at their key.
     *
     * @param key      property name
     * @param val      object value being applied
     * @param subModel object model of the property
     * @param ctx      walk state
     */
    private void applyObjectValue(String key, Object val, DslObject subModel, WalkContext ctx) {
        boolean reuseExisting = val instanceof MapExt
                && !(this instanceof MapObject && !(val instanceof MapObject));
        if (!reuseExisting) {
            put(key, create(subModel, (Map) val, ctx.mode(), getRootClass(), ctx.path()));
            return;
        }
        ((MapExt) val).setModel(subModel, ctx.mode(), ctx.path(), null);
        putIfValuesPresent(key, val, ctx.values());
    }

    /**
     * Applies an array value: an existing {@code ListExt} is re-modelled in place, a plain object
     * list is converted into a {@code ListExt}; simple-type arrays stay plain lists.
     *
     * @param key      property name
     * @param val      array value being applied
     * @param subModel array model of the property
     * @param ctx      walk state
     */
    private void applyArrayValue(String key, Object val, DslArray subModel, WalkContext ctx) {
        if (val instanceof ListExt) {
            ((ListExt) val).setModel((List) val, subModel.getItems(), ctx.mode(), ctx.path());
            putIfValuesPresent(key, val, ctx.values());
            return;
        }
        if (!subModel.isSimpleTypeArray()) {
            put(key, ListExt.create(subModel, (List) val, ctx.mode(), getRootClass(), ctx.path()));
            return;
        }
        putIfValuesPresent(key, val, ctx.values());
    }

    /**
     * Stores the (re)modelled value only when walking an external value map - while walking the
     * map's own entries the child is already present at the key.
     *
     * @param key    property name
     * @param val    value to store
     * @param values external value map, {@code null} for an own-content walk
     */
    private void putIfValuesPresent(String key, Object val, Map values) {
        if (values != null) {
            put(key, val);
        }
    }

    /**
     * Handles a property unknown to the model: {@code remove} deletes it, {@code create} and
     * {@code validate} reject non-null values ({@code FrameworkException},
     * MODEL_UNWANTED_PROPERTY_ERROR) and silently drop null ones, {@code merge} keeps it.
     *
     * @param key property name
     * @param val value being applied (its nullness decides in create/validate mode)
     * @param ctx walk state
     */
    private void applyUnknownProperty(String key, Object val, WalkContext ctx) {
        switch (ctx.mode()) {
            case SetModelMode.remove:
                ctx.toRemove().add(key);
                break;
            case SetModelMode.create:
            case SetModelMode.validate:
                //this property will be later reported as error
                if (val != null) {
                    log.info("HINTS: model class {} ", model.getBeanPath());
                    throw new FrameworkException(ValidationExceptions.MODEL_UNWANTED_PROPERTY_ERROR, null, key, ctx.path());
                } //_delete is reserved word
                ctx.toRemove().add(key);
                break;
            case SetModelMode.merge:
                break;
            default:
                break;
        }
    }

    /**
     * Puts a scalar value when walking an external value map; failures are wrapped into a
     * {@link RuntimeException} naming the path.
     *
     * @param key property name
     * @param val scalar value
     * @param ctx walk state
     */
    private void putCoerced(String key, Object val, WalkContext ctx) {
        if (ctx.values() == null) {
            return;
        }

        try {
            put(key, val);
        } catch (Exception ex) {
            throw new RuntimeException("Cannot coerce basic types on path: %s".formatted(ctx.path()), ex);
        }
    }

    /**
     * Root model class used to instantiate generated natives - {@code null} for a plain
     * {@code MapExt} (overridden by model natives).
     *
     * @return the root class, or {@code null}
     */
    public Class<? extends MapObject> getRootClass() {
        return null;
    }

    /**
     *
     * @param singlePath dot path containing objects or arrays with max 1 item
     * @return return object on given path or null
     */
    /**
     * Resolves a dotted property path over the entity tree, e.g. {@code "details.note"} or
     * {@code "teams.members.name"}.
     *
     * <p>A {@code ListExt} met on the way fans out: the remaining path is evaluated on every item
     * and the results are returned as a {@link List} in item order. Nested lists are flattened,
     * items missing the path contribute a {@code null} slot, and an empty list yields
     * {@code null}. Empty path segments (leading, trailing or consecutive dots) are resolved as
     * the property named {@code ""} and usually yield {@code null}.
     *
     * @param singlePath dot path over objects and list properties
     * @param <T>        expected result type (unchecked cast)
     * @return the value at the path, or {@code null} when a step is missing
     * @throws IllegalArgumentException when the path is {@code null} or an intermediate segment is
     *                                  neither a {@code Map} nor a {@code ListExt}
     */
    public <T> T getAt(String singlePath) {
        Assert.notNull(singlePath, "Path cannot be null");
        int index = 0;
        Object source = this;
        for (; ; ) {
            int dot = singlePath.indexOf('.', index);
            String split = splitSegment(singlePath, index, dot);

            if (source instanceof ListExt<?>) {
                return (T) getAtList(singlePath, index, (ListExt<MapExt>) source);
            }
            if (!(source instanceof Map)) {
                throw new IllegalArgumentException(
                        "Path: %s is not a Map or List with 1 item on property: %s".formatted(singlePath, split)
                );
            }
            source = ((Map) source).get(split);
            if (source == null) {
                return null;
            }
            if (dot == -1) {
                break;
            }
            index = dot + 1;
        }
        return (T) source;
    }

    /**
     * Fans the remaining path out over a list: every item contributes its value, nested lists are
     * flattened and missing values become {@code null} slots (positional correspondence is kept).
     * An empty list yields {@code null}.
     *
     * @param singlePath full path being resolved, used to build the per-item sub-path
     * @param index      index of the segment after the list in {@code singlePath}
     * @param list       list to fan out over
     * @return the fan-out list, or {@code null} for an empty list
     */
    private Object getAtList(String singlePath, int index, ListExt<MapExt> list) {
        if (list.isEmpty()) {
            return null;                       // QUIRK: empty ListExt segment yields null
        }
        String subPath = singlePath.substring(index);
        List<Object> retVal = new ArrayList<>();
        for (MapExt item : list) {
            Object val = item.getAt(subPath);
            if (val instanceof List) {
                retVal.addAll((List<?>) val);
            } else {
                retVal.add(val);               // QUIRK: missing items contribute a null slot
            }
        }
        return retVal;
    }

    /**
     * Returns the path segment starting at {@code index} and ending before {@code dot}
     * ({@code dot == -1} means "up to the end").
     *
     * @param singlePath path being split
     * @param index      segment start
     * @param dot        index of the terminating dot, {@code -1} for the last segment
     * @return the segment text
     */
    private static String splitSegment(String singlePath, int index, int dot) {
        int toIndex = dot == -1 ? singlePath.length() : dot;
        return singlePath.substring(index, toIndex);
    }

    /**
     * Reads a boolean-ish value: an actual {@link Boolean} is returned as is, any other non-null
     * value is interpreted by truthiness ({@code true}), a missing value yields {@code null}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the boolean value, {@code null} when missing
     */
    public Boolean bool(String path) {
        Object value = getAt(path);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return value != null ? true : null;
    }

    /**
     * Reads a property as {@code Integer}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public Integer int32(String path) {
        return (Integer) getAt(path);
    }

    /**
     * Reads a property as {@code Long}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public Long int64(String path) {
        return (Long) getAt(path);
    }

    /**
     * Reads a property as {@code BigDecimal}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public BigDecimal decimal(String path) {
        return (BigDecimal) getAt(path);
    }

    /**
     * Reads a property as {@code LocalDate}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public LocalDate date(String path) {
        return (LocalDate) getAt(path);
    }

    /**
     * Reads a property as {@code LocalDateTime}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public LocalDateTime dateTime(String path) {
        return (LocalDateTime) getAt(path);
    }

    /**
     * Reads a property as {@code ZonedDateTime}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public ZonedDateTime dateTimeOffset(String path) {
        return (ZonedDateTime) getAt(path);
    }

    /**
     * Reads a property as {@code LocalTime}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public LocalTime time(String path) {
        return (LocalTime) getAt(path);
    }

    /**
     * Reads a property as {@code Duration}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public Duration duration(String path) {
        return (Duration) getAt(path);
    }

    /**
     * Reads a property as {@code String}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public String string(String path) {
        return (String) getAt(path);
    }

    /**
     * Reads a property as {@code Binary}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public Binary binary(String path) {
        return (Binary) getAt(path);
    }

    /**
     * Reads a property as {@code ObjectId}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored value, or {@code null} when missing
     * @throws ClassCastException when the stored value has another type
     */
    public ObjectId objectId(String path) {
        return (ObjectId) getAt(path);
    }

    /**
     * Reads a list property.
     *
     * @param path dot path, see {@link #getAt}
     * @param <E>  list item type
     * @return the stored {@code ListExt}, or {@code null} when missing
     * @throws ClassCastException when the path resolves to a fan-out list rather than a stored
     *                            {@code ListExt}
     */
    public <E extends MapExt> ListExt<E> list(String path) {
        return getAt(path);
    }

    /**
     * Returns the {@code ListExt} stored on the array property, creating and storing an empty one
     * (with the property's array model) when absent.
     *
     * @param property array property name
     * @param <T>      list item type
     * @return the stored or newly created list
     * @throws IllegalArgumentException when the model has no array property with that name
     */
    public <T extends MapExt> ListExt<T> makeList(String property) {
        ListExt<T> list = (ListExt<T>) get(property);
        if (list == null) {
            DslArray innerModel = getModel().pathArray(property);
            if (innerModel == null) {
                throw new IllegalArgumentException("Model on array property " + property + " is null - property is missing in model");
            }
            list = new ListExt<>(innerModel, getRootClass());
            put(property, list);
        }
        return list;
    }

    /**
     * As {@link #makeList(String)}, then appends the given raw maps through the list's
     * {@code addMap}.
     *
     * @param property array property name
     * @param from     raw maps to append
     * @param <T>      list item type
     * @return the stored list
     */
    public <T extends MapExt> ListExt<T> makeList(String property, Iterable<Map> from) {
        ListExt<T> list = makeList(property);
        for (var item : from) {
            list.addMap(item);
        }
        return list;
    }

    /**
     * Reads an object property as {@code MapExt}.
     *
     * @param path dot path, see {@link #getAt}
     * @return the stored object, or {@code null} when missing
     * @throws ClassCastException when the value is not a {@code MapExt}
     */
    public MapExt map(String path) {
        return getAt(path);
    }

    /**
     * Returns the {@code MapExt} stored on the object property, creating and storing an empty one
     * (validate mode against the property's object model) when absent.
     *
     * @param property object property name
     * @return the stored or newly created object
     * @throws IllegalArgumentException when the model has no object property with that name
     * @throws ClassCastException       when the property is an array property
     */
    public MapExt makeMap(String property) {
        MapExt map = (MapExt) get(property);
        if (map == null) {
            DslObject innerModel = getModel().pathObject(property);
            if (innerModel == null) {
                throw new IllegalArgumentException("Model on object property " + property + " is null - property is missing in model");
            }

            map = create(innerModel, null, SetModelMode.validate, getRootClass());
            put(property, map);
        }

        return map;
    }

    /**
     * As {@link #makeMap(String)}, then merges the given raw map through a validate-mode
     * conversion ({@code create} followed by {@code putAll}).
     *
     * @param property object property name
     * @param mapFrom  raw content to merge, may be {@code null} or empty
     * @return the stored object
     */
    public MapExt makeMap(String property, Map mapFrom) {
        MapExt map = makeMap(property);
        if (mapFrom != null && !mapFrom.isEmpty()) {
            MapExt toAdd = create(map.getModel(), mapFrom, SetModelMode.validate, getRootClass());
            map.putAll(toAdd);
        }

        return map;
    }

    /**
     * One resolved step of a {@link #preparePath} walk.
     *
     * @param nextIndex  index of the next path segment (past the current one and, for one-of
     *                   properties, past the discriminator segment)
     * @param oneOfValue discriminator value of a one-of property, {@code null} for plain objects
     */
    private record PathStep(int nextIndex, String oneOfValue) {
    }

    /**
     * Prepares path that may contain only objects. It returns existing object or creates new objects
     *
     * @param singlePath path of objects that may contain also one of types
     * @param closure    executes closure on the last element. parameter is pair containing property name and parent object.
     * @return value from closure execution
     */
    /**
     * Walks a dot path of object properties, creating missing objects, and applies the closure to
     * the last step.
     *
     * <p>For one-of properties the path carries the discriminator value as an extra segment
     * ({@code "prop.oneOfValue.next"}). Missing intermediate objects are created through
     * {@link #create} in create mode when the holder is a {@link MapObject} (so generated
     * accessors see real natives) and as plain {@code MapExt}s otherwise.
     *
     * @param singlePath path of objects that may contain one-of properties
     * @param closure    receives the final property name and its parent object; its result is
     *                   returned
     * @param <T>        closure result type
     * @return the closure's result
     * @throws IllegalArgumentException when the path is {@code null}, a path segment is not an
     *                                  object model, or a one-of discriminator segment is missing
     * @throws ClassCastException       when a plain {@code Map} (not a {@code MapExt}) is stored under
     *                                  an object property on the way
     */
    public <T> T preparePath(String singlePath, Function<Pair<String, MapExt>, T> closure) {
        Assert.notNull(singlePath, "Path cannot be null");
        int index = 0;
        MapExt source = this;
        for (; ; ) {
            int dot = singlePath.indexOf('.', index);
            String split = splitSegment(singlePath, index, dot);

            if (dot == -1) {
                return closure.apply(new Pair<>(split, source));
            }

            DslModelItem prop = source.getModel().selectOne(split);
            PathStep step = pathStep(singlePath, split, prop, dot);
            source = childOrCreate(source, split, step.oneOfValue(), singlePath);
            index = step.nextIndex();
        }
    }

    /**
     * Resolves one step: for plain objects the next segment follows directly; for one-of
     * properties the following segment is the discriminator value and must be present.
     *
     * @param singlePath full path being walked, used in error messages
     * @param split      current property segment
     * @param prop       resolved property model
     * @param dot        index of the dot terminating {@code split}
     * @return the step: next segment index and the one-of discriminator value (if any)
     * @throws IllegalArgumentException when the property is not an object model, or the one-of
     *                                  discriminator segment is missing
     */
    private static PathStep pathStep(String singlePath, String split, DslModelItem prop, int dot) {
        if (!(prop instanceof DslOneOf)) {
            Assert.isInstanceOf(
                    DslObject.class,
                    prop,
                    "Path: %s is not an object or one of objects type on property: %s".formatted(singlePath, split)
            );
            return new PathStep(dot + 1, null);
        }
        int valueStart = dot + 1;
        int valueEnd = singlePath.indexOf('.', valueStart);
        Assert.isTrue(
                valueEnd != -1,
                "Path: %s is not complete, one of objects type spec missing on property: %s".formatted(singlePath, split)
        );
        return new PathStep(valueEnd + 1, singlePath.substring(valueStart, valueEnd));
    }

    /**
     * Returns the existing child object under {@code split}, creating and storing a new one when
     * missing. {@link MapObject} holders create natives through create mode, plain maps create a
     * {@code MapExt} with the resolved model.
     *
     * <p>Note: the instance check is performed on the SOURCE map (kept verbatim from the original
     * implementation), so a plain {@code Map} stored under the property fails at the cast instead.
     *
     * @param source     parent object of the step
     * @param split      property name
     * @param oneOfValue discriminator value for one-of properties, {@code null} otherwise
     * @param singlePath full path being walked, used in error messages
     * @return the existing or newly created child object
     */
    private static MapExt childOrCreate(MapExt source, String split, String oneOfValue, String singlePath) {
        Object val = source.get(split);
        if (val != null) {
            // NOTE: original asserts on `source`, not `val` — kept verbatim to preserve behaviour
            Assert.isInstanceOf(
                    MapExt.class,
                    source,
                    "Path: %s is not a MapExt on property: %s".formatted(singlePath, split)
            );
            return (MapExt) val;
        }
        MapExt created = source instanceof MapObject
                ? MapExt.create(source.getModel(split, oneOfValue), null, SetModelMode.create, source.getRootClass())
                : new MapExt(source.getModel(split, oneOfValue));
        source.put(split, created);
        return created;
    }

    /**
     * Puts list value to list property. Converts list to listExt if needed
     *
     * @param property list property
     * @param list     list value
     * @return list value added ( can be converted to listExt if needed)
     */
    /**
     * Stores a list value on an array property, converting a plain list into a {@code ListExt} of
     * the property's item model (one-of arrays resolve the arm per item).
     *
     * @param property array property name
     * @param list     list value (a {@code ListExt} is stored as is)
     * @param mode     model mode used when converting
     * @param <T>      item type
     * @return the stored list value
     * @throws ClassCastException when the property is a simple-type array (no object/one-of item
     *                            model)
     */
    public <T extends MapExt> ListExt<T> putList(String property, List list, SetModelMode mode) {
        if (list instanceof ListExt) {
            put(property, list);
            return (ListExt) list;
        }

        DslModelItem modelItem = getModel().selectOne(property).asArray().getItems();
        ListExt<T> obj;
        if (modelItem instanceof DslObject) {
            obj = new ListExt<T>((DslObject) modelItem, list, mode);
        } else {
            obj = new ListExt<T>((DslOneOf) modelItem, list, mode);
        }

        put(property, obj);
        return obj;
    }

    /**
     * Puts map value to mpa property. Converts map to mapExt if needed
     *
     * @param property map property
     * @param map      map value
     * @return map value added ( can be converted to mapExt if needed)
     */
    /**
     * Stores a map value on an object property, converting a plain map through {@link #create} in
     * create mode (null values are dropped).
     *
     * @param property object property name
     * @param map      map value (a {@code MapExt} is stored as is)
     * @return the stored map value
     */
    public MapExt putMap(String property, Map map) {
        if (map instanceof MapExt) {
            put(property, map);
            return (MapExt) map;
        }

        MapExt obj = create(getModel(property, map), map);
        put(property, obj);

        return obj;
    }

    /**
     * Returns the object model of a property; for one-of properties the arm selected by
     * {@code oneOfValue} is returned.
     *
     * @param property property name
     * @return the property model
     * @throws IllegalArgumentException when the property is not an object model or no one-of arm
     *                                  matches the value
     * @see #getModel(String, Object)
     */
    public DslObject getModel(String property) {
        return getModel(property, null);
    }

    /**
     * Returns model for property name. If it is one of type property then oneOfValue resolution is needed
     *
     * @param property   name of property
     * @param oneOfValue value from one of enum values specifying given type
     * @return property model
     */
    /**
     * Returns the model of a property; for one-of properties the arm whose discriminator enum
     * contains {@code oneOfValue} is returned.
     *
     * @param property   name of the property
     * @param oneOfValue discriminator value selecting the arm
     * @return the property object model
     * @throws IllegalArgumentException when no one-of arm matches the value
     */
    public DslObject getModel(String property, Object oneOfValue) {
        DslModelItem node = getModel().selectOne(property);
        if (node instanceof DslOneOf) {
            for (var oneOf : ((DslOneOf) node).getTypes()) {
                DslProperty oneOfIdProperty = oneOf.getOneOfIdProperty();
                if (oneOfIdProperty.getEnumValues().contains(oneOfValue)) {
                    return oneOf;
                }
            }
            throw new IllegalArgumentException("At least one oneOf option must be valid for value: %s , property: %s".formatted(oneOfValue, property));
        } else {
            return node.asObject();
        }
    }

    /**
     * Model resolution used when converting raw records: one-of arms by the map's discriminator
     * value, reference properties by their referenced model, otherwise the property object model.
     *
     * @param property name of the property
     * @param map      raw record providing the discriminator value
     * @return the property object model
     * @throws IllegalArgumentException when no one-of arm matches the record's discriminator
     * @throws RuntimeException         when the model has no such property
     */
    protected DslObject getModel(String property, Map map) {
        DslModelItem node = getModel().selectOne(property);
        if (node instanceof DslOneOf) {
            for (var oneOf : ((DslOneOf) node).getTypes()) {
                DslProperty oneOfIdProperty = oneOf.getOneOfIdProperty();
                Object oneOfValue = map.get(oneOfIdProperty.getPropertyId());
                if (oneOfIdProperty.getEnumValues().contains(oneOfValue)) {
                    return oneOf;
                }
            }
            throw new IllegalArgumentException("At least one oneOf option must be valid record: %s , property: %s".formatted(map, property));
        } else if (node instanceof DslProperty && ((DslProperty) node).getRef() != null) {
            return ((DslProperty) node).getRef().getModel();
        } else {
            if (node == null) {
                log.info("HINT: Field: {}, Model is null for this property for some reason, check model, or use correct model with UpdateOptions", property);
                throw new RuntimeException("Model node is null for property: %s".formatted(property));
            }
            return node.asObject();
        }
    }

    /**
     * Converts list property to ListExt<MapExt>from generic List if needed
     *
     * @param property name of property
     * @return converted value
     */
    /**
     * Returns the property value as {@code ListExt}, converting a plain list through
     * {@link #putList}.
     *
     * @param property name of the property
     * @param mode     model mode used when converting
     * @return the list value
     */
    public ListExt<MapExt> convertList(String property, SetModelMode mode) {
        List list = (List) get(property);
        if (list instanceof ListExt) {
            return (ListExt) list;
        }
        return putList(property, list, mode);
    }

    /**
     * Converts map property to MapExt from generic Map if needed
     *
     * @param property name of property
     * @return converted value
     */
    /**
     * Returns the property value as {@code MapExt}; an existing {@code MapExt} gets the resolved
     * model re-attached, a plain map is converted through {@link #putMap}.
     *
     * @param property name of the property
     * @param mode     model mode used when re-attaching/converting
     * @return the map value
     */
    public MapExt convertMap(String property, SetModelMode mode) {
        Map obj = (Map) get(property);
        if (obj instanceof MapExt) {
            MapExt mapExt = (MapExt) obj;
            mapExt.setModel(getModel(property, mapExt), mode);
            return mapExt;
        }
        return putMap(property, obj);
    }

    /**
     * Returns the unique key of the entity: the entity id property when defined; otherwise the
     * item id - a single value for a single item id WITHOUT parent references, and a key map of
     * item ids plus parent ids as soon as composite ids or parent references are involved.
     *
     * <p>Note the divergence from {@link #getItemId}: parent references alone already switch this
     * method to the map form.
     *
     * @return unique key value or key map, {@code null} without id properties
     */
    public Object getUniqueId() {
        DslObject meta = getModel();
        if (meta.getEntityIdProperty() != null) {
            return get(meta.getEntityIdProperty().getPropertyId());
        } else if (meta.getItemIdProperties() != null) {
            if (meta.getItemIdProperties().size() == 1 && meta.getParentIdProperties() == null) {
                return get(meta.getItemIdProperties().getFirst().getPropertyId());
            }
            Map result = new LinkedHashMap();
            for (var prop : meta.getItemIdProperties()) {
                result.put(prop.getPropertyId(), get(prop.getPropertyId()));
            }

            if (meta.getParentIdProperties() != null) {
                for (var prop : meta.getParentIdProperties()) {
                    result.put(prop.getPropertyId(), get(prop.getPropertyId()));
                }
            }
            return result;
        }
        return null;
    }

    /**
     *
     * @return item id of the row. It can be single value or Map if item id consists of more properties
     */
    /**
     * Returns the item id of the row: the entity id property when defined, the single item id
     * value, or a key map of item ids for composite ids. Parent references are not included.
     *
     * @return item id value or key map, {@code null} without id properties
     */
    public Object getItemId() {
        DslObject meta = getModel();
        if (meta.getEntityIdProperty() != null) {
            return get(meta.getEntityIdProperty().getPropertyId());
        } else if (meta.getItemIdProperties() != null) {
            if (meta.getItemIdProperties().size() == 1) {
                return get(meta.getItemIdProperties().getFirst().getPropertyId());
            }
            Map result = new LinkedHashMap();
            for (var prop : meta.getItemIdProperties()) {
                result.put(prop.getPropertyId(), get(prop.getPropertyId()));
            }
            return result;
        }
        return null;
    }

    /**
     * Builds the storage filter identifying this row: a single equality on the entity id, or an
     * {@code $and} of the parent id equalities followed by the item id equalities.
     *
     * @return BSON filter (an empty {@code $and} for keyless models)
     */
    public Bson getItemIdClause() {
        DslObject meta = getModel();
        if (meta.getEntityIdProperty() != null) {
            return Filters.eq(meta.getEntityIdProperty().getPropertyId(), get(meta.getEntityIdProperty().getPropertyId()));
        } else {
            List<Bson> eqs = new ArrayList<>();
            if (meta.getParentIdProperties() != null) {
                for (var prop : meta.getParentIdProperties()) {
                    eqs.add(Filters.eq(prop.getPropertyId(), get(prop.getPropertyId())));
                }
            }
            if (meta.getItemIdProperties() != null) {
                for (var prop : meta.getItemIdProperties()) {
                    eqs.add(Filters.eq(prop.getPropertyId(), get(prop.getPropertyId())));
                }
            }
            return Filters.and(eqs);
        }
    }


    /**
     * Returns the item id key map - built from the item id properties when configured, from the
     * entity id property otherwise.
     *
     * @return key map, empty for keyless models
     */
    public Map getItemKeys() {
        Map result = new LinkedHashMap();
        if (getModel().getItemIdProperties() != null) {
            for (var prop : getModel().getItemIdProperties()) {
                result.put(prop.getPropertyId(), get(prop.getPropertyId()));
            }

        } else if (getModel().getEntityIdProperty() != null) {
            result.put(getModel().getEntityIdProperty().getPropertyId(), get(getModel().getEntityIdProperty().getPropertyId()));
        }
        return result;
    }

    /**
     * Returns a new map with the same model holding only the requested keys that exist, in the
     * request order. Values are shared, not copied.
     *
     * @param keys keys to copy
     * @return the subset map
     */
    public MapExt subMap(Collection<String> keys) {
        MapExt answer = new MapExt(getModel());
        for (String key : keys) {
            if (containsKey(key)) {
                answer.put(key, get(key));
            }
        }
        return answer;
    }

    /**
     * Returns the index of the property in the model's sub-collection property list, or
     * {@code -1} when there is no loaded bookkeeping or the property is not a sub-collection.
     *
     * @param property property name
     * @return the flag index, or {@code -1}
     */
    private int subCollectionIndex(String property) {
        if (loaded == null) {
            return -1;
        }

        String[] subColProps = getModel().getSubCollectionProperties();
        if (subColProps == null) {
            return -1;
        }

        for (int i = 0; i < subColProps.length; i++) {
            if (Objects.equals(subColProps[i], property)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Sets the loaded flag of a sub-collection property; no-op for other properties.
     *
     * @param property sub-collection property name
     * @param value    new loaded state
     */
    public void initLoaded(String property, boolean value) {
        int index = subCollectionIndex(property);
        if (index >= 0) {
            this.loaded[index] = value;
        }
    }

    /**
     * Reports whether a sub-collection property is loaded. Properties that are not sub-collections
     * (and maps without loaded bookkeeping) always report {@code true}.
     *
     * @param property property name
     * @return {@code true} when considered loaded
     */
    public boolean isLoaded(String property) {
        int index = subCollectionIndex(property);
        return index < 0 || this.loaded[index];
    }

    /**
     * Loads all sub-collections of this entity that are not loaded yet. Does nothing when there is
     * no loaded bookkeeping or the parent has lazy loading switched off.
     *
     * @param parent               entity used to resolve parent references
     * @param allowLoadFromStorage whether sub-collections may be queried from storage when they
     *                             are not available as tracked sub-entities
     */
    public void load(MapExt parent, boolean allowLoadFromStorage) {
        if (this.loaded == null || parent.isLazyLoadOff()) {
            return;
        }

        String[] subColProps = getModel().getSubCollectionProperties();
        if (subColProps == null) {
            return;
        }

        for (var prop : subColProps) {
            load(prop, parent, allowLoadFromStorage);
        }
    }

    /**
     * Loads one sub-collection property, allowing the storage lookup; see
     * {@link #load(String, MapExt, boolean)}.
     *
     * @param property sub-collection property name
     * @param parent   entity used to resolve parent references
     * @return {@code true} when the load ran, {@code false} when the property was unknown or
     * already loaded
     */
    public boolean load(String property, MapExt parent) {
        return load(property, parent, true);
    }

    /**
     * Loads one sub-collection property and marks it loaded.
     *
     * <p>Note: the property is marked loaded even when the load itself does nothing - e.g. when
     * the storage lookup is not allowed (the empty container created on the way is removed
     * again).
     *
     * @param property             sub-collection property name
     * @param parent               entity used to resolve parent references
     * @param allowLoadFromStorage whether the sub-collection may be queried from storage when it is
     *                             not available as tracked sub-entities
     * @return {@code true} when the load ran, {@code false} when the property was unknown or
     * already loaded
     */
    public boolean load(String property, MapExt parent, boolean allowLoadFromStorage) {
        int index = subCollectionIndex(property);
        if (index < 0 || this.loaded[index]) {
            return false;
        }

        DslModelItem item = getModel().selectOne(property);
        boolean resultLoaded = loadItem(property, item, parent, allowLoadFromStorage);
        this.loaded[index] = true;
        return resultLoaded;
    }

    /**
     * Dispatches one sub-collection property by its model shape: array, map of additional-
     * properties objects, or plain object sub-collection.
     *
     * @param property             property name
     * @param item                 property model item
     * @param parent               entity used to resolve parent references
     * @param allowLoadFromStorage whether the storage lookup is allowed
     * @return the lane's load result
     */
    private boolean loadItem(String property, DslModelItem item, MapExt parent, boolean allowLoadFromStorage) {
        if (item instanceof DslArray) {
            return loadArraySubCollections(property, (DslArray) item, parent, allowLoadFromStorage);
        }
        if (isAdditionalPropertiesObject(item)) {
            return loadMapSubCollections(property, (DslObject) item, parent, allowLoadFromStorage);
        }
        return loadObjectSubCollections(property, item, parent, allowLoadFromStorage);
    }

    /**
     * True for an object model without its own sub-collection whose additional properties are
     * modelled as an object or one-of node (a map-shaped sub-collection).
     *
     * @param item model item to test
     * @return {@code true} for a map-shaped sub-collection model
     */
    private static boolean isAdditionalPropertiesObject(DslModelItem item) {
        if (!(item instanceof DslObject) || ((DslObject) item).getSubCollection() != null) {
            return false;
        }
        DslModelItem additional = ((DslObject) item).getAdditionalProperties();
        return additional instanceof DslObject || additional instanceof DslOneOf;
    }

    /**
     * Builds the parent reference used to query a sub-collection: the value of the model's single
     * parent id property, or a key map of all parent values (null values skipped).
     *
     * <p>In the multi-parent branch the key is the {@code parentIdName} when defined (even when
     * the value was found through the property id fallback), otherwise the property id. A single
     * missing parent value yields {@code null}; multiple parent properties without any value
     * yield an empty map.
     *
     * @param entity entity providing the FK values
     * @param model  model whose parent id properties are resolved
     * @return parent reference value or key map, {@code null} without parent properties
     */
    public static Object getEntityParentRef(Map entity, DslObject model) {
        List<DslProperty> parentProps = model.getParentIdProperties();
        if (parentProps == null) {
            return null;
        }

        if (parentProps.size() == 1) {
            Object val = resolveParentRefValue(entity, parentProps.getFirst());

            // QUIRK: special case to support multi type parent ref like _events
            if ( val == null && entity instanceof MapExt)
                return ((MapExt)entity).getItemId();
            return val;
        }

        Map<String, Object> trackedFk = new LinkedHashMap<>();
        for (var prop : parentProps) {
            Object val = resolveParentRefValue(entity, prop);
            if (val == null) {
                continue;
            }
            // QUIRK: key is always parentIdName, even when the value came from propertyId
            trackedFk.put(parentRefKey(prop), val);
        }
        return trackedFk;
    }

    /**
     * Key used for a parent reference value: {@code parentIdName} when defined, else the property
     * id.
     *
     * @param prop parent id property
     * @return the map key for the property's value
     */
    private static String parentRefKey(DslProperty prop) {
        return prop.getParentIdName() == null ? prop.getPropertyId() : prop.getParentIdName();
    }

    /**
     * Resolves one parent reference value: the {@code parentIdName} entry first, the property id
     * entry as fallback.
     *
     * @param entity entity map providing the FK values
     * @param prop   parent id property
     * @return the resolved value, or {@code null} when neither entry is set
     */
    private static Object resolveParentRefValue(Map entity, DslProperty prop) {
        //case get property from parent entity
        Object val = entity.get(parentRefKey(prop));
        if (val != null )
            return val;

        //case get property from child entity when parentIdName is different/set from propertyId
        if ( val == null && prop.getParentIdName() != null ) {
            val = entity.get(prop.getPropertyId());
        }

        return val;
    }

    /**
     * Collaborators of one sub-collection load.
     *
     * @param clientFactory storage client factory
     * @param mapper        document-to-entity mapper
     * @param ctx           current transaction context
     */
    private record LoadSession(CoreClientFactory clientFactory,
                               MapperTraverse mapper,
                               TransactionContext ctx) {

        /**
         * Opens a session with the mapper and transaction context of the given client factory.
         *
         * @param clientFactory storage client factory
         */
        private LoadSession(CoreClientFactory clientFactory) {
            this(clientFactory, clientFactory.getEntityMapper(), clientFactory.tctx());
        }
    }

    /**
     * Loads one sub-collection and hands every loaded record to the closure.
     *
     * <p>Only models carrying a sub-collection are loaded. Tracked sub-entities are taken from the
     * entity manager; when nothing is tracked the records are queried from storage, but only if
     * {@code allowLoadFromStorage} is set.
     *
     * @param item                 object model carrying the sub-collection
     * @param allowLoadFromStorage whether records may be queried from storage when they are not
     *                             available as tracked sub-entities
     * @param parent               entity used to resolve parent references
     * @param closure              receives each loaded record
     * @return {@code true} when loading ran, {@code false} when the model has no sub-collection or
     * the storage lookup was needed but not allowed
     */
    // Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
    public boolean loadSubCollection(DslObject item, boolean allowLoadFromStorage, MapExt parent, Consumer<MapExt> closure) {
        if (item.getSubCollection() == null) {
            return false;
        }
        LoadSession session = new LoadSession(getClientFactory());
        if (session.ctx().getEntityManager().isTrackedSubEntities()) {
            return loadTrackedSubEntities(item, parent, closure, session);
        }
        if (!allowLoadFromStorage) {
            return false;
        }
        return loadFromStorage(item, parent, closure, session);
    }

    /**
     * Loads a sub-collection from the entity manager's tracked sub-entities.
     *
     * <p>The parent reference is built from the parent entity and merged with the FK values found
     * on this map when it is not the parent itself. Records whose model carries an enum-less
     * one-of id property switch the record model to the arm named by the record's discriminator;
     * note that the resolved model is reused for all remaining records of the batch (kept
     * verbatim).
     *
     * @param item    object model carrying the sub-collection
     * @param parent  entity used to resolve parent references
     * @param closure receives each loaded record
     * @param session load collaborators (client factory, mapper, transaction context)
     * @return {@code true} unless the entity manager reports no tracked storage
     */
    private boolean loadTrackedSubEntities(DslObject item,
                                           MapExt parent,
                                           Consumer<MapExt> closure,
                                           LoadSession session) {
        Object parentRef = mergeParentRef(getEntityParentRef(parent, item), item, parent);
        logBrokenParentRef(item, parentRef);

        List<Map> docs = session.ctx().getEntityManager()
                .getTrackedSubEntities(item.getSubCollection().getName(), parentRef);
        if (docs == null) {
            return true;
        }
        for (var doc : docs) {
            // QUIRK: `item` is re-resolved from the FIRST record and then reused for all
            // remaining records — do NOT turn this into a per-iteration local.
            if (item.getOneOfIdProperty() != null && item.getOneOfIdProperty().getEnumValues() == null) {
                Object discriminator = doc.get(item.getOneOfIdProperty().getPropertyId());
                item = parent.getModel().selectOne(discriminator.toString()).asObject();
            }
            session.mapper().apply(session.ctx(), doc, item);
            closure.accept(create(item, doc, SetModelMode.create, parent.getRootClass()));
        }
        return true;
    }

    /**
     * Merges the FK values of this map into a map-shaped parent reference (when this map is not
     * the parent); non-map references pass through untouched.
     *
     * @param parentRef reference built from the parent entity
     * @param item      object model carrying the sub-collection
     * @param parent    parent entity of the load
     * @return the (possibly merged) parent reference
     */
    private Object mergeParentRef(Object parentRef, DslObject item, MapExt parent) {
        if (!(parentRef instanceof Map) || parent == this) {
            return parentRef;
        }
        Object selfRef = getEntityParentRef(this, item);
        if (selfRef instanceof Map) {
            ((Map) parentRef).putAll((Map) selfRef);
        }
        return parentRef;
    }

    /**
     * Logs an error for a missing parent reference or for null components of a map-shaped one.
     * Uses this map's own model (not the item's), as in the original implementation.
     *
     * @param item      object model carrying the sub-collection
     * @param parentRef parent reference to check
     */
    private void logBrokenParentRef(DslObject item, Object parentRef) {
        // NOTE: uses the MapExt's own `model` field, exactly as the original
        List<DslProperty> parentProps = model.getParentIdProperties();
        if (parentProps == null) {
            return;
        }
        if (parentRef instanceof Map) {
            logNullRefValues(item, (Map<?, ?>) parentRef);
            return;
        }
        if (parentRef == null) {
            log.error(
                    "Parent ref property is null, data are probably not loaded correctly. Check parentId property name or parentIdName are the same. Collection: {} parent ref:{}, property : {}",
                    item.getSubCollection().getName(),
                    parentRef,
                    parentProps.getFirst().getPropertyId()
            );
        }
    }

    /**
     * Logs every null-valued entry of a map-shaped parent reference.
     *
     * @param item      object model carrying the sub-collection
     * @param parentRef parent reference to check
     */
    private static void logNullRefValues(DslObject item, Map<?, ?> parentRef) {
        for (Map.Entry<?, ?> entry : parentRef.entrySet()) {
            if (entry.getValue() != null) {
                continue;
            }
            log.error(
                    "Parent ref property is null, data are probably not loaded correctly. Check parentId property name or parentIdName are the same. Collection: {} parent ref:{}, property : {}",
                    item.getSubCollection().getName(),
                    parentRef,
                    entry.getKey()
            );
        }
    }

    /**
     * Loads a sub-collection directly from the entity storage: queries the sub-collection with the
     * parent filters, converts every flat document to sub-objects, maps it and hands the created
     * record to the closure.
     *
     * @param item    object model carrying the sub-collection
     * @param parent  entity used to resolve parent references
     * @param closure receives each loaded record
     * @param session load collaborators (client factory, mapper, transaction context)
     * @return {@code true} when the query ran
     */
    @SneakyThrows
    private boolean loadFromStorage(DslObject item, MapExt parent, Consumer<MapExt> closure,
                                    LoadSession session) {
        MongoCollection<Document> col =
                session.clientFactory().getCollection(item.getSubCollection().getName(), item);
        List<Bson> filters = buildParentFilters(item, parent);

        try (MongoCursor<Document> cursor = col.find(Filters.and(filters)).iterator()) {
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                DbUtils.convertFlatToSubObjects(doc, item);
                session.mapper().apply(session.ctx(), doc, item);
                closure.accept(MapExt.create(item, doc));
            }
        }
        return true;
    }

    /**
     * Builds one equality filter per parent id property, resolving the FK value from the parent
     * entity and converting it to the property's type.
     *
     * @param item   object model carrying the sub-collection
     * @param parent entity providing the FK values
     * @return the parent filters
     */
    private List<Bson> buildParentFilters(DslObject item, MapExt parent) {
        List<Bson> filters = new ArrayList<>();
        for (var prop : item.getParentIdProperties()) {
            Object parentFk = resolveParentFk(prop, parent, item);
            filters.add(Filters.eq(prop.getPropertyId(), DbUtils.simpleIdConvert(prop.getType(), parentFk)));
        }
        return filters;
    }

    /**
     * Resolves one parent FK value: the {@code parentIdName} entry first, the property id entry
     * next, and for single-FK models the parent entity id as last fallback.
     *
     * @param prop   parent id property
     * @param parent entity providing the FK values
     * @param item   object model carrying the sub-collection
     * @return the resolved FK value, may be {@code null}
     */
    private static Object resolveParentFk(DslProperty prop, MapExt parent, DslObject item) {
        Object parentFk = null;
        if (prop.getParentIdName() != null) {
            parentFk = parent.get(prop.getParentIdName());
        }
        if (parentFk == null) {
            parentFk = parent.get(prop.getPropertyId());
        }
        if (parentFk == null && item.getParentIdProperties().size() == 1) {
            parentFk = parent.getItemId();
        }
        return parentFk;
    }

    /**
     * Loads an array sub-collection into the {@code ListExt} under {@code property}, adding only
     * records whose item id is not present yet; the property is removed again when the list stays
     * empty.
     *
     * <p>For one-of item models every arm is loaded; note that the result is combined with
     * {@code &=} over a locally initialized {@code false}, so that lane returns {@code false}
     * even when records were loaded (kept verbatim).
     *
     * @param property  property name
     * @param array     array model carrying the sub-collection
     * @param parent    entity used to resolve parent references
     * @param allowLoadFromStorage whether the storage lookup is allowed
     * @return the load result, see above
     */
    public boolean loadArraySubCollections(String property, DslArray array, MapExt parent, boolean allowLoadFromStorage) {
        ListExt<MapExt> list = makeList(property);

        DslModelItem items = array.getItems();
        boolean result = false;
        if (items instanceof DslObject) {
            result = loadSubCollection((DslObject) items, allowLoadFromStorage, parent, map -> {
                if (list.lookupId(map.getItemId()) == null) {
                    list.add(map);
                }
            });
        } else if (items instanceof DslOneOf) {
            for (var type : ((DslOneOf) items).getTypes()) {
                result &= loadSubCollection(type, allowLoadFromStorage, parent, map -> {
                    if (list.lookupId(map.getItemId()) == null) {
                        list.add(map);
                    }
                });
            }

        }
        if (list.isEmpty()) {
            remove(property);
        }

        return result;
    }

    /**
     * Loads a map-shaped sub-collection (additional properties modelled as objects) into the
     * {@code MapExt} under {@code property}, keyed by the record item id; the property is removed
     * again when no records arrive.
     *
     * <p>The one-of lane returns {@code false} by the same {@code &=} quirk as
     * {@link #loadArraySubCollections}; records of later arms overwrite earlier ones by item id.
     *
     * @param property  property name
     * @param object    object model carrying the map-shaped sub-collection
     * @param parent    entity used to resolve parent references
     * @param allowLoadFromStorage whether the storage lookup is allowed
     * @return the load result, see above
     */
    public boolean loadMapSubCollections(String property, DslObject object, MapExt parent, boolean allowLoadFromStorage) {
        MapExt base = makeMap(property);
        DslModelItem items = object.getAdditionalProperties();
        boolean result = false;
        if (items instanceof DslObject) {
            result = loadSubCollection((DslObject) items, allowLoadFromStorage, parent, map -> base.put(map.getItemId().toString(), map));
        } else if (items instanceof DslOneOf) {
            for (var type : ((DslOneOf) items).getTypes()) {
                result &= loadSubCollection(type, allowLoadFromStorage, parent, map -> base.put(map.getItemId().toString(), map));
            }
        }

        if (base.isEmpty()) {
            remove(property);
        }

        return result;
    }

    /**
     * Loads an object sub-collection onto the property itself. When the record model carries an
     * enum-less one-of id property, the record is stored under its discriminator VALUE instead of
     * the property name.
     *
     * <p>The one-of lane returns {@code false} by the same {@code &=} quirk as
     * {@link #loadArraySubCollections}; the last arm's record wins.
     *
     * @param property  property name
     * @param items     model item carrying the sub-collection
     * @param parent    entity used to resolve parent references
     * @param allowLoadFromStorage whether the storage lookup is allowed
     * @return the load result, see above
     */
    public boolean loadObjectSubCollections(String property, DslModelItem items, MapExt parent, boolean allowLoadFromStorage) {
        boolean result = false;
        if (items instanceof DslObject) {
            result = loadSubCollection((DslObject) items, allowLoadFromStorage, parent, map -> {
                DslObject mapModel = map.getModel();
                String targetProperty = property;
                if (mapModel.getOneOfIdProperty() != null && mapModel.getOneOfIdProperty().getEnumValues() == null) {
                    targetProperty = map.get(mapModel.getOneOfIdProperty().getPropertyId()).toString();
                }
                put(targetProperty, map);
            });
        } else if (items instanceof DslOneOf) {
            for (var type : ((DslOneOf) items).getTypes()) {
                result &= loadSubCollection(type, allowLoadFromStorage, parent, map -> put(property, map));
            }
        }
        return result;
    }

    /**
     * Returns the application's storage client factory.
     *
     * @return the client factory
     */
    public CoreClientFactory getClientFactory() {
        return ApplicationEnvironment.getClientFactory();
    }

    /**
     * Creates an empty instance with the same model; the loaded bookkeeping is not copied.
     *
     * @return the empty instance
     */
    @Override
    public MapExt createEmpty() {
        return new MapExt(getModel());
    }

    /**
     * Creates an empty instance with the same model, a copy of the loaded flags and the same
     * lazy-load switch; content is not copied.
     *
     * @return the empty clone
     */
    public MapExt cloneEmptyMap() {
        MapExt result = createEmpty();
        boolean[] tmpLoaded = getLoaded();
        if (tmpLoaded != null) {
            result.setLoaded(Arrays.copyOf(tmpLoaded, tmpLoaded.length));
        }
        result.setLazyLoadOff(isLazyLoadOff());
        return result;
    }

    /**
     * Returns the entity identity: the entity id property when defined, the single item id value,
     * or a key map of item ids for composite ids; {@code null} for keyless models. Parent
     * references are not included (unlike {@link #getUniqueId}).
     *
     * @return the identity value or key map, {@code null} without id properties
     */
    public Object getIdentity() {
        DslObject entityModel = getModel();
        if (entityModel.getEntityIdProperty() != null) {
            return get(entityModel.getEntityIdProperty().getPropertyId());
        }

        if (entityModel.getItemIdProperties() != null) {
            if (entityModel.getItemIdProperties().size() == 1) {
                return get(entityModel.getItemIdProperties().getFirst().getPropertyId());
            } else {
                Map result = new LinkedHashMap();
                for (var itemIdProp : entityModel.getItemIdProperties()) {
                    result.put(itemIdProp.getPropertyId(), get(itemIdProp.getPropertyId()));
                }
                return result;
            }
        }
        return null;
    }

    /**
     * Appends a map to the list reached by a dot path over object properties.
     *
     * <p>The walk creates missing intermediate object nodes and descends mid-path arrays by
     * matching the incoming map's item id against stored items (an array that does not contain
     * that id breaks the walk). Only a path whose LAST segment is an array property can succeed:
     * the map is appended there when no item with the same item id exists yet - duplicates are
     * rejected, not merged.
     *
     * <p>Established side effects are preserved: intermediate containers created on the way stay
     * behind even when the walk fails, and the appended {@code MapExt} is stored without
     * re-validation of its keys against the item model.
     *
     * @param path dot path of objects ending in an array property
     * @param map  item to append
     * @return {@code true} when the item was appended
     */
    public boolean addMap(String path, MapExt map) {
        List<String> pathList = StringUtils.split(path, ".");
        MapExt parent = this;
        ListExt<MapExt> list = null;
        int i = 1;
        for (String propName : pathList) {
            DslModelItem propModel = parent.getModel().selectOne(propName);
            if (propModel instanceof DslProperty) {
                return false; // case simple property = not supported
            }
            if (propModel instanceof DslObject) {
                parent = parent.makeMap(propName);
                i++;
                continue;
            }

            list = listOrDefault(parent, propName);
            if (list == null) {
                return false;
            }

            parent = findListItem(list, map);
            if (parent == null) {
                break;
            }
            i++;
        }

        if (i != pathList.size()) {
            return false;  // did not find/create the whole path
        }
        list.addMap(map);
        return true;
    }

    /**
     * Returns the {@code ListExt} stored under the property (creating an empty one when absent),
     * or {@code null} when the property holds another value.
     *
     * @param parent   map holding the property
     * @param propName property name
     * @return the list, or {@code null} for a non-list value
     */
    private ListExt<MapExt> listOrDefault(MapExt parent, String propName) {
        Object val = parent.get(propName);
        if (val instanceof ListExt) {
            return (ListExt<MapExt>) val;
        }
        if (val == null) {
            return parent.makeList(propName);
        }
        return null;
    }

    /**
     * Looks the incoming map's item id up in the list, using the list's item model (the first arm
     * for one-of arrays).
     *
     * @param list list to search
     * @param map  incoming item whose id is matched
     * @return the matching item, or {@code null}
     */
    private MapExt findListItem(ListExt<MapExt> list, MapExt map) {
        DslObject objModel = listItemModel(list.getModel());
        return list.lookupId(itemId(objModel, map));
    }

    /**
     * Returns the object model of the list items - the object model itself, the first arm of a
     * one-of array, or {@code null} for other item models (the following lookup then fails, as in
     * the original implementation).
     *
     * @param items item model of the list
     * @return item object model, or {@code null}
     */
    private static DslObject listItemModel(DslModelItem items) {
        if (items instanceof DslObject) {
            return (DslObject) items;
        }
        if (items instanceof DslOneOf) {
            return ((DslOneOf) items).getTypes().getFirst();
        }
        return null;   // preserves the original NPE for non-object/non-oneOf item models
    }

    /**
     * Samples the item id of a map against the item model: the single id value, or a map of all
     * id properties.
     *
     * @param objModel item model defining the id properties
     * @param map      map to sample
     * @return the item id value or key map
     */
    private static Object itemId(DslObject objModel, MapExt map) {
        List<DslProperty> idProps = objModel.getItemIdProperties();
        if (idProps.size() == 1) {
            return map.get(idProps.getFirst().getPropertyId());
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (var prop : idProps) {
            result.put(prop.getPropertyId(), map.get(prop.getPropertyId()));
        }
        return result;
    }

    public boolean isLazyLoadOff() {
        return this.lazyLoadOff;
    }

    public boolean getLazyLoadOff() {
        return this.lazyLoadOff;
    }
}
