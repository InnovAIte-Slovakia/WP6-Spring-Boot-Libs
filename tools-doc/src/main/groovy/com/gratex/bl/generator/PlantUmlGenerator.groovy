/*
package com.gratex.bl.generator

import clojure.java.api.Clojure
import clojure.lang.IFn
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.util.UmlGenerator
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component


@Component
@CompileStatic
class PlantUmlGenerator implements UmlGenerator {

    IFn generator
    IFn genModels

    PlantUmlGenerator() {
        IFn require = Clojure.var("clojure.core", "require")
        require.invoke(Clojure.read("com.gratex.bl.generator.plantuml-generator"))
        generator = Clojure.var("com.gratex.bl.generator.plantuml-generator", "generate-model")
        genModels = Clojure.var("com.gratex.bl.generator.plantuml-generator", "generate-models")
    }

    Map generateModel( String name, def model) {
        //(Map)generator.invoke(name, model)
        //PlantUmlMaker.generate(name, (DslObject) model)
        PlantUmlMaker pum = new PlantUmlMaker()
        pum.generate(name, [(DslObject) model])
    }

    Map generateModels( String name, List models) {
        PlantUmlMaker pum = new PlantUmlMaker()
        pum.generate(name, models)
    }

    Map generateModels(def models){(Map)genModels.invoke(models)}
}
*/
