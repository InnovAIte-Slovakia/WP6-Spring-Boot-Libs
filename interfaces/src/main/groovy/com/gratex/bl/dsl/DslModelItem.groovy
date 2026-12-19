package com.gratex.bl.dsl

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.object.MapExt
import com.gratex.bl.repository.type.LocalizedString
import com.gratex.bl.util.StringUtils
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

@CompileStatic
abstract class DslModelItem<T> extends DslBase {
    boolean required
    boolean internal
    boolean persistent = true
    Boolean jsonStorage
    boolean calculated
    boolean skipHistory
    boolean revisionId
    boolean resolve
    boolean framework

    boolean projectionInclude
    boolean projectionExclude
    boolean projectionExcludeRead


    JsonSchemaGenerator.SchemaType schemaType
    String propertyId

    Map<String, Pair< DslFunction, Consumer<RuleContext>>> inputRules
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> inputValidations
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> initRules
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> saveRules
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> saveValidations
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> readRules
    Map<String, Pair< DslFunction, Consumer<RuleContext>>> deleteRules

    List<DslIndex> indexes

    LocalizedString description
    LocalizedString name

    Map extensions
    DslReference additionalPropertiesRef

    static Set<String> dslKeywords = new HashSet<>([
            'type', 'required', 'calculated', 'items', 'properties',
            'name', 'description', 'itemId', 'ref', 'enum',
            'entityId', 'generated', 'localized','framework',
            'oneOfId', 'enum', 'regexp', 'default',
            'additionalProperties', 'saveNullValues',
            'input', 'save', 'init', 'index','data',
            'read','write','create','update','all',
            'precision', 'minimum', 'maximum', 'exclusiveMinimum', 'exclusiveMaximum',
            'minLength', 'maxLength', 'multipleOf', 'divisibleBy',
            'minItems', 'maxItems', 'dslModel', 'dslWorkflow', 'dmsId', 'format',
            'permissions', 'persistent', 'internal', 'shardKey', 'json',
            'abstract', 'projectionExclude', 'projectionExcludeRead','projectionInclude',
            'constData', 'skipHistory','revisionId', 'resolve',
            'versionInterval','versionGroupId', 'parentId', 'rootId',
            'schemaType','minLengthSearch','rqlSearch',
            'additionalPropertiesRef','updateInfo', 'defaultValues',
            'subCollection', 'subCollectionName', 'subCollectionGlobal',
            'className', 'javaRootClass', 'beanPath', 'useJavaClass', 'generateJavaClass',
            'baseClass','baseClassConstructor','classModelSplit','classModelLeftRight'
    ])

    boolean deleteRulesRecursive
    boolean initRulesRecursive
    boolean inputRulesRecursive
    boolean saveRulesRecursive
    boolean readRulesRecursive
    boolean inputValidationsRecursive
    boolean saveValidationsRecursive

    String subCollectionRecursiveName

    DslModelItem build() {
        if ( alreadyBuilt )
            return this
        super.build()
        initRulesRecursive = initRules != null
        deleteRulesRecursive = deleteRules != null
        inputRulesRecursive = inputRules != null
        saveRulesRecursive = saveRules != null
        readRulesRecursive = readRules != null
        inputValidationsRecursive = inputValidations != null
        saveValidationsRecursive =  saveValidations != null

        //setup indexes, default name and property id
        if ( indexes != null )
            for ( i in indexes ) {
                if (i.name == null) {
                    if (i.fields != null)
                        i.name = i.fields.keySet().join('_')
                    else {
                        i.name = propertyId
                    }
                }
                if ( i.fields == null )
                    i.propertyId = propertyId
            }
        return this
    }

    protected void refreshRecursiveFlags(DslModelItem item ) {
//        if ( calculated)
//            item.calculated()

        initRulesRecursive |= item.initRulesRecursive
        inputRulesRecursive |= (item.inputRulesRecursive | item.initRulesRecursive) // special case when on update FW evaluates init rules on array items added.
        saveRulesRecursive |= item.saveRulesRecursive
        inputValidationsRecursive |= item.inputValidationsRecursive
        saveValidationsRecursive |= item.saveValidationsRecursive
        if ( item.subCollectionRecursiveName != null )
            subCollectionRecursiveName = item.subCollectionRecursiveName
    }

    Map<String, Pair< DslFunction, Consumer<RuleContext>>> getRules(DslRuleType ruleType ) {
        switch ( ruleType ) {
            case DslRuleType.saveRule:
                return saveRules

            case DslRuleType.initRule:
                return initRules

            case DslRuleType.deleteRule:
                return deleteRules

            case DslRuleType.inputRule:
                return inputRules

            case DslRuleType.saveValidation:
                return saveValidations

            case DslRuleType.inputValidation:
                return inputValidations

            case DslRuleType.readRule:
                return readRules

        }
    }

    boolean containsRule ( DslRuleType ruleType ) {
        switch ( ruleType ) {
            case DslRuleType.saveRule:
                return saveRulesRecursive

            case DslRuleType.initRule:
                return initRulesRecursive

            case DslRuleType.inputRule:
                return inputRulesRecursive

            case DslRuleType.saveValidation:
                return saveValidationsRecursive

            case DslRuleType.inputValidation:
                return inputValidationsRecursive

        }
    }

    DslProperty asProperty() {
        if (this instanceof DslProperty)
            return (DslProperty) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl property ${this.propertyId}")
    }

    DslArray asArray() {
        if (this instanceof DslArray)
            return (DslArray) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl array ${this.propertyId}")
    }

    DslObject asObject() {
        if (this instanceof DslObject)
            return (DslObject) this

        throw new IllegalArgumentException("Dsl item is not instance of dsl object ${this.propertyId}")
    }

    DslOneOf asOneOf() {
        if (this instanceof DslOneOf)
            return (DslOneOf) this

        throw new IllegalArgumentException("Dsl item is not instance of oneOf ${this.propertyId}")
    }

    protected void toMapClosures(Map map, String group, String subGroup, Map<String, Pair< DslFunction, Consumer<RuleContext>>> closures) {
        if (closures == null)
            return
        Map mapGroup = (Map) map.get(group)
        if (mapGroup == null) {
            mapGroup = [:]
            map.put(group, mapGroup)
        }
        Map mapSubGroup = (Map) mapGroup.get(subGroup)
        if (mapSubGroup == null) {
            mapSubGroup = [:]
            mapGroup.put(subGroup, mapSubGroup)
        }
        for (entry in closures) {
            mapSubGroup.put(entry.key, entry.value)
        }
    }

    Map saveModel() {
        Map map = [:]

        if (this.required)
            map.required = true
        if (!this.persistent)
            map.persistent = false
        if (this.internal)
            map.internal = true

        map.json = this.jsonStorage

        if (this.calculated)
            map.calculated = true
        if (this.skipHistory)
            map.skipHistory = true
        if (this.revisionId)
            map.revisionId = true
        if (this.resolve)
            map.resolve = true
        if (this.framework)
            map.framework = true
        if (this.schemaType != null)
            map.schemaType = schemaType.toString()

        if ( projectionExcludeRead)
            map.projectionExcludeRead = true
        if ( projectionExclude )
            map.projectionExclude = true
        if ( projectionInclude)
            map.projectionInclude = true

        if (name !=null )
            map.name = name.value

        if (description !=null )
            map.description = description.value

        toMapClosures(map, 'delete', 'rules', deleteRules)
        toMapClosures(map, 'init', 'rules', initRules)
        toMapClosures(map, 'input', 'rules', inputRules)
        toMapClosures(map, 'input', 'validations', inputValidations)
        toMapClosures(map, 'read', 'rules', readRules)
        toMapClosures(map, 'save', 'rules', saveRules)
        toMapClosures(map, 'save', 'validations', saveValidations)
        toMapPermissions(map, 'read', readPermissions)
        toMapPermissions(map, 'write', writePermissions)

        if (indexes != null) {
            map.index = indexes.collect ( index -> index.saveModel() )
        }

        if ( this.additionalPropertiesRef != null )
            map.additionalPropertiesRef = this.additionalPropertiesRef.saveModel()

        if (extensions != null)
            map << extensions

        return map
    }


    void mergeTo(DslModelItem<T> to, DslCopyFlag... flags) {

        to.persistent &= this.persistent
        to.calculated |= this.calculated

        if ( this.jsonStorage != null)
            to.jsonStorage = this.jsonStorage & ((boolean)to.jsonStorage)

        to.required |= this.required
        to.internal |= this.internal
        to.skipHistory |= this.skipHistory
        to.revisionId |= this.revisionId
        to.resolve |= this.resolve
        to.framework |= this.framework
        to.projectionInclude |= this.projectionInclude
        to.projectionExclude |= this.projectionExclude
        to.projectionExcludeRead |= this.projectionExcludeRead

        to.schemaType = to.schemaType ?: this.schemaType
        to.name = to.name ?: this.name

        to.description = to.description ?: this.description
        to.propertyId = to.propertyId ?: this.propertyId
        to.additionalPropertiesRef = to.additionalPropertiesRef ?:
                (DslReference)this.additionalPropertiesRef?.copy(flags)

        if ( extensions != null )
            to.extensions = to.extensions == null ? new LinkedHashMap<>(this.extensions) : to.extensions << this.extensions

        if (!flags)
            return

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Rules)) {
            if (this.inputRules != null)
                to.inputRules = to.inputRules == null ? new LinkedHashMap<>(this.inputRules) : to.inputRules << this.inputRules
            if (this.inputValidations != null)
                to.inputValidations = to.inputValidations == null ? new LinkedHashMap<>(this.inputValidations) : to.inputValidations << this.inputValidations
            if (this.initRules != null)
                to.initRules = to.initRules == null ? new LinkedHashMap<>(this.initRules) : to.initRules << this.initRules
            if (this.deleteRules != null)
                to.deleteRules = to.deleteRules == null ? new LinkedHashMap<>(this.deleteRules) : to.deleteRules << this.deleteRules
            if (this.saveRules != null)
                to.saveRules = to.saveRules == null ? new LinkedHashMap<>(this.saveRules) : to.saveRules << this.saveRules
            if (this.readRules != null)
                to.readRules = to.readRules == null ? new LinkedHashMap<>(this.readRules) : to.readRules << this.readRules
            if (this.saveValidations != null)
                to.saveValidations = to.saveValidations == null ? new LinkedHashMap<>(this.saveValidations) : to.saveValidations << this.saveValidations
        }

        if (flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Indexes)) {
            if (this.indexes != null)
                to.indexes = to.indexes == null ? new LinkedList<DslIndex>(this.indexes) : to.indexes + this.indexes
        }
    }
    void clearInputRules() {
        inputRules = null
    }

    void clearSaveRules() {
        saveRules = null
    }

    void clearInputValidations() {
        inputValidations = null
    }

    void clearSaveValidations() {
        saveValidations = null
    }

    void addInputRule(DslFunction closure, Consumer<RuleContext> rule) {
        if (inputRules == null)
            inputRules = [:]
        inputRules.put(closure.name, new Pair<>(closure,rule))
    }

    void addInputValidation(DslFunction closure, Consumer<RuleContext> rule) {
        if (inputValidations == null)
            inputValidations = [:]
        inputValidations.put(closure.name, new Pair<>(closure,rule))
    }

    void addInitRule(DslFunction closure, Consumer<RuleContext> rule) {
        if (initRules == null)
            initRules = [:]
        initRules.put(closure.name, new Pair<>(closure,rule))
    }

    void addDeleteRule(DslFunction closure, Consumer<RuleContext> rule) {
        if (deleteRules == null)
            deleteRules = [:]
        deleteRules.put(closure.name, new Pair<>(closure,rule))
    }

    void addSaveRule(DslFunction closure, Consumer<RuleContext> rule) {
        if (saveRules == null)
            saveRules = [:]
        saveRules.put(closure.name, new Pair<>(closure,rule))
    }

    void addReadRule(DslFunction closure, Consumer<RuleContext> rule) {
        if (readRules == null)
            readRules = [:]
        readRules.put(closure.name, new Pair<>(closure,rule))
    }

    void addSaveValidation(DslFunction closure, Consumer<RuleContext> rule) {
        if (saveValidations == null)
            saveValidations = [:]
        saveValidations.put(closure.name, new Pair<>(closure,rule))
    }

    DslModelItem<T> createIndex(DslIndex index) {
        if (indexes == null)
            indexes = []
        indexes.add(index)
        return this
    }

    DslModelItem<T> dropIndex(String name=null) {
        createIndex(DslFactory.index(name).drop())
        return this
    }

    DslModelItem<T> extension(Map extension) {
        if (extensions == null)
            extensions = [:]

        extensions << extension
        return this
    }

    DslModelItem<T> required (boolean value = true) {
        this.required = value
        return this
    }
    DslModelItem<T>  calculated (boolean value = true) {
        this.calculated = value
        return this
    }

    DslModelItem<T>  persistent (boolean value = true) {
        this.persistent = value
        return this
    }

    DslModelItem<T>  json (boolean value = true) {
        this.jsonStorage = value
        return this
    }

    DslModelItem<T>  internal (boolean value = true) {
        this.internal = value
        return this
    }

    DslModelItem<T>  resolve (boolean value = true) {
        this.resolve = value
        return this
    }

    DslModelItem<T>  framework (boolean value = true) {
        this.framework = value
        return this
    }

    String getLabel() {
        this.name != null?this.name.toString():null
    }

    DslModelItem<T>  name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslModelItem<T>  name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslModelItem<T>  description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslModelItem<T> description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }


    //TODO: property path

    @Override
    DslModelItem path (String singlePath ) {
        (DslModelItem)super.path(singlePath)
    }

    DslModelItem pathItems (String singlePath ) {
        DslModelItem item = path(singlePath)
        return item instanceof DslArray ? item.items : item
    }

    DslObject pathObject (String singlePath ) {
        (DslObject)super.path(singlePath)
    }

    DslArray pathArray (String singlePath ) {
        (DslArray)super.path(singlePath)
    }

    DslObject pathOneOf (String singlePath, MapExt innerObject) {
        DslModelItem result = (DslModelItem)super.path(singlePath)
        if ( result instanceof DslObject)
            return result

        if ( result instanceof DslArray)
            result = result.items

        if ( result instanceof DslObject)
            return result

        if ( result instanceof DslOneOf)
             return result.findType(innerObject)

        return null //should never happen
    }

    DslProperty pathProperty (String singlePath ) {
        (DslProperty)super.path(singlePath)
    }

    Map<String, DslObject> findObjects ( Predicate<DslObject> closure) {
        return findAll ( DslObject.class,[],closure)
    }

    Map<String, DslProperty> findProperties ( Predicate<DslProperty> closure) {
        return findAll ( DslProperty.class,[],closure)
    }

    Map<String, DslModelItem> findItems (Predicate<DslModelItem> closure) {
        return findAll ( DslModelItem.class,[],closure)
    }

    String toSimplePath(String path) {
        if ( path.indexOf('#') != -1 ) {
            List<String> result = StringUtils.split(path, '.')
            result.removeAll ( str->str.startsWith('#'))
            return result.join('.')
        }
        return path
    }

    protected abstract <T extends DslModelItem> Map<String, T> findAll (Class<T> cls, List<String> path, Predicate<T> closure)

    DslModelItem applyRecursive (DslCopyFlag flag, JsonSchemaGenerator.SchemaType schemaType, Function < DslModelItem, DslModelItem > closure) {
        DslModelItem clone = (DslModelItem)this.copy(flag)
        return clone.applyAll([], schemaType, closure)
    }

    protected abstract DslModelItem applyAll (List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure)

    void traverse (Function<DslModelContext,Boolean> closure) {
        DslModelContext ctx = new DslModelContext(
                cls:DslModelItem,
                item:this,
                itemPath: [this]

        )
        traverseAll ( ctx,closure)
    }

    DslModelItem traverse (Class<? extends DslModelItem> cls, Function<DslModelContext,Boolean> closure) {
        DslModelContext ctx = new DslModelContext(
                cls:cls,
                item:this,
                itemPath: [this]

        )
        traverseAll ( ctx,closure)
        return this
    }

    protected abstract <T extends DslModelItem> void traverseAll (DslModelContext<T> ctx, Function<DslModelContext<T>,Boolean> closure)

    List<String> flatFields(String propertyPath) {
        List<String> result = []
        DslModelItem sub = path(propertyPath)
        Map<String,DslProperty> props = sub.findProperties( prop -> prop.persistent  )
        for ( entry in props ) {
            result.add(propertyPath + '.' + toSimplePath(entry.key))
        }
        return result
    }

    List<String> tableFields(String propertyPath) {
        List<String> result = []
        DslModelItem sub = propertyPath!=null?pathItems(propertyPath):this
        if  (sub instanceof DslObject && sub.objectProperties != null) {
            for ( entry in sub.objectProperties ) {

                if (!entry.value.persistent  )
                    continue
                String path = propertyPath ==null ? entry.key : propertyPath + '.' + entry.key
                if ( entry.value instanceof DslProperty ) {
                    if (entry.value.asProperty().type == DslType.Any )
                        continue

                    result.add(path)
                }
                else if ( entry.value instanceof DslObject )
                    result.addAll(tableFields(path) )
            }
        }

        return result
    }


    boolean getJson() {
        return jsonStorage == null ? true : jsonStorage
    }

}







