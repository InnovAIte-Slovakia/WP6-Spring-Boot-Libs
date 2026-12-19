package com.gratex.bl.rql.mongo

import com.gratex.bl.database.IMapInfo
import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic

@CompileStatic
interface MapInfoFactory {

    /**
     *
     * @param pathInfo
     * @return must return MapInfo for SQL driver
     */
    IMapInfo mapInfo(String schema, DslObject model)

}
