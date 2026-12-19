package com.gratex.bl.repository

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslReference
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.EntityFinder
import com.gratex.bl.interfaces.persistence.EntityRepositoryExtension
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.model.EntityModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import com.gratex.bl.utils.Pair
import com.gratex.bl.utils.filters.BsonPredicate
import com.mongodb.BasicDBObject
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.bson.conversions.Bson
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Value

import java.time.LocalDate
import java.time.temporal.Temporal

import static com.mongodb.client.model.Filters.*
import static com.mongodb.client.model.Projections.include

/**
 * Base trait for all enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractVersionedRepository implements EntityVersionedRepository, InitializingBean {

    String versionGroupIdField
    String versionIntervalField
//    Boolean validateOverlappingVersions = true


    abstract EntityRepositoryExtension getExtensionBean()
    abstract BsonPredicate getBsonPredicate()

    @Value('${versioned.toMode:GT_GTE}')
    ToMode toMode = ToMode.GT_GTE

    ToMode toMode(){
        return toMode
    }

    static enum ToMode{
        GT_GTE, GT

        BasicDBObject mapFromTo(String field, Temporal val){
            if(this.ordinal() == GT_GTE.ordinal()){
                return val instanceof LocalDate ? gte( field , val): gt( field , val)
            }else{
                return gt(field, val)
            }
        }

        BasicDBObject mapOn(String field, Temporal val){
            if(this.ordinal() == GT_GTE.ordinal()){
                gte( field , val)
            }else{
                return gt(field, val)
            }
        }
    }

    FromMode fromMode(){
        return FromMode.LTE
    }

    enum FromMode{
        LTE

        BasicDBObject map(String field, Temporal val){
            return lte(field, val)
        }
    }

    void initModel(DslObject model) {

        Map<String, DslModelItem> props = model.objectProperties
        if ( props != null )
            for ( entry in props) {
                if ( entry.value instanceof DslProperty) {
                    DslProperty prop = entry.value.asProperty()
                    if (prop.versionGroupId)
                        versionGroupIdField = entry.key
                } else if ( entry.value instanceof DslObject) {
                    DslObject prop = entry.value.asObject()
                    if ( prop.versionInterval )
                        versionIntervalField = entry.key
                }
            }

        Assert.notNull(versionGroupIdField)?.message("Version group id field is null")
        Assert.notNull(versionIntervalField)?.message("Version interval field is null")

    }

    Pair emptyVersionInterval() {
        return new Pair(EntityModel.MIN_DATE_TIME,EntityModel.MAX_DATE_TIME )
    }

    @Override
    Bson validOnFilter(Temporal validOn) {
        and(
                fromMode().map( versionIntervalField() + '.from' , validOn),
                toMode().mapFromTo(versionIntervalField() + '.to', validOn)
        )
    }

    @Override
    Bson validOnFilter(Temporal validFrom, Temporal validTo) {
        return and(
                fromMode().map(versionIntervalField() + '.from', validTo),
                toMode().mapOn(versionIntervalField() + '.to', validFrom)
            )
    }

    @Override
    EntityFinder findValidOn(Temporal validOn) {
        find(validOnFilter (validOn))
    }

    @Override
    void validateOverlappingVersions(MapExt entity, TransactionContext ctx){

        if (getExtensionBean() != null && !getExtensionBean().validateOverlappingVersions(ctx))
            return

        Bson extensionFilter = getExtensionBean()?.overlappingVersionsFilter(ctx)
        if ( extensionFilter != null ) {
            if ( !getBsonPredicate().create(extensionFilter).test(entity))
                return
        }

        String versionGroupId = versionGroupId(entity)
        String entityId = entityId(entity)
        Pair<Temporal, Temporal> interval = versionInterval(entity)

        ctx.lock( "version#" + beanName + '#' + versionGroupId)
        long count = find(and(
                eq(versionGroupIdField(), versionGroupId ),
                ne(entityIdField(), entityId),
                fromMode().map( versionIntervalField() + '.from' , interval.right()),
                toMode().mapFromTo(versionIntervalField() + '.to', interval.left())
        )).securityFilter(false).filter(extensionFilter).count()

        if ( count > 0 ) {
            throw new FrameworkException( ValidationExceptions.VERSION_INTERVAL_ERROR,null )
        }
    }

    @Override
    Bson versionProjection() {
        include(
                versionGroupIdField(),
                versionIntervalField() + '.from',
                versionIntervalField() + '.to',
                entityIdField())
    }

    @Override
    String versionGroupId(MapExt entity) {
        return ((Map)entity)[versionGroupIdField()]?.toString()
    }

    @Override
    String versionGroupIdField() {
        return versionGroupIdField
    }

    @Override
    Pair<Temporal,Temporal> versionInterval(MapExt entity) {

        def interval = ((Map) entity)[versionIntervalField()]
        if (interval == null)
            return emptyVersionInterval()

        Assert.isTrue(interval instanceof Map)?.message("Interval must be of type Map $interval")
        Map map = (Map) interval
        Object from = map.from ?: EntityModel.MIN_DATE
        Object to = map.to ?: EntityModel.MAX_DATE

        Assert.isTrue(from instanceof Temporal)?.message("Interval.from must be of type BaseLocal $interval")
        Assert.isTrue(to instanceof Temporal)?.message("Interval.to must be of type BaseLocal $interval")

        return new Pair<>((Temporal)from, (Temporal)to)

    }

    @Override
    String versionIntervalField(){
        return versionIntervalField
    }

    @Override
    Map<Object,MapExt> findEntityByGroupId (Collection<Object> versionGroupIds, Temporal validOn, DslReference ref,
                                            Bson projection = null){
        EntityFinder finder = ref != null && ref.filterByValidOn!=null?
                find().filter( ref.filterByValidOn.apply(validOn)):
                findValidOn(validOn )

        finder.filter(Filters.in(versionGroupIdField(),versionGroupIds))

        if ( projection != null )
            finder.projection( projection )
        else if ( ref != null && ref.projection != null)
            finder.projection(ref.projection.get())

        Map<Object,MapExt> result = [:]
        List<MapExt> entities = finder.toArray()
        for ( entity in entities ) {
            result.put( versionGroupId(entity), entity )
        }
        return result

    }

    @Override
    Map<Object,Object> findEntityIdByGroupId (Collection<Object>  versionGroupIds, Temporal validOn, DslReference ref){
        Map<Object,MapExt> entities = findEntityByGroupId (versionGroupIds, validOn, ref,
                    include(entityIdField() ,versionGroupIdField()))

        Map<Object,Object> result = [:]
        for ( entry in entities )
            result.put ( entry.key, entityId( entry.value) )

        return result

    }

    MapExt findEntityByGroupId (Object versionGroupId, Temporal validOn, DslReference ref, Bson projection = null) {
        Map<Object,MapExt> entities = findEntityByGroupId( [versionGroupId], validOn, ref, projection)
        if ( entities.isEmpty())
            return null
        return entities.values().first()
    }

    Object findEntityIdByGroupId (Object versionGroupId, Temporal validOn, DslReference ref) {
        Map<Object,Object> ids = findEntityIdByGroupId( [versionGroupId], validOn, ref)
        if ( ids.isEmpty())
            return null
        return ids.values().first()

    }


}