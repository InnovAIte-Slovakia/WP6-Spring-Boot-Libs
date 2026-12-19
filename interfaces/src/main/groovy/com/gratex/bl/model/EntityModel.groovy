// Modified by AI Kilo Code, used model google/claude-sonnet-5-5: removed Map metadata (structure -> Dsl only), removed loadModel
package com.gratex.bl.model

import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.util.Assert

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * base class for all entity models containing metadata
 * classes derived from entity model should be spring beans annotated with @Component
 */
@CompileStatic
abstract class EntityModel extends MetaInfoModel {

    static final LocalDateTime MIN_DATE_TIME = LocalDateTime.of(1900,1,1,0,0,0)
    static final LocalDateTime MAX_DATE_TIME = LocalDateTime.of(9999,1,1,0,0,0)

    static final LocalDate MIN_DATE = LocalDate.of(1900,1,1)
    static final LocalDate MAX_DATE = LocalDate.of(9999,1,1)


    @Autowired(required=false)
    List<EntityModelExtension> extensions

    DslModelItem dslModelItem

    DslObject getModel() {
        if(dslModelItem instanceof DslObject) {
            return (DslObject) dslModelItem
        }
        throw new RuntimeException("in "+this.getClass()+" dslModelItem is not DslObject "+dslModelItem)
    }

    @Override
    void afterPropertiesSet() {
        super.afterPropertiesSet()

        Assert.isTrue(structure instanceof DslModelItem,
                "init() of ${getClass().name} must return DslModelItem, but returned: ${structure?.getClass()?.name}")
        dslModelItem = (DslModelItem) structure

        Class thisClass = this.getClass()
        extensions = extensions?.findAll ( extension -> {
            Iterable<Class<? extends EntityModel>> cls = extension.applyTo()
            dslModelItem instanceof DslObject &&
                    (cls== null || cls.contains(thisClass))
        })

        if ( extensions != null ) {
            //apply all global extensions
            for (extension in extensions)
                if (extension.applyTo() == null)
                    extension.afterInit(this.model)

            // apply all class specific extensions
            for (extension in extensions)
                if (extension.applyTo()?.contains(getClass())) {
                    extension.afterInit(this.model)
                }

        }

        dslModelItem.build()
        if ( dslModelItem instanceof DslObject ) {
            dslModelItem.beanPath = this.class.name
            if ( dslModelItem.useJavaClass )
                dslModelItem.javaNativeClass(this)
        }

    }

    List<? extends Map> data() { null }

    DslObject getRevision() {
        return getModel().include(['_revision'])
    }

}
