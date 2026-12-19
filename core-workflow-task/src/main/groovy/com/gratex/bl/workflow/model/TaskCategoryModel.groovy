package com.gratex.bl.workflow.model


import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EnumEntity
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class TaskCategoryModel extends EntityModel {

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        return from(enumEntity.model.name("Task category").description("Task category"),
                object( [
                        roles : array(string())
                ])

        )

    }
}
