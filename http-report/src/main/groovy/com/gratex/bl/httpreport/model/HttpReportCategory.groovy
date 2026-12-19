package com.gratex.bl.httpreport.model

import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.from

@Component
@CompileStatic
class HttpReportCategory extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        return from(enumEntity.model).name("Report category")
                .description("Report category")
    }
}

