
package com.gratex.bl.dsl

import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.meta.MapObject
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.springframework.util.Assert

import java.util.function.Function

@CompileStatic
class DslFactory {

    static DslObject object(Map<String,? extends DslModelItem> properties=null ) {//here cannot be static typed Map<String,DslItem> due to groovy bugs
        DslObject obj = new DslObject()
        obj.properties(properties)
        return obj
    }
    static DslObject from(DslObject ... objects ) {
        Assert.notNull ( objects.length , "Object list cannot be empty")
        DslObject obj = new DslObject()
        //mixin logic, next item overrides existing properties completely if name exists.
        Class < ? extends MapObject> javaRootClass
        for ( item in objects ) {
            if ( item == null )
                continue
            if ( item.javaRootClass != null)
                javaRootClass = item.javaRootClass
            item.mergeToObject(obj)

        }

        if ( objects.length > 1) {  //multiple inheritance requires a separate class
            obj.beanPath = null
            obj.javaRootClass = null
            obj.className = null

            if ( javaRootClass != null)
                obj.baseClass = javaRootClass.getName()
            else
                obj.baseClass = null
        }

        return obj
    }

    //complex type
    static DslArray array(DslModelItem items = null){
        DslArray arr = new DslArray()
        arr.items = items
        return arr
    }

    /**
     * Array type property
     * @param array
     */
    static DslOneOf oneOf(List<DslObject> types) {
        DslOneOf prop = new DslOneOf()
        prop.types = types.findAll(item -> item != null )
        return prop
    }

    static DslOneOf oneOf(DslObject ... types) {
        DslOneOf prop = new DslOneOf()
        prop.types = types.toList().findAll(item -> item != null )
        return prop
    }


    /**
     * Simple type property
     * @param type
     */
    static DslProperty property(DslType type) {
        DslProperty prop = new DslProperty()
        prop.type = type
        return prop
    }

    static DslProperty string() {
        property( DslType.String )
    }
    static DslProperty int32() {
        property( DslType.Int )
    }
    static DslProperty int64() {
        property( DslType.Long )
    }
    static DslProperty bool() {
        property( DslType.Boolean )
    }
    static DslProperty double64() {
        property( DslType.Double )
    }
    static DslProperty decimal() {
        property( DslType.Decimal )
    }
    static DslProperty currency() {
        property( DslType.Currency )
    }
    static DslProperty date() {
        property( DslType.Date )
    }
    static DslProperty time() {
        property( DslType.Time )
    }
    static DslProperty dateTime() {
        property( DslType.Datetime )
    }
    static DslProperty dateTimeOffset() {
        property( DslType.DatetimeOffset )
    }
    static DslProperty objectId() {
        property( DslType.ObjectId )
    }
    static DslProperty duration() {
        property( DslType.Duration )
    }
    static DslProperty binary() {
        property( DslType.Binary )
    }
    static DslProperty json() {
        property( DslType.Json )
    }
    static DslProperty any() {
        property( DslType.Any )
    }
    static DslIndex index (List<String> properties) {
        return new DslIndex().fields(properties)
    }

    static DslIndex index (String name, List<String> properties ) {
        return new DslIndex( name:name).fields(properties)
    }

    static DslIndex index (Map<String,Integer> properties) {
        return new DslIndex().fields(properties)
    }

    static DslIndex index (String name=null, Map<String,Integer> properties = null) {
        return new DslIndex( name:name).fields(properties)
    }

    static DslReference reference (EntityRepository repository = null) {
        return new DslReference( repository: repository )
    }

    static DslSubCollection collection (String name) {
        return new DslSubCollection(name)
    }

    static DslWorkflow workflow () {
        return new DslWorkflow()
    }

    static DslState state () {
        return new DslState()
    }

    static DslAction action () {
        return new DslAction()
    }

    static DslTask task(){
        return new DslTask()
    }

    static DslActivities activities(DslActivity ... activities) {
        return new DslActivities().activity(activities)
    }

    static DslActivity activity(String code) {
        return new DslActivity().code(code)
    }

    static DslAction responseAction (Function<EntityContext, Map> function) {
        return new DslResponseAction().response(function)
    }

    static MapExt emptyMap() {
        DslObject model = new DslObject().additionalProperties()
        return MapExt.create(model)
    }

    static DslFunction function(String name) {
        return new DslFunction().name(name)
    }

    static String getBeanName(String path) {
        return path.split("\\.").last()
    }

    static String entityClassName( String beanPath ) {
        String beanName = getBeanName(beanPath)
        String namespace = beanPath.replace("." + beanName + "Model","").replace("." + beanName, "")
        namespace = namespace.replaceAll("\\.model", "\\.entity")
        namespace + "." + beanName.replace("Model","").capitalize() + "Entity"

    }

    static String entityShortClassName( String beanPath ) {
        String entityClassName = entityClassName(beanPath)
        entityClassName.split("\\.").last()
    }

    static String getClassName( DslOneOf item ) {
        if(item.className != null) {
            return item.className
        }

        item.className = transformClassName (item.propertyId)
        return item.className
    }

    static String getClassName( DslObject item ) {
        if(item.className != null) {
            return item.className
        }

        item.className = transformClassName (item.propertyId)

        return item.className
    }

    static String transformClassName ( String type) {
        if ( type == null )
            return null

        if ( !type.endsWith("ss") ) { //transform english plural to singular
            if (type.endsWith("ses")) {
                type = type.substring(0, type.length() - 2)
            }

            if (type.endsWith("s") && !type.endsWith('ies'))
                type = type.substring(0, type.length() - 1)
        }

        if(type.startsWith("_")) {
            type = type.replaceFirst("_", "")
        }

        return type.capitalize()
    }
}
