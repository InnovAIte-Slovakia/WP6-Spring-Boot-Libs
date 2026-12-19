package com.gratex.bl.model


import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslProperty
import groovy.transform.CompileStatic
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component

@CompileStatic
@Component
class CoreEntityModelExtension implements EntityModelExtension, ApplicationContextAware {

    ApplicationContext applicationContext

    @Override
    void afterInit(DslObject model) {
        /*  ModelUtils.applyRecursive(model) { ModelContext ctx->
            if ( ctx.meta instanceof Map ) {
                 Map map = (Map) (ctx.meta)
                 if ( map.ref instanceof Map ) {
                     Map ref = (Map)map.ref
                     if ( ref.repositoryName != null  ) {
                         if ( ref.repository == null)
                             ref.repository = applicationContext.getBean(ref.repositoryName.toString())
                     }
                 }


         }   }*/

        DslModelItem _id = model.selectOne('_id')
        if ( _id != null) {  //this applies only for regular entity models
            Map<String, DslProperty> projectionExcludeMap = model.findProperties { DslProperty prop->
                prop.projectionExclude
            }
            List<String> projectionExcludeProperties = projectionExcludeMap?.keySet()?.toList()

            Map<String, DslProperty> projectionExcludeReadMap = model.findProperties { DslProperty prop->
                prop.projectionExcludeRead
            }

            List<String> projectionExcludeReadProperties = projectionExcludeReadMap?projectionExcludeReadMap.keySet().toList():null
            if ( projectionExcludeReadProperties == null )
                projectionExcludeReadProperties = projectionExcludeProperties
            else if ( projectionExcludeProperties != null)
                projectionExcludeReadProperties.addAll(projectionExcludeProperties)

            model.projectionExcludeProperties = projectionExcludeProperties
            model.projectionExcludeReadProperties = projectionExcludeReadProperties

            Map<String, DslProperty> projectionIncludeMap = model.findProperties { DslProperty prop->
                prop.projectionInclude
            }
            model.projectionIncludeProperties = projectionIncludeMap?.keySet()?.toList()
        }
    }
}
