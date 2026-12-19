package com.gratex.bl.repository

import com.gratex.bl.dsl.DslReference
import com.gratex.bl.object.MapExt
import com.gratex.bl.utils.Pair
import groovy.transform.CompileStatic
import org.bson.conversions.Bson

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.Temporal
import java.util.function.Predicate

/**
 * Base trait for all enum cache repositories
 * @param <T>
 */
@CompileStatic
trait AbstractEnumCacheVersionedRepository extends AbstractVersionedRepository {

    MapExt searchByDate(List<MapExt> list, Temporal validOn) {
        for ( item in list ) {
            Pair<Temporal,Temporal> interval = versionInterval(item)

            LocalDateTime xValidOn
            if(validOn instanceof LocalDate){
                xValidOn = validOn.atStartOfDay()
            }else{
                xValidOn = (LocalDateTime)validOn
            }

            LocalDateTime xLeft
            if(interval.left() instanceof LocalDate){
                xLeft = ((LocalDate)interval.left()).atStartOfDay()
            }else{
                xLeft = (LocalDateTime)interval.left()
            }

            LocalDateTime xRight
            if(interval.right() instanceof LocalDate){
                xRight = ((LocalDate)interval.right()).atStartOfDay()
            }else{
                xRight = (LocalDateTime)interval.right()
            }

            if ( xValidOn >= xLeft && xValidOn < xRight)
                return item
        }

        return null
    }

    MapExt searchByRef(List<MapExt> list, Temporal validOn, DslReference ref) {
        Bson filter = ref.filterByValidOn.apply(validOn)
        Predicate<MapExt> test = bsonPredicate.create(filter)
        list.find( entity-> test.test(entity))
    }

}