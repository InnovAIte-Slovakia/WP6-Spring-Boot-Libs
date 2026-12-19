package com.gratex.bl.model

import com.gratex.bl.application.ApplicationEnvironment
import groovy.transform.CompileStatic

@CompileStatic
interface DiagramModel {
     List<String> getModules()
     Iterable<? extends EntityModel> applyTo()
     default List<? extends EntityModel> beans( Iterable<Class<? extends EntityModel>> beanClasses) {
          beanClasses.collect( item -> ApplicationEnvironment.applicationContext.getBean(item))
     }
}