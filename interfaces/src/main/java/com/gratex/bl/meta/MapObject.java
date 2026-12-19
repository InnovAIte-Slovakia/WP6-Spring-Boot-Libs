// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.meta;

import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.model.EntityModel;
import com.gratex.bl.object.MapExt;
import com.gratex.bl.object.SetModelMode;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A {@link Map} view of a model-backed object, combining the accessors generated in its
 * {@link IMeta} implementation with any additional, non-modelled properties.
 *
 * <p>Modelled reads and writes are delegated to {@code IMeta}, so property names, types and value
 * conversions follow the entity model. Names that are not modelled are kept in the optional
 * {@link #getAdditionalProperties() additional property map}. This makes the object usable both as
 * a modelled entity and as a generic string-keyed map.
 *
 * <p><b>Null handling.</b> A {@code null} value is treated as <em>absent</em>: {@link #containsKey},
 * {@link #keySet()}, {@link #values()}, {@link #entrySet()}, {@link #size()} and {@link #isEmpty()}
 * ignore null-valued properties. This deliberately differs from the general {@link Map} contract,
 * where a key mapped to {@code null} is still present.
 *
 * <p>The class is not thread-safe. The additional-property map is allocated lazily on the first
 * {@link #setAdditionalProperty(String, Object)} call.
 */
public class MapObject extends MapExt {

    /** Generated accessor implementation; {@code null} is never stored here. */
    private final IMeta meta;

    /** Root class of the model, or {@code null} for a modelless object. */
    private final Class<? extends MapObject> rootClass;

    /** Non-modelled properties, allocated lazily; may be {@code null} when none were set. */
    private LinkedHashMap<String, Object> additionalProperties = null;

    /**
     * Creates an instance bound to the given model and resolves the {@link IMeta} implementation
     * for the concrete class.
     *
     * @param model entity model; may be {@code null} for a modelless object
     */
    public MapObject(DslObject model) {
        this(model, null);
    }

    /**
     * Creates an instance bound to the given model, using the supplied {@link IMeta} implementation.
     *
     * @param model entity model; may be {@code null} for a modelless object
     * @param meta  accessor implementation to use; when {@code null}, it is resolved for the
     *              concrete class
     */
    public MapObject(DslObject model, IMeta meta) {
        super(model);
        this.meta = meta == null ? MetaCompiler.meta(this.getClass()) : meta;
        this.rootClass = model == null ? null : model.getJavaRootClass();
    }

    /**
     * Creates an instance from a model bean class and initial content.
     *
     * @param modelBeanClass entity model bean class
     * @param value          initial content; may be {@code null} for an empty instance
     */
    public MapObject(Class<? extends EntityModel> modelBeanClass, Map value) {
        this(modelBeanClass, null, value);
    }

    /**
     * Creates an instance from a model bean class, an optional model path and initial content.
     *
     * @param modelBeanClass entity model bean class
     * @param path           model path to descend to; {@code null} keeps the root model
     * @param value          initial content; may be {@code null} for an empty instance
     */
    public MapObject(Class<? extends EntityModel> modelBeanClass, String path, Map value) {
        super(null);
        BeanCache.IMetaEntityModel c = BeanCache.meta(this.getClass(), modelBeanClass);
        DslObject model = c.entityModel.getModel();
        this.rootClass = model.getJavaRootClass();
        if (path != null) {
            model = model.pathItems(path).asObject();
        }

        this.meta = c.iMeta;
        if (value == null) {
            setModel(model);
            initLoaded();
        } else {
            setModel(model, SetModelMode.create, new LinkedList<>(), value);
        }
    }

    /**
     * Resolves an entity model bean class by its fully qualified binary name.
     *
     * @param c fully qualified binary class name (for example {@code com.example.FooModel}); must
     *          not be {@code null}
     * @return the resolved class, guaranteed to be an {@link EntityModel} type
     * @throws IllegalStateException    when the class cannot be found
     * @throws IllegalArgumentException when the class is not an {@link EntityModel}
     */
    protected static Class<? extends EntityModel> modelBeanClass(String c) {
        try {
            return Class.forName(c).asSubclass(EntityModel.class);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("model bean class not found: " + c, e);
        } catch (ClassCastException e) {
            throw new IllegalArgumentException("model bean class is not an EntityModel: " + c, e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * @return the root class of the model, or {@code null} for a modelless object
     */
    @Override
    public Class<? extends MapObject> getRootClass() {
        return rootClass;
    }

    /**
     * Returns the map holding non-modelled properties.
     *
     * <p>The map is live and mutable and may be {@code null} when no additional property has been
     * set. Prefer {@link #setAdditionalProperty(String, Object)} and the map operations on this
     * object so writes stay consistent with the model.
     *
     * @return the additional-property map, or {@code null} when none were set
     */
    public LinkedHashMap<String, Object> getAdditionalProperties() {
        return additionalProperties;
    }

    /**
     * Stores a non-modelled property, allocating the additional-property map on first use.
     *
     * @param prop property name
     * @param v    value; may be {@code null}
     * @return the previous value associated with {@code prop}, or {@code null}
     */
    public Object setAdditionalProperty(String prop, Object v) {
        if (additionalProperties == null) {
            additionalProperties = new LinkedHashMap<>();
        }
        return additionalProperties.put(prop, v);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The entries are the modelled and additional properties whose value is not {@code null}.
     */
    @Override
    public Set<Map.Entry<String, Object>> entrySet() {
        return new MetaSet(this, meta);
    }

    /**
     * {@inheritDoc}
     *
     * @return the previous value, or {@code null} when the property was absent
     */
    @Override
    public Object put(String key, Object value) {
        return meta.replace(this, key, value);
    }

    /**
     * {@inheritDoc}
     *
     * @return the property value, or {@code null} when absent or when {@code key} is not a
     *         {@link String}
     */
    @Override
    public Object get(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        return meta.getValue(this, (String) key);
    }

    /**
     * {@inheritDoc}
     *
     * @return the property value, or {@code defaultValue} when the property is absent or when
     *         {@code key} is not a {@link String}
     */
    @Override
    public Object getOrDefault(Object key, Object defaultValue) {
        if (!(key instanceof String)) {
            return defaultValue;
        }
        Object v = meta.getValue(this, (String) key);
        return v == null ? defaultValue : v;
    }

    /**
     * Removes a property.
     *
     * <p>A modelled property is set to {@code null}; an additional property is dropped from the
     * {@link #getAdditionalProperties() additional map}.
     *
     * @param key property name; a non-{@link String} key is ignored
     * @return the previous value, or {@code null} when the property was absent
     */
    @Override
    public Object remove(Object key) {
        if (!(key instanceof String k)) {
            return null;
        }
        Object old = meta.getValue(this, k);
        if (old != null) {
            meta.setValue(this, k, null);
        }
        if (additionalProperties != null) {
            additionalProperties.remove(k);
        }
        return old;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return meta.isEmpty(this);
    }

    /**
     * {@inheritDoc}
     *
     * @return the number of non-null properties
     */
    @Override
    public int size() {
        return meta.size(this);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} when the property is present and its value is not {@code null}
     */
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        return meta.getValue(this, (String) key) != null;
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code true} when a non-null property has the given value; a {@code null} argument
     *         always returns {@code false}
     */
    @Override
    public boolean containsValue(Object value) {
        if (value == null) {
            return false;
        }
        return meta.containsValue(this, value);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The set contains only names whose value is not {@code null}.
     */
    @Override
    public Set<String> keySet() {
        return new MetaKeySet(this, meta);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The collection contains only non-null values.
     */
    @Override
    public Collection<Object> values() {
        return new MetaValues(this, meta);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void forEach(BiConsumer<? super String, ? super Object> action) {
        meta.forEach(this, action);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void replaceAll(BiFunction<? super String, ? super Object, ?> function) {
        meta.replaceAll(this, function);
    }

    /**
     * Replaces the value only when it currently equals {@code oldValue}.
     *
     * @return {@code true} when the value was replaced
     */
    @Override
    public boolean replace(String key, Object oldValue, Object newValue) {
        return meta.replace(this, key, oldValue, newValue);
    }

    /**
     * Replaces the value unconditionally.
     *
     * @return the previous value, or {@code null} when the property was absent
     */
    @Override
    public Object replace(String key, Object value) {
        return meta.replace(this, key, value);
    }

    /**
     * Copies every entry of {@code m} into this object through {@link IMeta#setValue}.
     *
     * @param m entries to copy
     */
    @Override
    public void putAll(Map<? extends String, ?> m) {
        for (Map.Entry<? extends String, ?> e : m.entrySet()) {
            meta.setValue(this, e.getKey(), e.getValue());
        }
    }

    /**
     * Sets the value only when the property is currently absent.
     *
     * @return the current value, or {@code null} when it was absent and has been set
     */
    @Override
    public Object putIfAbsent(String key, Object value) {
        return meta.putIfAbsent(this, key, value);
    }

    /**
     * Removes the property only when it is currently mapped to {@code value}.
     *
     * <p>A {@code null} value is treated as absent, so it never matches.
     *
     * @return {@code true} when the property was removed
     */
    @Override
    public boolean remove(Object key, Object value) {
        if (!(key instanceof String k)) {
            return false;
        }
        Object old = meta.getValue(this, k);
        if (old == null || !Objects.equals(old, value)) {
            return false;
        }
        meta.setValue(this, k, null);
        if (additionalProperties != null) {
            additionalProperties.remove(k);
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object computeIfAbsent(String key, Function<? super String, ?> mappingFunction) {
        return meta.computeIfAbsent(this, key, mappingFunction);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object computeIfPresent(String key, BiFunction<? super String, ? super Object, ?> remappingFunction) {
        return meta.computeIfPresent(this, key, remappingFunction);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object compute(String key, BiFunction<? super String, ? super Object, ?> remappingFunction) {
        return meta.compute(this, key, remappingFunction);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object merge(String key, Object value, BiFunction<? super Object, ? super Object, ?> remappingFunction) {
        return meta.merge(this, key, value, remappingFunction);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Modelled properties are set to {@code null} and the additional-property map is cleared.
     */
    @Override
    public void clear() {
        meta.clear(this);
    }

    /**
     * Creates a new, empty instance of the same concrete class.
     *
     * <p>The class must expose an accessible no-argument constructor; generated entity classes do
     * so through their {@code FooEntity(Map map = null)} constructor.
     *
     * @return a new empty instance
     * @throws IllegalStateException when the class cannot be instantiated this way
     */
    @Override
    public MapExt createEmpty() {
        try {
            return getClass().getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("cannot create an empty " + getClass().getName(), e);
        }
    }

    /**
     * Returns a diagnostic representation.
     *
     * <p>For a model-bound object with an id property, this is {@code <class>(<id>)}; otherwise it
     * falls back to the regular map representation.
     *
     * @return the diagnostic string
     */
    @Override
    public String toString() {
        DslObject model = getModel();
        if (model == null) {
            return super.toString();
        }

        String id = model.getPropertyId();
        if (id == null) {
            return super.toString();
        }

        return this.getClass().getName() + "(" + get(id) + ")";
    }
}
