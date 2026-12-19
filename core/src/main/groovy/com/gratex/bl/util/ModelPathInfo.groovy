package com.gratex.bl.util

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.PathInfo
import com.gratex.bl.dsl.*
import com.gratex.rqlAntlr.RqlException
import groovy.transform.CompileStatic

@CompileStatic
class ModelPathInfo implements PathInfo {
    DslObject model

    ModelPathInfo(DslObject model ) {
        this.model = model
    }

    void pathException(List<String> paths){

        List<String> act = []
        for(String s : paths){
            act.add(s)
            String printPath = act.join('.')
            DslModelItem x = model.path(printPath)
            if(x == null){
                throw new RqlException("Path "+printPath+" does not exist in the model").errorCode("fieldError")
            }
//            if(x instanceof DslProperty){
//                if(x.type == DslType.Json){
//                    return
//                }
//            }
            if(x instanceof DslObject){
                if(x.additionalProperties || x.additionalPropertiesAny){
                    return
                }
            }
            if(x instanceof DslOneOf){
                for( y in x.types){
                    if(y.additionalProperties || y.additionalPropertiesAny){
                        return
                    }
                }
            }
        }
    }

    @Override
    boolean isArray(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        return type instanceof DslArray
    }

/*
    @Override
    boolean isJsonData(List<String> paths) {
        List<String> copyPaths = new ArrayList<>(paths)
        for(;;) {

            if ( paths.isEmpty())
                return model.json

            DslModelItem type = model.path(paths.join('.'))
            if ( type instanceof DslProperty)
                continue

            DslObject dslObject
            if ( type instanceof DslArray ) {
                DslModelItem items = type.items
                if ( items instanceof DslObject)
                    dslObject = items
                if ( items instanceof DslOneOf )
                    dslObject = items.types.first()
            } else
                dslObject = type.asObject()

            if ( dslObject.subCollection != null)
                return type.json

        }
        DslModelItem type = model.path(paths.join('.'))
        return type instanceof DslArray
    }
*/

    String entityForeignKey( DslObject subModel ) {
        String parentProp = model.getEntityIdProperty().propertyId
        for ( prop in subModel.parentIdProperties ) {
            if ( parentProp.equals(prop.propertyId) || parentProp.equals(prop.parentIdName))
                return prop.propertyId
        }
        return parentProp
    }

    @Override
    Tuple2<String,String> getSubCollection(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslArray ) {
            DslModelItem items = type.items
            if ( items instanceof DslObject)
                return new Tuple2<>(items.subCollection.name, entityForeignKey(items))
            if ( items instanceof DslOneOf )
                for ( objModel in items.types)
                    return  new Tuple2<>(objModel.subCollection.name, entityForeignKey(objModel))
        } else if ( type instanceof DslObject )
            return new Tuple2<>(type.subCollection.name, entityForeignKey(type))
        return null
    }

    @Override
    boolean isReference(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslProperty ) {
            DslProperty p = (DslProperty)type
            return p.ref?.repository?.collectionName != null
        }
        return false
    }

    PathInfo getModelPathInfo(List<String> paths){
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslProperty ) {
            DslProperty p = (DslProperty)type
            return new ModelPathInfo( p.ref?.repository?.getModelBean()?.getModel() )
        }
        if(type instanceof DslArray){
            DslArray a = (DslArray) type
            if(a.items instanceof DslObject){
                return new ModelPathInfo( (DslObject) a.items)
            }
            // return new ModelPathInfo( a..ref?.repository?.getModelBean()?.getModel() )
        }
        return null
    }


    @Override
    Tuple2<String,String> getReference(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslProperty ) {
            DslProperty p = (DslProperty)type
            DslProperty fkProp =p.ref.model.versionGroupIdProperty ?:  p.ref.model.getEntityIdProperty()
            return new Tuple2<>(p.ref?.repository?.collectionName, fkProp?.propertyId )
        }
        return null
    }


    @Override
    String getEntityId() {
        return model.getEntityIdProperty()?.getPropertyId()
    }

    @Override
    boolean isDiacriticRemoved(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslProperty){
            return type.rqlSearch
        }

        return false
    }

    @Override
    boolean isSubCollection(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.path(paths.join('.'))
        if ( type instanceof DslArray ) {
            DslModelItem items = type.items
            if ( items instanceof DslObject)
                return items.subCollection != null
            if ( items instanceof DslOneOf )
                for ( objModel in items.types)
                    if ( objModel.subCollection != null)
                        return true
        } else if ( type instanceof DslObject )
            return type.subCollection != null
        return false
    }

    @Override
    String localized(List<String> paths) {
        pathException(paths)

        DslModelItem type = model.pathItems(paths.join('.'))
        if ( type == null )
            return null

        if (!type instanceof DslProperty)
            return null

        DslProperty prop = type.asProperty()
        if( prop.isLocalized() ){
            Locale lang = ApplicationEnvironment.tctx().getLanguage()
            if(lang != null){
                return lang.getLanguage()
            }
        }

        return null
    }

    @Override
    Type getType(List<String> paths) {
        getType(paths, true)
    }

    @Override
    Type getType(List<String> paths, boolean exception) {
        if(exception) {
            pathException(paths)
        }

        DslModelItem type = model.pathItems(paths.join('.'))
        if ( type == null )
            return null

        if (type instanceof DslObject || type instanceof DslOneOf )
            return Type.Object

        DslProperty prop = type.asProperty()
        Type.valueOf( prop.type.toString())

    }

    @Override
    String getSchema() {
        //TODO: database schema
        return null
    }

    @Override
    List<String> mapColumn( String columnName ){
        String appCol = columnName
        if ( model.columnMap != null ) {
            String mapCol = model.columnMap.get(columnName)
            if ( mapCol != null )
                appCol = mapCol
        }

        return StringUtils.split(appCol, '_')
    }

}
