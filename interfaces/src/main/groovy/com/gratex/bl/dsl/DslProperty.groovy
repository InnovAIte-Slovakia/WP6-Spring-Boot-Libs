package com.gratex.bl.dsl

import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.springframework.util.Assert

import java.time.LocalDate
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

/**
 * Property contains value. Value can be of simple type, object, array or object choice.
 */
@CompileStatic
class DslProperty extends DslModelItem<Map> {

    DslType type
    boolean entityId
    boolean itemId
    boolean parentId
    String parentIdName
    boolean rootId
    boolean generated
    boolean identity
    boolean localized
    boolean unicode
    boolean rqlSearch
    boolean versionGroupId
 //   boolean versionInterval
    boolean dmsId
    boolean primaryKey

    Object defaultValue

    boolean oneOfId
    List enumValues

    String regexp
    String format
    Integer maxLength
    Integer minLength
    BigDecimal multipleOf
    Number minimum
    Number maximum
    Number exclusiveMinimum
    Number exclusiveMaximum
    DslReference ref
    Integer precision
    String importName
    String columnName

    String forceIndex

    int minLengthSearch
    Boolean dbRequired

    static final int DECIMAL_PRECISION_DEFAULT = 4

    LocalDate partitionByMonthStart
    int partitionByMonthSpan

    DslProperty name (String name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslProperty name (Map<String,String> name) {
        this.name = new LocalizedString(name)
        return this
    }

    DslProperty description (String description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslProperty description (Map<String,String> description) {
        this.description = new LocalizedString(description)
        return this
    }

    DslProperty regexp (String regexp) {
        this.regexp = regexp
        return this
    }

    DslProperty format (String format) {
        this.format = format
        return this
    }
    DslProperty importName (String importName) {
        this.importName = importName
        return this
    }

    DslProperty columnName (String columnName) {
        this.columnName = columnName
        return this
    }


    DslProperty forceIndex (String indexName) {
        this.forceIndex = indexName
        return this
    }

    /**
     * Property is required
     * @param value set property as required if true
     * @return
     */
    DslProperty required (boolean value = true) {
        this.required = value
        return this
    }

    DslProperty calculated (boolean value = true) {
        this.calculated = value
        return this
    }

    DslProperty persistent (boolean value = true) {
        this.persistent = value
        return this
    }

    DslProperty json (boolean value = true) {
        this.jsonStorage = value
        return this
    }

    DslProperty dmsId (boolean value = true) {
        this.dmsId = value
        return this
    }

    DslProperty projectionExcludeRead (boolean value = true) {
        this.projectionExcludeRead = value
        return this
    }

    DslProperty projectionExclude (boolean value = true) {
        this.projectionExclude = value
        return this
    }

    DslProperty projectionInclude (boolean value = true) {
        this.projectionInclude = value
        return this
    }

    DslProperty skipHistory (boolean value = true) {
        this.skipHistory = value
        return this
    }

    DslProperty revisionId (boolean value = true) {
        this.revisionId = value
        return this
    }

    DslProperty resolve (boolean value = true) {
        this.resolve = value
        return this
    }

    DslProperty framework (boolean value = true) {
        this.framework = value
        return this
    }

    DslProperty precision (int value) {
        this.precision = value
        return this
    }

    int decimalRounding() {
        return this.precision?:DECIMAL_PRECISION_DEFAULT
    }

    DslProperty minLengthSearch (int value) {
        this.minLengthSearch = value
        return this
    }

    DslProperty minLength (int value) {
        this.minLength = value
        return this
    }

    DslProperty maxLength (int value) {
        this.maxLength = value
        return this
    }

    DslProperty multipleOf (BigDecimal value) {
        this.multipleOf = value
        return this
    }

    DslProperty minimum (Number value) {
        this.minimum = value
        return this
    }

    DslProperty maximum (Number value) {
        this.maximum = value
        return this
    }

    DslProperty exclusiveMinimum (Number value) {
        this.exclusiveMinimum = value
        return this
    }

    DslProperty exclusiveMaximum (Number value) {
        this.exclusiveMaximum = value
        return this
    }

    DslProperty internal (boolean value = true) {
        this.internal = value
        return this
    }

    /**
     * Property of type string is optionally localized
     * @param value set property as localized if true
     * @return
     */
    DslProperty localized (boolean value = true) {
        Assert.isTrue(type == DslType.String, "Only string property can be localized")
        this.localized = value
        return this
    }

    DslProperty unicode (boolean value = true) {
        Assert.isTrue(type == DslType.String, "Only string property can be unicode")
        this.unicode = value
        return this
    }

    DslProperty versionGroupId (boolean value = true) {
        this.versionGroupId = value
        return this
    }

/*
    DslProperty versionInterval (boolean value = true) {
        this.versionInterval = value
        return this
    }
*/

    DslProperty itemId (boolean value = true) {
        this.itemId = value
        return this
    }

    DslProperty parentRef() {
        parentId().calculated().internal()
    }
    DslProperty primaryKey (boolean value = true) {
        this.primaryKey = value
        if ( value )
            required = true
        return this
    }
    DslProperty parentId (boolean value = true) {
        this.parentId = value
        return this
    }

    DslProperty parentIdName (String value) {
        this.parentIdName = value
        return this
    }

    DslProperty rootId (boolean value = true) {
        this.rootId = value
        return this
    }
    DslProperty generated (boolean value = true) {
        this.generated = value
        return this
    }
    DslProperty rqlSearch (boolean value = true) {
        this.rqlSearch = value
        return this
    }

    DslProperty identity (boolean value = true) {
        this.identity = value
        return this
    }

    DslProperty entityId (boolean value = true) {
        this.entityId = value
        return this
    }

    DslProperty defaultValue(Object value){
        this.defaultValue = value
        return this
    }

    DslProperty enumValues(List values) {
        this.enumValues = values
        return this
    }

    DslProperty oneOfId (List values) {
        this.enumValues = values
        this.oneOfId = true
        return this
    }

    DslProperty oneOfId (Boolean value = true) {
        this.oneOfId = value
        return this
    }

    DslProperty dbRequired (Boolean value = true) {
        this.dbRequired = value
        return this
    }

    DslProperty ref(EntityRepository repository,boolean checkConstraint) {

        this.ref = new DslReference( checkConstraint: checkConstraint)
        this.ref.repository(repository)
        return this
    }

    DslProperty ref(String repository,boolean checkConstraint) {
        this.ref = new DslReference(repositoryName: repository, checkConstraint: checkConstraint)
        return this
    }

    DslProperty ref(String repository,List<String> resolve = null, boolean checkConstraint = true) {
        this.ref = new DslReference( resolve: resolve, checkConstraint: checkConstraint)
        this.ref.repository(repository)
        return this
    }

    DslProperty ref(EntityRepository repository,List<String> resolve = null, boolean checkConstraint = true) {
        this.ref = new DslReference( resolve: resolve,  checkConstraint: checkConstraint)
        this.ref.repository(repository)
        return this
    }

    DslProperty ref(List<? extends Map> data) {
        this.ref = new DslReference().data(data)
        return this
    }
    DslProperty ref(DslReference reference) {
        this.ref = reference
        return this
    }

    DslProperty additionalPropertiesRef(EntityRepository repository,boolean checkConstraint) {
        this.additionalPropertiesRef = new DslReference(checkConstraint: checkConstraint)
        this.additionalPropertiesRef.repository(repository)
        return this
    }

    DslProperty additionalPropertiesRef(String repository,boolean checkConstraint) {
        this.additionalPropertiesRef = new DslReference(repositoryName: repository, checkConstraint: checkConstraint)
        return this
    }

    DslProperty additionalPropertiesRef(String repository,List<String> resolve = null, boolean checkConstraint = true) {
        this.additionalPropertiesRef = new DslReference(repositoryName: repository, resolve: resolve, checkConstraint: checkConstraint)
        return this
    }

    DslProperty additionalPropertiesRef(EntityRepository repository,List<String> resolve = null, boolean checkConstraint = true) {
        this.additionalPropertiesRef = new DslReference( resolve: resolve,  checkConstraint: checkConstraint)
        this.additionalPropertiesRef.repository(repository)
        return this
    }

    DslProperty additionalPropertiesRef(List<Map> data) {
        this.additionalPropertiesRef = new DslReference().data(data)
        return this
    }
    DslProperty additionalPropertiesRef(DslReference reference) {
        this.additionalPropertiesRef = reference
        return this
    }

    DslProperty partitionByMonth(LocalDate start , int monthSpan) {
        partitionByMonthStart = start
        partitionByMonthSpan = monthSpan
        primaryKey (true)
    }

    String getPartitionSuffix() {
        partitionByMonthStart.toString().replace('-','_') + '_' +
                partitionByMonthSpan.toString()
    }

    String getPartitionFunctionName() {
        "pf_" + propertyId
    }

    String getPartitionSchemaName() {
        "ps_" + propertyId
    }

    @Override
    DslProperty copy(DslCopyFlag ... flags ) {
        DslProperty result = new DslProperty()
        mergeTo(result, DslCopyFlag.All)
        // mergeTo combines flags with AND/OR semantics, copy the base values verbatim
        result.jsonStorage = this.jsonStorage
        result.readPermissions = this.readPermissions == null ? null : new LinkedList<>(this.readPermissions)
        result.writePermissions = this.writePermissions == null ? null : new LinkedList<>(this.writePermissions)

        result.type = type
        result.entityId = entityId
        result.itemId = itemId
        result.parentId = parentId
        result.parentIdName = parentIdName
        result.primaryKey = primaryKey
        result.rootId = rootId
        result.localized = localized
        result.unicode = unicode
        result.versionGroupId = versionGroupId
        result.generated = generated
        result.rqlSearch = rqlSearch
        result.identity = identity
        result.dmsId = dmsId
        result.precision = precision
        result.maxLength = maxLength
        result.minLength = minLength
        result.minLengthSearch = minLengthSearch
        result.multipleOf = multipleOf
        result.minimum = minimum
        result.maximum = maximum
        result.exclusiveMinimum = exclusiveMinimum
        result.exclusiveMaximum = exclusiveMaximum
        result.regexp = regexp
        result.format = format
        result.importName = importName
        result.columnName = columnName
        result.forceIndex = forceIndex
        result.enumValues = enumValues
        result.oneOfId = oneOfId
        result.defaultValue = defaultValue
        result.partitionByMonthStart = partitionByMonthStart
        result.partitionByMonthSpan = partitionByMonthSpan
        result.dbRequired = dbRequired
        result.ref = (DslReference) ref?.copy()
        return result
    }

    @Override
    Map saveModel() {
        Map map = super.saveModel()
        Assert.notNull(this.type, "Property type is null")
        String typeStr = this.type.toString()
        map.type = typeStr[0].toLowerCase() + typeStr.substring(1)

        if ( this.localized)
            map.localized = true
        if ( this.unicode)
            map.unicode = true
        if ( this.versionGroupId )
            map.versionGroupId = true
 /*       if ( this.versionInterval )
            map.versionInterval = true*/
        if ( this.regexp != null )
            map.regexp = this.regexp
        if ( this.format != null )
            map.format = this.format
        if ( this.importName != null )
            map.importName = this.importName
        if ( this.columnName != null )
            map.columnName = this.columnName
        if ( this.forceIndex != null )
            map.forceIndex = this.forceIndex
        if ( this.itemId )
            map.itemId = true
        if ( this.parentId )
            map.parentId = true
        if ( this.parentIdName != null )
            map.parentIdName = this.parentIdName
        if ( this.primaryKey )
            map.primaryKey = true
        if ( this.rootId )
            map.rootId = true
        if ( this.dmsId )
            map.dmsId = true
        if ( this.precision != 0 )
            map.precision = this.precision
        if ( this.minLengthSearch != 0 )
            map.minLengthSearch = this.minLengthSearch
        if ( this.minLength != 0 )
            map.minLength = this.minLength
        if ( this.maxLength != 0 )
            map.maxLength = this.maxLength
        if ( this.multipleOf != null )
            map.multipleOf = this.multipleOf
        if ( this.minimum != null )
            map.minimum = this.minimum
        if ( this.maximum != null )
            map.maximum = this.maximum
        if ( this.exclusiveMinimum != null )
            map.exclusiveMinimum = this.exclusiveMinimum
        if ( this.exclusiveMaximum != null )
            map.exclusiveMaximum = this.exclusiveMaximum

        if ( this.defaultValue != null )
            map.default = this.defaultValue
        if ( this.enumValues != null )
            map.enum = this.enumValues
        if ( this.oneOfId )
            map.oneOfId = true

        if ( this.generated )
            map.generated = true

        if ( this.rqlSearch )
            map.rqlSearch = true

        if ( this.identity )
            map.identity = true

        if ( this.entityId )
            map.entityId = true

        if (this.dbRequired != null )
            map.dbRequired = this.dbRequired

        if ( this.partitionByMonthStart != null )
            map.partitionByMonthStart = partitionByMonthStart
        if ( this.partitionByMonthSpan != 0 )
            map.partitionByMonthSpan = partitionByMonthSpan

        if ( this.ref != null )
            map.ref = this.ref.saveModel()

        return map
    }

    DslProperty inputRule(String name, Consumer<RuleContext> rule) {
        addInputRule( new DslFunction().name(name), rule)
        return this
    }

    DslProperty inputRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInputRule( closure, rule)
        return this
    }

    DslProperty inputValidation(String name, Consumer<RuleContext> rule) {
        addInputValidation( new DslFunction().name(name), rule)
        return this
    }

    DslProperty inputValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addInputValidation( closure, rule)
        return this
    }


    DslProperty initRule(String name, Consumer<RuleContext> rule) {
        addInitRule( new DslFunction().name(name), rule)
        return this
    }

    DslProperty initRule(DslFunction closure, Consumer<RuleContext> rule) {
        addInitRule( closure, rule)
        return this
    }


    DslProperty deleteRule(String name, Consumer<RuleContext> rule) {
        addDeleteRule( new DslFunction().name(name), rule)
        return this
    }

    DslProperty deleteRule(DslFunction closure, Consumer<RuleContext> rule) {
        addDeleteRule( closure, rule)
        return this
    }

    DslProperty saveRule(String name, Consumer<RuleContext> rule) {
        addSaveRule( new DslFunction().name(name), rule)
        return this
    }

    DslProperty saveRule(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveRule( closure, rule)
        return this
    }

    DslProperty saveValidation(String name, Consumer<RuleContext> rule) {
        addSaveValidation( new DslFunction().name(name), rule)
        return this
    }

    DslProperty saveValidation(DslFunction closure, Consumer<RuleContext> rule) {
        addSaveValidation(closure, rule)
        return this
    }

    DslProperty readRule(String name, Consumer<RuleContext> rule) {
        addReadRule( new DslFunction().name(name), rule)
        return this
    }

    DslProperty readRule(DslFunction closure, Consumer<RuleContext> rule) {
        addReadRule( closure, rule)
        return this
    }

    @Override
    DslProperty createIndex(DslIndex index) {
        super.createIndex(index)
        return this
    }

    DslProperty checkUnique() {
        super.createIndex(DslFactory.index().unique(true).applicationUniqueCheck(true))
        return this
    }

    DslProperty applicationCheckUnique() {
        super.createIndex(DslFactory.index().applicationUniqueCheck(true))
        return this
    }

    DslProperty createIndex(boolean unique = false) {
        super.createIndex(DslFactory.index().unique(unique))
        return this
    }

    DslProperty createCacheIndex(boolean unique = false) {
        super.createIndex(DslFactory.index().unique(unique).cache())
        return this
    }

    DslProperty dropIndex(String name=null) {
        super.dropIndex(name)
        return this
    }

    DslProperty extension(Map extension) {
        super.extension(extension)
        return this
    }

    @Override
    protected <T extends DslModelItem> Map<String,T> findAll (Class<T> cls, List<String> path, Predicate<T> closure) {
        if ( cls.isAssignableFrom(this.class) && closure.test((T)this)) {
            Map<String,T> result = [:]
            String pathStr = path.join('.')
            result.put (pathStr, (T)this)
            return result
        }

        return null
    }


    @Override
    protected <T extends DslModelItem> void traverseAll (DslModelContext<T> ctx, Function<DslModelContext<T>,Boolean> closure) {
        ctx.item = (T)this
        if (ctx.cls.isAssignableFrom(this.class))
            closure.apply(ctx)
    }

    @Override
    protected DslModelItem applyAll (List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure){
        if ( this.schemaType == null )
            this.schemaType = schemaType
        return closure.apply(this)
    }

    DslProperty schemaType(JsonSchemaGenerator.SchemaType value) {
        this.schemaType = value
        return this
    }

}