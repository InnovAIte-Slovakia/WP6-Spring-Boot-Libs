package com.gratex.bl.repository

import com.gratex.bl.database.MapInfo
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.rql.mongo.MapInfoFactory
import com.gratex.bl.util.ModelPathInfo
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component

@Component
@CompileStatic
class SqlMapInfoFactory implements MapInfoFactory {

    @Override
    MapInfo mapInfo(String schema, DslObject model) {
        return new SqlModelMapInfo(modelPathInfo: new ModelPathInfo(model), schema : schema)
    }

}
