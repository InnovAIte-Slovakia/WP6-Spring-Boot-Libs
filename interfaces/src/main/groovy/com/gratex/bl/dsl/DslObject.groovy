package com.gratex.bl.dsl

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.cache.CacheIndex
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.http.JsonSchemaGenerator.SchemaType
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.meta.MapObject
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.springframework.util.Assert

import java.lang.reflect.Modifier
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslObject extends DslModelItem<Map> {

    static Map<String, Class<? extends MapObject>> nativeClassCache = new ConcurrentHashMap<>()

    //cannot be properties due to name clash with groovy getProperties
    Map<String, DslModelItem> objectProperties
    DslModelItem additionalProperties
    boolean additionalPropertiesAny
    boolean saveNullValues
    //boolean abstractType
    boolean versionInterval
    List<String> projectionExcludeReadProperties
    List<String> projectionExcludeProperties
    List<String> projectionIncludeProperties
    //  List<Map> data

    DslProperty jsonDataProperty
    DslProperty entityIdProperty
    DslProperty partitionProperty
    DslProperty versionGroupIdProperty
    DslProperty oneOfIdProperty
    List<DslProperty> itemIdProperties
    DslProperty itemIdGenerated
    List<DslProperty> parentIdProperties
    DslProperty rootIdProperty

    int maxItems
    boolean classModelSplit
    Boolean classModelLeftRight // default is top bottom

    DslSubCollection subCollection
    String[] subCollectionProperties


    String columnName
    Map<String,String> columnMap

    String beanPath
    String className
    String baseClass
    Class < ? extends MapObject> javaRootClass
    boolean useJavaClass = true
    boolean generateJavaClass = true

    boolean baseClassConstructor
    Map<String, Pair<DslFunction, Predicate<EntityContext>>> predicates
    Consumer<EntityContext> defaultValues
    boolean updateInfo = ApplicationEnvironmentStatic.updateInfo

    //String subCollectionFk

    DslObject build() {
        if (alreadyBuilt)
            return this
        if (subCollection != null)
            subCollectionRecursiveName = subCollection.name
        super.build()

        List<String> toRemove
        List<String> subColProps
        //TODO: calculate above members
        if (objectProperties != null)
            for (item in objectProperties) {

                DslModelItem child = item.value

                child.propertyId = item.key
                child.build()

                if (child.isEmpty()) {
                    if (toRemove == null)
                        toRemove = []
                    toRemove.add(item.key)
                    continue
                }

                refreshRecursiveFlags(item.value)
                if (child instanceof DslProperty) {
                    DslProperty prop = child
                    if (prop.type == DslType.Json) {
                        jsonDataProperty = prop
                    }
                    if (prop.entityId) {
                        entityIdProperty = prop
                        if (prop.generated)
                            itemIdGenerated = prop
                    }
                    if (prop.partitionByMonthStart!=null) {
                        partitionProperty = prop
                    }
                    if (prop.parentId) {
                        if (parentIdProperties == null)
                            parentIdProperties = []
                        parentIdProperties.add(prop)
                    }
                    if (prop.rootId) {
                        rootIdProperty = prop
                    }
                    if (prop.oneOfId) {
                        oneOfIdProperty = prop
                    }
                    if (prop.itemId) {
                        if (prop.generated)
                            itemIdGenerated = prop
                        if (itemIdProperties == null)
                            itemIdProperties = []
                        itemIdProperties.add(prop)
                    }
                    if ( prop.versionGroupId)
                        versionGroupIdProperty = prop

                    if (prop.indexes != null)
                        for (index in prop.indexes)
                            index.propertyId = prop.propertyId
                } else if (child instanceof DslArray) {
                    DslArray array = child.asArray()
                    if (isSubCollectionItem(array.items)) {
                        if (subColProps == null)
                            subColProps = []
                        subColProps.add(item.key)
                    }
                } else if (child instanceof DslObject) {
                    DslObject object = child

                    if (isSubCollectionItem(object)) {
                        if (subColProps == null)
                            subColProps = []
                        subColProps.add(item.key)
                    }
                } else if (child instanceof DslOneOf) {
                    for ( object in child.types ) {
                        if (isSubCollectionItem(object)) {
                            if (subColProps == null)
                                subColProps = []
                            subColProps.add(item.key)
                        }
                    }
                }
            }

        if (toRemove != null)
            for (prop in toRemove)
                objectProperties.remove(prop)

        if (additionalProperties != null) {
            if (additionalProperties.isEmpty())
                additionalProperties = null
            else {
                additionalProperties.build()
                refreshRecursiveFlags(additionalProperties)
            }
        }

        if (subColProps != null)
            subCollectionProperties = subColProps.toArray(new String[subColProps.size()])

        if ( objectProperties == null || !objectProperties.containsKey('_meta'))
            updateInfo(false)

        return this
    }

    Class<? extends MapObject> getJavaClass(Class<? extends MapObject> rootClass) {
        if (javaRootClass != null)
            return javaRootClass

        if (rootClass == null)
            return null

        String className = rootClass.name + '$' + DslFactory.getClassName(this)
        Class<? extends MapObject> cls = nativeClassCache.computeIfAbsent(className, name -> {
            try {
                Class<?> act = Class.forName(name)
                if (!Modifier.isAbstract(act.modifiers) && MapObject.class.isAssignableFrom(act))
                    return (Class<? extends MapObject>) act
            } catch (ClassNotFoundException e) {
            }
            return rootClass
        })
        return rootClass.is(cls)?null:cls
    }

    boolean isSubCollectionItem(DslModelItem item) {
        if (item instanceof DslObject) {
            if (item.subCollection)
                return true
            if (item.additionalProperties != null)
                return isSubCollectionItem(item.additionalProperties)
        } else if (item instanceof DslOneOf) {
            if (item.types != null)
                for (type in item.types)
                    if (type.subCollection)
                        return true
        }
        return false

    }

    boolean hasRecursiveSubCollection() {
        return subCollection != null && subCollection.name != subCollectionRecursiveName
    }

    DslProperty getUniqueIdProperty() {
        if (itemIdProperties != null) {
            if (itemIdProperties.size() == 1)
                return itemIdProperties.first()
        } else if (entityIdProperty != null) {
            return entityIdProperty
        }
        return null
    }

    @Override
    protected boolean isEmpty() {
        return (objectProperties == null || objectProperties.isEmpty()) &&
                !additionalPropertiesAny &&
                (additionalProperties == null || additionalProperties.isEmpty())
    }


    DslObject properties(Map<String, ? extends DslModelItem> properties) {
        alreadyBuilt = false
        if (this.objectProperties == null)
            this.objectProperties = (Map<String, DslModelItem>) properties
        else
            this.objectProperties.putAll(properties)
        return this
    }

    DslObject additionalProperties(DslModelItem type) {
        alreadyBuilt = false
        this.additionalProperties = type
        return this
    }

    DslObject additionalProperties(boolean value = true) {
        this.additionalPropertiesAny = value
        return this
    }

    DslObject versionInterval(boolean value = true) {
        this.versionInterval = value
        return this
    }

    /**
     * Can switch off generating native java class
     * @param value
     * @return
     */
    DslObject useJavaClass(boolean value = true) {
        this.useJavaClass = value
        return this
    }

    /**
     * Generates java class as a standalone class ( not sub entity class )
     * @param value
     * @return
     */
    DslObject generateJavaClass(boolean value = true) {
        this.generateJavaClass = value
        return this
    }

    DslObject javaNativeClass(EntityModel bean) {

        try {
            String entityClassName = DslFactory.entityClassName(bean.class.name)
            Class<?> act = Class.forName(entityClassName)
            if ( !Modifier.isAbstract(act.modifiers) && MapObject.class.isAssignableFrom(act))
                return javaRootClass ( (Class<? extends MapObject>)act)
        } catch (ClassNotFoundException e) {

        }
        return this
    }

    DslObject javaRootClass(Class<? extends MapObject> rootClass) {
        this.javaRootClass = rootClass
        return this
    }

/*    DslObject data(List<Map> value) {
        this.data = value
        return this
    }*/

    DslObject saveNullValues(boolean value = true) {
        this.saveNullValues = value
        return this
    }

    DslObject maxItems(int value) {
        this.maxItems = value
        return this
    }

    DslObject classModelSplit(boolean value = true) {
        this.classModelSplit = value
        return this
    }

    DslObject classModelLeftRight(boolean value = true) {
        this.classModelLeftRight = value
        return this
    }

    DslObject sub(DslSubCollection subCollection) {
        this.subCollection = subCollection
        return this
    }

    DslObject skipHistory(boolean value = true) {
        this.skipHistory = value
        return this
    }

    DslObject revisionId(boolean value = true) {
        this.revisionId = value
        return this
    }

    DslObject resolve(boolean value = true) {
        this.resolve = value
        return this
    }

    DslObject framework(boolean value = true) {
        this.framework = value
        return this
    }

    DslObject schemaType(SchemaType value) {
        this.schemaType = value
        return this
    }

    /**
     * Override generated java class name in case of some name clash etc
     * @param value
     * @return
     */
    DslObject className (String value) {
        this.className = value
        return this
    }

    /**
     * Sets base java class. Provide full class path to bean. e.g. baseClass(Entity.name)
     * Automatically sets baseClassConstructor to true
     * @param value
     * @return
     */
    DslObject baseClass (String value) {
        this.baseClass = value
        baseClassConstructor(true)
        return this
    }

    /**
     * Set to true if class can be base class for other classes so base constructor has to be generated
     * @param value
     * @return
     */
    DslObject baseClassConstructor (boolean value) {
        this.baseClassConstructor = value
        return this
    }

    DslObject columnName (String value) {
        this.columnName = value
        return this
    }

    DslObject required(boolean value = true) {
        this.required = value
        return this
    }

    DslObject calculated(boolean value = true) {
        this.calculated = value
        return this
    }

    DslObject persistent(boolean value = true) {
        this.persistent = value
        return this
    }

    DslObject json(boolean value = true) {
        this.jsonStorage = value
        return this
    }

    DslObject internal(boolean value = true) {
        this.internal = value
        return this
    }

    DslObject updateInfo(boolean value) {
        updateInfo = value
        return this
    }

    DslObject name(String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslObject name(Map<String, String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslObject description(String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslObject description(Map<String, String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslObject projectionExcludeRead(boolean value = true) {
        this.projectionExcludeRead = value
        return this
    }

    DslObject projectionExclude(boolean value = true) {
        this.projectionExclude = value
        return this
    }

    DslObject projectionInclude(boolean value = true) {
        this.projectionInclude = value
        return this
    }

    DslObject additionalPropertiesRef(EntityRepository repository, boolean checkConstraint) {
        this.additionalPropertiesRef = new DslReference(repository: repository, checkConstraint: checkConstraint)
        return this
    }

    DslObject additionalPropertiesRef(String repository, boolean checkConstraint) {
        this.additionalPropertiesRef = new DslReference(repositoryName: repository, checkConstraint: checkConstraint)
        return this
    }

    DslObject additionalPropertiesRef(String repository, List<String> resolve = null, boolean checkConstraint = true) {
        this.additionalPropertiesRef = new DslReference(repositoryName: repository, resolve: resolve, checkConstraint: checkConstraint)
        return this
    }

    DslObject additionalPropertiesRef(EntityRepository repository, List<String> resolve = null, boolean checkConstraint = true) {
        this.additionalPropertiesRef = new DslReference(repository: repository, resolve: resolve, checkConstraint: checkConstraint)
        return this
    }

    DslObject additionalPropertiesRef(List<Map> data) {
        this.additionalPropertiesRef = new DslReference().data(data)
        return this
    }

    DslObject additionalPropertiesRef(DslReference reference) {
        this.additionalPropertiesRef = reference
        return this
    }

    DslObject defaultValues(Consumer<EntityContext> function){
        this.defaultValues = function
        return this
    }

    DslObject tokenPredicate (String name, Predicate<EntityContext> rule) {
        if (predicates == null)
            predicates = [:]
        predicates.put(name, new Pair<>(new DslFunction().name(name), rule))
        return this
    }

    DslObject tokenPredicate (DslFunction closure, Predicate<EntityContext> rule) {
        if (predicates == null)
            predicates = [:]
        predicates.put(closure.name, new Pair<>(closure, rule))
        return this
    }

    @Override
    DslObject copy(DslCopyFlag... flags) {
        copyObject(false, flags)
    }

    @Override
    DslObject copyEmpty(DslCopyFlag... flags) {
        copyObject(true, flags)
    }

    DslObject copyObject(boolean empty, DslCopyFlag... flags) {
        DslObject result = new DslObject()
        flags = defaultCopyFlags(flags)
        mergeTo(result, flags)

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Properties)) {
            if (!empty) {

                if (this.objectProperties != null)
                    result.objectProperties = new LinkedHashMap<>(this.objectProperties)

                if (additionalProperties == null)
                    result.additionalPropertiesAny = this.additionalPropertiesAny
                else
                    result.additionalProperties = additionalProperties
            }
            mergeObjectProps (result)

        }

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Permissions)) {
            if ( this.defaultValues != null)
                result.defaultValues = this.defaultValues
            if (this.predicates != null)
                result.predicates = result.predicates == null ? new LinkedHashMap<>(this.predicates) : result.predicates << this.predicates

            if (this.readPermissions != null)
                result.readPermissions = result.readPermissions == null ? new LinkedList<>(this.readPermissions) : result.readPermissions + this.readPermissions
            if (this.writePermissions != null)
                result.writePermissions = result.writePermissions == null ? new LinkedList<>(this.writePermissions) : result.writePermissions + this.writePermissions
        }

        //      result.data = this.data

        return result
    }

    void mergeObjectProps(DslObject result) {
        result.saveNullValues = this.saveNullValues
        result.updateInfo |= this.updateInfo
        //         result.abstractType = this.abstractType
        result.versionInterval = this.versionInterval
        result.maxItems = maxItems
        result.classModelSplit = classModelSplit
        result.classModelLeftRight = classModelLeftRight

        result.subCollection = this.subCollection != null?subCollection.copy():null

        result.beanPath = this.beanPath
        result.javaRootClass = this.javaRootClass
        result.baseClass = this.baseClass
        result.className = this.className
        //      result.baseClassConstructor = this.baseClassConstructor
        if ( this.columnName != null)
            result.columnName = this.columnName
        if ( this.defaultValues != null)
            result.defaultValues = this.defaultValues
    }

    void mergeToObject (DslObject obj) {
        mergeTo( obj, DslCopyFlag.All)
        if ( objectProperties != null ) {
            if ( obj.objectProperties == null )
                obj.objectProperties = [:]

            obj.objectProperties << objectProperties
        }

        if ( additionalProperties != null ) {
            //The last additional properties are overridden. Maybe later here will be some mixin needed.
            if ( obj.additionalProperties == null )
                obj.additionalProperties = additionalProperties

        }

        if (this.predicates != null)
            obj.predicates = obj.predicates == null ? new LinkedHashMap<>(this.predicates) : obj.predicates << this.predicates

        mergeObjectProps( obj)
    }


    @Override
    Map saveModel() {
        Map<String, Object> map = (Map) super.saveModel()
        map.type = 'object'

        if (this.objectProperties != null)
            map.put('properties',  this.objectProperties.collectEntries ( (String name, DslModelItem prop) -> {
                Assert.notNull(prop, "Property " + name + " is null")
                [name, prop.saveModel()]
            }) )
        if (this.additionalProperties != null)
            map.put('additionalProperties',  this.additionalProperties.saveModel() )
        else if (additionalPropertiesAny)
            map.put('additionalProperties', true)

        if (updateInfo)
            map.put('updateInfo' , true)

/*        if ( data != null )
            map.data = data*/


        map.put('json', this.jsonStorage)

        if (className !=null )
            map.className = className

        if (baseClass !=null )
            map.baseClass = baseClass

        if (baseClassConstructor )
            map.baseClassConstructor = baseClassConstructor

        if (columnName !=null )
            map.columnName = columnName

        if (defaultValues !=null )
            map.defaultValues = defaultValues

        if (versionInterval)
            map.put('versionInterval', true)

        if (maxItems != 0)
            map.maxItems = maxItems

        if (classModelSplit)
            map.put('classModelSplit',true)

        if (classModelLeftRight != null )
            map.put('classModelLeftRight',classModelLeftRight)

        if (!useJavaClass)
            map.put('useJavaClass',false)

        if (!generateJavaClass)
            map.put('generateJavaClass',false)

        if (subCollection != null)
            map.subCollection = subCollection.saveModel()

        if (beanPath != null)
            map.beanPath = beanPath

        if (javaRootClass !=null )
            map.javaRootClass = javaRootClass

        toMapEntityPredicates(map, 'predicates', predicates)

        return map
    }
    DslObject inputRule(String name, Consumer<RuleContext> rule) {
        addInputRule( new DslFunction().name(name), rule)
        return this
    }

    DslObject inputRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInputRule( closure, rule)
        return this
    }

    DslObject inputValidation(String name, Consumer<RuleContext> rule) {
        addInputValidation( new DslFunction().name(name), rule)
        return this
    }

    DslObject inputValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addInputValidation( closure, rule)
        return this
    }


    DslObject initRule(String name, Consumer<RuleContext> rule) {
        addInitRule( new DslFunction().name(name), rule)
        return this
    }

    DslObject initRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInitRule( closure, rule)
        return this
    }


    DslObject deleteRule(String name, Consumer<RuleContext> rule) {
        addDeleteRule( new DslFunction().name(name), rule)
        return this
    }

    DslObject deleteRule(DslFunction closure, Consumer<RuleContext> rule) {
        addDeleteRule( closure, rule)
        return this
    }

    DslObject saveRule(String name, Consumer<RuleContext> rule) {
        addSaveRule( new DslFunction().name(name), rule)
        return this
    }

    DslObject saveRule(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveRule( closure, rule)
        return this
    }

    DslObject saveValidation(String name, Consumer<RuleContext> rule) {
        addSaveValidation( new DslFunction().name(name), rule)
        return this
    }

    DslObject saveValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveValidation(closure, rule)
        return this
    }

    DslObject readRule(String name, Consumer<RuleContext> rule) {
        addReadRule( new DslFunction().name(name), rule)
        return this
    }

    DslObject readRule(DslFunction closure, Consumer<RuleContext> rule) {
        addReadRule( closure, rule)
        return this
    }

    DslObject allowRead(Collection<String> properties, Collection<String> tokens) {
        addReadPermission(tokens, properties, false)
        return this
    }

    DslObject denyRead( Collection<String> properties , Collection<String> tokens) {
        addReadPermission(tokens, properties, true)
        return this
    }

    DslObject denyWriteAll( Collection<String> properties ) {
        denyWrite( properties, [SecurityModel.ALLOW_ALL],)
        return this
    }

    DslObject denyWriteAll( Collection<String> properties, List<DslNodePermission> arrayPermissions ) {
        denyWrite( properties, [SecurityModel.ALLOW_ALL], arrayPermissions)
        return this
    }


    DslObject denyWrite(Collection<String> properties , List<String> tokens) {
        addWritePermission(tokens, properties, null, true)
        return this
    }

    DslObject denyWrite(Collection<String> properties, Collection<String> tokens , List<DslNodePermission> arrayPermissions) {
        addWritePermission(tokens, properties, arrayPermissions, true)
        return this
    }

    DslObject allowWrite( Collection<String> properties, Collection<String> tokens ) {
        addWritePermission(tokens, properties, null, false)
        return this
    }

    DslObject createIndex(DslIndex index) {
        super.createIndex(index)
        return this
    }

    DslObject dropIndex(String name) {
        super.dropIndex(name)
        return this
    }

    DslObject extension(Map extension) {
        super.extension(extension)
        return this
    }

    DslObject beanPath(String value) {
        this.beanPath = value
        return this
    }

    @Override
    DslModelItem selectOne(String pathPart) {
        DslModelItem result = objectProperties == null ? null : objectProperties.get(pathPart)
        return result == null ? additionalProperties : result
    }

    @Override
    protected Map<String, DslBase> selectAll(Collection<String> pathParts) {

        Map<String, DslBase> result = [:]

        for (pathPart in pathParts) {
            if (pathPart == '$' && additionalProperties != null)
                result.put(pathPart, additionalProperties)
            else
                findWildcardInMap((Map)objectProperties, result, pathPart)
        }

        return result

    }


    @Override
    protected void removeAll(Collection<String> pathParts) {
        alreadyBuilt = false
        Map<String, DslBase> complement = selectAll(pathParts)
        for (entry in complement)
            objectProperties.remove(entry.key)

    }


    @Override
    protected void setPath(String pathPart, DslBase item) {
        if (pathPart == '$')
            if (item == null)
                additionalPropertiesAny = true
            else
                additionalProperties = (DslModelItem) item
        else {
            if (this.objectProperties == null)
                this.objectProperties = [:]

            this.objectProperties.put(pathPart, (DslModelItem) item)
        }
    }

    DslObject extend(Map<String, ? extends DslModelItem> properties, DslCopyFlag... flags) {
        DslObject result = copy(flags)
        return result.properties(properties)
    }

    @Override
    DslObject include(Collection<String> propertyList, DslCopyFlag... copyFlags) {
        if ( copyFlags.length == 0)
            copyFlags = [DslCopyFlag.Properties]
        DslObject result = (DslObject) super.include(propertyList, copyFlags)
        if ( copyFlags.contains(DslCopyFlag.Flatten))
            result = result.flatten()
        if ( copyFlags.contains(DslCopyFlag.CheckCount))
            Assert.isTrue(result.objectProperties?.size() == propertyList.size(),
                    "Include size doesn't match" )
        return result
    }

    @Override
    DslObject exclude(Collection<String> propertyList, DslCopyFlag... copyFlags) {
        (DslObject) super.exclude(propertyList, copyFlags)
    }

    DslObject override(Collection<String> propertyList, Consumer<? extends DslModelItem> closure) {
        (DslObject) overrideInternal(propertyList, closure)
    }

    DslObject override(String property, Consumer<? extends DslModelItem> closure) {
        override([property], closure)
    }

    DslObject override(Consumer<DslObject> closure) {
        DslObject result = copy(DslCopyFlag.All)
        closure.accept(result)
        return result
    }

    DslObject rename(String oldPropertyId, String newPropertyId) {
        if (objectProperties == null)
            return null

        DslModelItem item = objectProperties.remove(oldPropertyId)
        if (item != null)
            objectProperties.put(newPropertyId, item)

        return this
    }

    /**
     *
     * @return list of indexes for enum cache
     */
    List<CacheIndex<MapExt, Object>> cacheIndexes() {
        List<CacheIndex<MapExt, Object>> result = []

        Map<String, DslModelItem> cachedItems = findItems((DslModelItem item) -> {
            if (item.indexes != null)
            //root level indexes
                for (i in item.indexes) {
                    if (i.cache) {
                        return true
                    }
                }

            if (item instanceof DslProperty && item.versionGroupId && item.indexes == null) {
                //specific built in index for versioned models
                DslIndex index = DslFactory.index().cache().name(item.propertyId)
                index.propertyId = item.propertyId
                item.createIndex(index)
                return true
            }

        })

        for (entry in cachedItems) {
            for (i in entry.value.indexes) {
                if (i.cache) {
                    i.path = toSimplePath(entry.key)
                    result.add(i)
                }
            }
        }

        return result
    }

    @Override
    protected <T extends DslModelItem> Map<String, T> findAll(Class<T> cls, List<String> path, Predicate<T> closure) {
        Map<String, T> result
        if (cls.isAssignableFrom(this.class) && closure.test((T) this)) {
            result = [:]
            String pathStr = path.join('.')
            result.put(pathStr, (T) this)
        }

        if (objectProperties != null) {
            for (entry in objectProperties) {
                //TODO: fix in groovy3
                path.add(entry.key)
                Map<String, T> subResult = entry.value.findAll(cls, path, closure)
                path.removeLast()

                if (subResult != null) {
                    if (result == null)
                        result = subResult
                    else
                        result.putAll(subResult)
                }

            }

        }

        if (additionalProperties != null) {
            path.add('$')
            Map<String, T> subResult = additionalProperties.findAll(cls, path, closure)
            path.removeLast()
            if (subResult != null) {
                if (result == null)
                    result = subResult
                else
                    result.putAll(subResult)
            }
        }

        return result
    }

    @Override
    protected <T extends DslModelItem> void traverseAll(DslModelContext<T> ctx, Function<DslModelContext<T>, Boolean> closure) {
        ctx.item = (T) this
        if (ctx.cls.isAssignableFrom(this.class))
            if (!closure.apply(ctx))
                return

        if (objectProperties != null) {
            for (entry in objectProperties) {
                ctx.path.add(entry.key)
                ctx.itemPath.add(entry.value)
                entry.value.traverseAll(ctx, closure)
                ctx.path.removeLast()
                ctx.itemPath.removeLast()
            }

        }

        if (additionalProperties != null) {
            ctx.path.add('$')
            ctx.itemPath.add(additionalProperties)
            additionalProperties.traverseAll(ctx, closure)
            ctx.path.removeLast()
            ctx.itemPath.removeLast()
        }
    }


    @Override
    protected DslModelItem applyAll(List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure) {
        if (this.schemaType != null)
            schemaType = this.schemaType
        else
            this.schemaType = schemaType

        if (closure.apply(this) == null) {
            return null
        }

        if (objectProperties != null) {
            Map<String, DslModelItem> objProps = [:]
            for (entry in objectProperties) {
                //TODO: fix in groovy3
                path.add(entry.key)
                DslModelItem item = entry.value.applyAll(path, schemaType, closure)
                path.removeLast()

                if (item != null)
                    objProps.put(entry.key, item)
            }
            objectProperties = objProps.isEmpty() ? null : objProps
        }

        if (additionalProperties != null) {
            path.add('$')
            DslModelItem item = additionalProperties.applyAll(path, schemaType, closure)
            path.removeLast()
            additionalProperties = item
        }

        return this
    }


    boolean isSimplePath(String singlePath) {
        int index = 0
        DslBase current = this
        for (; ;) {
            int newIndex = singlePath.indexOf('.', index)
            int toIndex = newIndex == -1 ? singlePath.length() : newIndex
            if (current instanceof DslOneOf || current instanceof DslArray) {
                return false
            } else {
                String split = singlePath.substring(index, toIndex)
                current = current.selectOne(split)
            }

            if (current == null)
                return false
            if (newIndex == -1)
                return true

            index = newIndex + 1
        }
    }

    DslObject flatten() {
        Map<String,DslProperty> props = findProperties( prop -> true )
        Map<String,DslProperty> map = [:]
        for ( entry in props ) {
            int lastDot = entry.key.lastIndexOf('.')

            map.put(lastDot != -1?entry.key.substring(lastDot+1):entry.key , entry.value)
        }
        return DslFactory.from(DslFactory.object(map))
    }

    Set<String> getEditableProperties() {
        Set<String> result = new HashSet<>()
        Map<String, DslModelItem> props = this.objectProperties
        if ( props == null)
            return result
        for ( entry in props ) {
            DslModelItem val = entry.value
            if ( val.calculated || val.revisionId || val.framework || val.internal)
                continue

            if ( val instanceof DslProperty && ( val.generated || val.identity ))
                continue
            result.add(entry.key)
        }

        return result

    }

}