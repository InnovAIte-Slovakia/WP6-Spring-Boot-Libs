// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.object;

import com.gratex.bl.database.CreateEmpty;
import com.gratex.bl.dsl.DslArray;
import com.gratex.bl.dsl.DslModelItem;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslOneOf;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.meta.MapObject;
import com.gratex.bl.util.FastUtils;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Model-aware {@link LinkedList} of {@link MapExt} items - the runtime representation of a GDF3
 * sub-collection.
 *
 * <p>Each list is bound to a {@link DslModelItem} (an object, a one-of or an array's item model)
 * that drives the conversion of raw map content into modelled {@link MapExt} children. The
 * collection constructors run in {@link SetModelMode#validate validate} mode; the explicit-mode
 * constructors and {@link #init} accept any {@link SetModelMode}.
 *
 * <p>Above {@value #LOOKUP_SIZE} items the list maintains a lazily built {@code itemId} index
 * ({@link #lookupId}) that turns id lookups into map access. Add and remove operations update the
 * index on a best-effort basis; several deliberate or historical quirks of that bookkeeping are
 * documented on the individual members and pinned by {@code ListExtTest}.
 *
 * <p>The list is mutable and not thread-safe; {@code null} content and modelless items are allowed
 * in the same places the underlying {@link MapExt} allows them.
 *
 * @param <T> type of the modelled items held by this list
 */
@Getter
@Setter
public class ListExt<T extends MapExt> extends LinkedList<T> implements ObjectExt, CreateEmpty<ListExt> { // NOPMD - aggregate size metrics of a central List-like type; method-level rules stay active

    private static final int LOOKUP_SIZE = 5;

    /**
     * Model of the list items; {@code null} for a modelless list.
     */
    private DslModelItem model;
    /**
     * Lazy {@code itemId} to item index; {@code null} while not built (at most {@value #LOOKUP_SIZE}
     * items or after an index reset).
     */
    private Map<Object, T> lookupItemId;
    /**
     * Named legacy lookup cache; never initialized by this class, only exposed for
     * {@link #refresh} and tests.
     */
    private Map<String, Map<Object, T>> lookups;
    /**
     * Root model class used to instantiate generated natives for created children; {@code null}
     * for plain {@link MapExt} items.
     */
    private Class<? extends MapObject> rootClass;

    /**
     * Creates an empty list bound to the item model of the given array.
     *
     * @param model array model whose {@link DslArray#getItems() item model} is attached
     */
    public ListExt(DslArray model) {
        this.model = model.getItems();
    }

    /**
     * Creates an empty list bound to the given object model.
     *
     * @param model object model to attach
     */
    public ListExt(DslObject model) {
        this.model = model;
    }

    /**
     * Creates an empty list bound to the given one-of model.
     *
     * @param model one-of model to attach
     */
    public ListExt(DslOneOf model) {
        this.model = model;
    }

    /**
     * Creates a list bound to the object model and fills it with the given raw items in
     * {@link SetModelMode#validate validate} mode.
     *
     * @param model      object model to attach
     * @param collection raw items to convert and adopt; only read, never modified
     */
    public ListExt(DslObject model, Collection<? extends Map> collection) {
        this(model, collection, SetModelMode.validate);
    }

    /**
     * Creates a list bound to the one-of model and fills it with the given raw items in
     * {@link SetModelMode#validate validate} mode.
     *
     * @param model      one-of model to attach
     * @param collection raw items to convert and adopt; only read, never modified
     */
    public ListExt(DslOneOf model, Collection<? extends Map> collection) {
        this(model, collection, SetModelMode.validate);
    }

    /**
     * Creates a list bound to the array's item model and fills it with the given raw items in
     * {@link SetModelMode#validate validate} mode.
     *
     * @param model      array model whose item model is attached
     * @param collection raw items to convert and adopt; only read, never modified
     */
    public ListExt(DslArray model, Collection<? extends Map> collection) {
        this(model, collection, SetModelMode.validate);
    }

    /**
     * Creates an empty list bound to the array's item model and records the root class used to
     * instantiate generated natives for children created later.
     *
     * @param model     array model whose item model is attached
     * @param rootClass root model class for created children, may be {@code null}
     */
    public ListExt(DslArray model, Class<? extends MapObject> rootClass) {
        this(model);
        setRootClass(rootClass);
    }

    /**
     * Creates a list bound to the object model and fills it with the given raw items in the given
     * mode.
     *
     * @param model      object model to attach
     * @param collection raw items to convert and adopt; only read, never modified
     * @param mode       reconciliation mode for the conversion
     */
    public ListExt(DslObject model, Collection<? extends Map> collection, SetModelMode mode) {
        List<? extends Map> list = collection instanceof List
                ? (List<? extends Map>) collection
                : new ArrayList<>(collection);

        init(model, list, mode, new ArrayList<>());
    }

    /**
     * Creates a list bound to the one-of model and fills it with the given raw items in the given
     * mode, resolving the one-of arm per item.
     *
     * @param model      one-of model to attach
     * @param collection raw items to convert and adopt; only read, never modified
     * @param mode       reconciliation mode for the conversion
     */
    public ListExt(DslOneOf model, Collection<? extends Map> collection, SetModelMode mode) {
        List<? extends Map> list = collection instanceof List
                ? (List<? extends Map>) collection
                : new ArrayList<>(collection);

        init(model, list, mode, new ArrayList<>());
    }

    /**
     * Creates a list bound to the array's item model and fills it with the given raw items in the
     * given mode.
     *
     * @param model      array model whose item model is attached
     * @param collection raw items to convert and adopt; only read, never modified
     * @param mode       reconciliation mode for the conversion
     */
    public ListExt(DslArray model, Collection<? extends Map> collection, SetModelMode mode) {
        List<? extends Map> list = collection instanceof List
                ? (List<? extends Map>) collection
                : new ArrayList<>(collection);

        init(model.getItems(), list, mode, new ArrayList<>());
    }

    /**
     * Binds the list to the model and converts the given raw items into modelled children.
     *
     * <p>The items are converted through {@link #setModel} and appended to this list; the source
     * list is only read. The model is attached after the conversion, so the binding also applies
     * when the items are empty. A {@code null} path is replaced with an empty list.
     *
     * @param model model to attach
     * @param list  raw items to convert and append
     * @param mode  reconciliation mode for the conversion
     * @param path  property path prefix used in error messages and child conversion, may be
     *              {@code null}
     */
    public void init(DslModelItem model, List<? extends Map> list, SetModelMode mode, List<String> path) {
        if (path == null) {
            path = new ArrayList<>();
        }

        setModel((List<Map>) list, model, mode, path);
        this.model = model;
    }

    /**
     * Re-binds the given items to the model, converting raw maps into modelled children.
     *
     * <p>Re-binding to the same model instance or binding a {@link DslProperty} is a no-op. When
     * {@code list} is this list the items are replaced in place, otherwise the converted children
     * are appended to this list.
     *
     * @param list  items to reconcile with the model
     * @param model model to attach to the items
     * @param mode  reconciliation mode
     * @param path  property path prefix used in error messages and child conversion
     */
    public void setModel(List<Map> list, DslModelItem model, SetModelMode mode, List<String> path) {
        if (model == this.getModel()) {
            return;
        }

        this.model = model;

        if (model instanceof DslProperty) {
            return;
        }

        for (int i = 0; i < list.size(); i++) {
            Map item = list.get(i);
            setModelItem(list, i, item, new ItemContext(resolveItemModel(model, item), mode, path));
        }
    }

    /**
     * Model context of one item conversion.
     *
     * @param model item model resolved for the item
     * @param mode  reconciliation mode
     * @param path  property path prefix used in error messages and child conversion
     */
    private record ItemContext(DslModelItem model,
                               SetModelMode mode,
                               List<String> path) {
    }

    /**
     * Reconciles the item at {@code index}: an existing {@link MapExt} is re-modelled in place and
     * appended when it comes from an external list, a raw map is converted through
     * {@link MapExt#create} and either replaces the item in place or is appended.
     *
     * @param list  items being reconciled
     * @param index position of the item to reconcile
     * @param item  item being reconciled
     * @param ctx   model context of the item
     */
    private void setModelItem(List<Map> list, int index, Map item, ItemContext ctx) {
        if (item instanceof MapExt) {
            ((MapExt) item).setModel(ctx.model().asObject(), ctx.mode(), ctx.path(), null);
            if (list != (Object) this) {
                this.add((T) item);
            }
            return;
        }

        MapExt created = MapExt.create(ctx.model(), item, ctx.mode(), rootClass, ctx.path());
        if (list == (Object) this) {
            list.set(index, created);
        } else {
            this.add((T) created);
        }
    }

    /**
     * Resolves the item model: the model itself, or the arm selected by the item's discriminator
     * when the model is a one-of.
     *
     * @param model model of the list items
     * @param item  item being reconciled
     * @return the model to bind to the item
     */
    private static DslModelItem resolveItemModel(DslModelItem model, Map item) {
        if (model instanceof DslOneOf) {
            return ((DslOneOf) model).findType(item);
        }
        return model;
    }

    /**
     * Detaches the model ({@code null}s it). Content and the lookup index are left untouched.
     */
    public void resetModel() {
        this.model = null;
    }

    /**
     * Creates a list bound to the array model and fills it with the given items - the factory
     * counterpart of {@link #init}, mirroring the root class and path context of
     * {@link MapExt#create}.
     *
     * @param <T>       type of the modelled items held by the list
     * @param model     array model of the list
     * @param list      raw items to convert and adopt
     * @param mode      reconciliation mode
     * @param rootClass root model class used to instantiate generated natives
     * @param path      property path prefix used in error messages and child conversion
     * @return the populated list
     */
    @SuppressWarnings("PMD.ExcessiveParameterList")
    public static <T extends MapExt> ListExt<T> create(DslArray model, List<? extends Map> list, SetModelMode mode, Class<? extends MapObject> rootClass, List<String> path) {
        ListExt<T> result = new ListExt<T>((DslObject) null);
        result.setRootClass(rootClass);
        result.init(model.getItems(), list, mode, path);
        return result;
    }

    /**
     * {@inheritDoc}
     *
     * <p>The item's {@code itemId} is registered in the lookup index before the item is appended.
     */
    @Override
    public boolean add(T mapExt) {
        addLookupId(mapExt);
        return super.add(mapExt);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The element's {@code itemId} is registered in the lookup index before the element is
     * inserted.
     */
    @Override
    public void add(int index, T element) {
        addLookupId(element);
        super.add(index, element);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The item's {@code itemId} is registered in the lookup index before the item is inserted.
     */
    @Override
    public void addFirst(T mapExt) {
        addLookupId(mapExt);
        super.addFirst(mapExt);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The item's {@code itemId} is registered in the lookup index before the item is appended.
     */
    @Override
    public void addLast(T mapExt) {
        addLookupId(mapExt);
        super.addLast(mapExt);
    }

    /**
     * Registers the item's {@code itemId} in the lookup index.
     *
     * <p>Below {@value #LOOKUP_SIZE} items (counted before this addition) nothing happens and the
     * item is found by the linear scan. Otherwise, the index is built if needed and the id is put
     * into it; items without a {@code itemId} are skipped. The index therefore starts with the
     * addition that brings the list to {@value #LOOKUP_SIZE} items.
     *
     * @param item item being added, may have a {@code null} id
     */
    public void addLookupId(T item) {
        if (size() < LOOKUP_SIZE) {
            return;
        }
        initLookupId();
        Object itemId = item.getItemId();
        if (itemId != null) {
            lookupItemId.put(itemId, item);
        }
    }

    /**
     * Builds the {@code itemId} index from the current content when it does not exist yet; an
     * existing index is kept as is. Items without a {@code itemId} are skipped.
     */
    public void initLookupId() {
        if (lookupItemId != null) {
            return;
        }

        lookupItemId = new LinkedHashMap<>();
        for (T item : this) {
            T mapExt = item;
            Object itemId = mapExt.getItemId();
            if (itemId != null) {
                lookupItemId.put(itemId, mapExt);
            }
        }
    }

    /**
     * Discards the whole {@code itemId} index; the next lookup rebuilds it from the content.
     */
    public void removeLookupIds() {
        lookupItemId = null;
    }

    /**
     * Removes the lookup entry of the element at the given index.
     *
     * <p>The element is read with {@link #get(int)}, so an out-of-range index throws
     * {@link IndexOutOfBoundsException}. When no index exists this is a no-op.
     *
     * @param index position of the element whose id is removed from the index
     */
    public void removeLookupId(int index) {
        removeLookupId(get(index));
    }

    /**
     * Removes the lookup entry of the given item.
     *
     * <p>When no index exists this is a no-op. QUIRK: when the list has at most
     * {@code LOOKUP_SIZE + 1} items the whole index is discarded instead of removing the single
     * entry, so the next lookup falls back to the linear scan.
     *
     * @param item item whose id is removed from the index
     */
    public void removeLookupId(T item) {
        if (lookupItemId == null) {
            return;
        }
        if (size() <= LOOKUP_SIZE + 1) {
            lookupItemId = null;
            return;
        }
        lookupItemId.remove(item.getItemId());
    }

    /**
     * Finds an item by its {@code itemId}.
     *
     * <p>A {@code null} key or an empty list yields {@code null}. Above {@value #LOOKUP_SIZE}
     * items the index is built when missing. QUIRK: once the index exists it is trusted without a
     * revalidation or scan fallback, so a stale index can hide recently changed ids.
     *
     * @param key {@code itemId} to find, may be {@code null}
     * @return the matching item, or {@code null} when not found
     */
    public T lookupId(Object key) {
        if (key == null || isEmpty()) {
            return null;
        }

        if (size() > LOOKUP_SIZE) {
            initLookupId();
        }

        //Sequential lookup for id
        if (lookupItemId != null) {
            return lookupItemId.get(key);
        }
        for (T mapExt : this) {
            if (FastUtils.equal(mapExt.getItemId(), key)) {
                return mapExt;
            }
        }

        return null;
    }

    /**
     * Removes the named entry from the legacy {@link #lookups} cache.
     *
     * <p>QUIRK: this class never initializes that cache, so calling this on a list whose cache was
     * not set externally throws {@link NullPointerException}.
     *
     * @param lookupName name of the lookup to remove
     */
    public void refresh(String lookupName) {
        lookups.remove(lookupName);
    }

    /**
     * Creates an empty modelled item in {@link SetModelMode#validate validate} mode and adds it to
     * the list. Equivalent to {@code addMap(null)}.
     *
     * @return the created item
     */
    public T addMap() {
        return addMap(null);
    }

    /**
     * Creates a modelled item from the given content in {@link SetModelMode#validate validate} mode
     * and adds it to the list. Equivalent to {@code addMap(map, SetModelMode.validate)}.
     *
     * @param map raw content of the new item, may be {@code null}
     * @return the created or reused item
     */
    public T addMap(Map map) {
        return addMap(map, SetModelMode.validate);
    }

    /**
     * Creates or reuses a modelled item from the given content in the given mode and adds it to
     * the list, deduplicating by {@code itemId}.
     *
     * <p>An existing {@link MapExt} is reused: for a one-of list the arm is resolved by the item's
     * discriminator and the item is re-bound to that arm when it is not already bound to it.
     * QUIRK: a container that is not a {@link MapExt} is always converted in
     * {@link SetModelMode#validate validate} mode, regardless of {@code mode}. When the item has a
     * non-{@code null} {@code itemId} and an existing item with that id is found, the existing item
     * is removed first.
     *
     * @param map  content of the item, may be {@code null}
     * @param mode reconciliation mode (honoured only when re-binding an existing {@code MapExt})
     * @return the added item
     * @throws NullPointerException when a one-of discriminator cannot be resolved (the resolved
     *                              arm is {@code null})
     */
    public T addMap(Map map, SetModelMode mode) {
        T mapExt;
        if (map instanceof MapExt) {
            mapExt = (T) map;

            DslModelItem subModel = getModel();
            if (subModel instanceof DslOneOf) {
                subModel = ((DslOneOf) subModel).findType(map);
            }
            if (subModel == null || subModel != ((MapExt) map).getModel()) {
                mapExt.setModel(subModel.asObject(), mode, new ArrayList<>(), null);
            }

        } else {
            mapExt = (T) MapExt.create(getModel(), map, SetModelMode.validate, rootClass);
        }

        Object itemId = mapExt.getItemId();
        if (itemId != null) {
            T existingItem = lookupId(itemId);
            if (existingItem != null) {
                // remove duplicate item id
                remove(existingItem);
            }
        }

        add(mapExt);
        return mapExt;

    }

    /**
     * {@inheritDoc}
     *
     * <p>The {@code itemId}s of the added items are registered in the lookup index first.
     */
    @Override
    public boolean addAll(Collection<? extends T> c) {
        addAllLookupId(c);
        return super.addAll(c);

    }

    /**
     * Registers the {@code itemId}s of the given items in the lookup index.
     *
     * <p>When the list would stay at or below {@value #LOOKUP_SIZE} items nothing happens;
     * otherwise the index is built if needed and every non-{@code null} id is put into it. The
     * elements are assumed to be {@link MapExt} items.
     *
     * @param c items being added
     */
    public void addAllLookupId(Collection c) {
        if (size() + c.size() > LOOKUP_SIZE) {
            initLookupId();
        } else {
            return;
        }

        for (var item : c) {
            T map = (T) item;
            Object itemId = map.getItemId();
            if (itemId != null) {
                lookupItemId.put(itemId, map);
            }
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>The {@code itemId}s of the added items are registered in the lookup index first.
     */
    @Override
    public boolean addAll(int index, Collection<? extends T> c) {
        addAllLookupId(c);
        return super.addAll(index, c);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The whole lookup index is discarded before the list is cleared.
     */
    @Override
    public void clear() {
        setLookupItemId(null);
        super.clear();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The whole lookup index is discarded; it is rebuilt lazily on the next lookup.
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        setLookupItemId(null);
        return super.retainAll(c);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The whole lookup index is discarded; it is rebuilt lazily on the next lookup.
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        setLookupItemId(null);
        return super.removeAll(c);
    }

    /**
     * {@inheritDoc}
     *
     * <p>QUIRK: a {@link MapExt} argument removes its {@code itemId} from the index, while any
     * other argument is coerced to {@code int} and treated as an index for the lookup bookkeeping,
     * even though the delegated {@link LinkedList#remove(Object)} still removes by value.
     *
     * @throws ClassCastException when the argument is neither a {@code MapExt} nor numeric
     */
    @Override
    public boolean remove(Object o) {
        if (o instanceof MapExt) {
            removeLookupId((T) o);
        } else {
            removeLookupId((int) o);
        }
        return super.remove(o);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The removed element's lookup entry is updated first.
     */
    @Override
    public T remove(int index) {
        removeLookupId(index);
        return super.remove(index);
    }

    /**
     * {@inheritDoc}
     *
     * <p>The first element's lookup entry is updated first, so removing from an empty list throws
     * {@link IndexOutOfBoundsException} from the lookup bookkeeping.
     */
    @Override
    public T removeFirst() {
        removeLookupId(0);
        return super.removeFirst();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The last element's lookup entry is updated first, so removing from an empty list computes
     * index {@code -1} and throws {@link IndexOutOfBoundsException} from the lookup bookkeeping.
     */
    @Override
    public T removeLast() {
        removeLookupId(size() - 1);
        return super.removeLast();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The whole lookup index is discarded when at least one element was removed.
     */
    @Override
    public boolean removeIf(Predicate<? super T> filter) {
        boolean removed = super.removeIf(filter);
        if (removed) {
            setLookupItemId(null);
        }

        return removed;
    }


    /**
     * {@inheritDoc}
     *
     * <p>The lookup entries of the removed range are updated by index before the range is removed.
     */
    @Override
    protected void removeRange(int fromIndex, int toIndex) {
        for (int index = fromIndex; index < toIndex; index++) {
            removeLookupId(index);
        }
        super.removeRange(fromIndex, toIndex);
    }

    /**
     * {@inheritDoc}
     *
     * <p>QUIRK: same index coercion as {@link #remove(Object)} - a non-{@code MapExt} argument
     * updates the lookup by index, while the delegated
     * {@link LinkedList#removeLastOccurrence(Object)} still removes by value.
     *
     * @throws ClassCastException when the argument is neither a {@code MapExt} nor numeric
     */
    @Override
    public boolean removeLastOccurrence(Object o) {
        if (o instanceof MapExt) {
            removeLookupId((T) o);
        } else {
            removeLookupId((int) o);
        }
        return super.removeLastOccurrence(o);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Returns an empty list bound to the same model: a {@link DslObject} stays an object model,
     * anything else is cast to {@link DslOneOf}. QUIRK: a {@link DslProperty} (or any other
     * non-object model) therefore throws {@link ClassCastException}, and the root class is not
     * carried over.
     */
    @Override
    public ListExt createEmpty() {
        DslModelItem myModel = getModel();
        if (myModel instanceof DslObject) {
            return new ListExt((DslObject) getModel());
        } else {
            return new ListExt((DslOneOf) getModel());
        }
    }

    /**
     * Removes every element that does not match the condition ({@link Collection#retainAll}
     * analogue for predicates).
     *
     * <p>Each removed element's lookup entry is updated individually. The iteration uses the list
     * iterator, so this must not be called while iterating elsewhere.
     *
     * @param condition predicate that must hold for an element to be kept
     * @return {@code true} when at least one element was removed
     */
    public boolean retainAll(Predicate<T> condition) {
        Iterator<T> iter = iterator();
        boolean result = false;
        while (iter.hasNext()) {
            T value = iter.next();
            if (!condition.test(value)) {
                removeLookupId(value);
                iter.remove();
                result = true;
            }
        }
        return result;
    }

    /**
     * Removes every element that matches the condition ({@link Collection#removeAll} analogue for
     * predicates).
     *
     * <p>Each removed element's lookup entry is updated individually. The iteration uses the list
     * iterator, so this must not be called while iterating elsewhere.
     *
     * @param condition predicate selecting the elements to remove
     * @return {@code true} when at least one element was removed
     */
    public boolean removeAll(Predicate<T> condition) {
        Iterator<T> iter = iterator();
        boolean result = false;
        while (iter.hasNext()) {
            T value = iter.next();
            if (condition.test(value)) {
                removeLookupId(value);
                iter.remove();
                result = true;
            }
        }
        return result;
    }
}
