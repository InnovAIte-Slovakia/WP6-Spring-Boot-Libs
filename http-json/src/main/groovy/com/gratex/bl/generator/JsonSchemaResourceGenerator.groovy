package com.gratex.bl.generator

import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import groovy.json.JsonBuilder
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

// TODO: Component scan to find all entities, no file generation
// Json schemas generated to resources

@Component
@CompileStatic
class JsonSchemaResourceGenerator {

    static final Logger logger = LoggerFactory.getLogger(JsonSchemaResourceGenerator.class)

    @Autowired
    List<EntityRepository> repositoryBeans

    @Autowired
    JsonSchemaGenerator jsonSchemaGenerator

    void generateJsonSchemas() {
        for (repo in repositoryBeans) {
            DslObject model = repo.model()
            logger.info("Trying to generate schema from repository bean: " + repo.beanName)

            // Json schema file name in resources folder
            def resourceSchemaFileName = ("src.main.resources." + model.getClass().getCanonicalName()).replaceAll("\\.", File.separator) + ".json"
            File resourceSchemaFile = new File(resourceSchemaFileName)

            // Ensure folder structure
            File parent = resourceSchemaFile.getParentFile()
            if (!parent.exists() && !parent.mkdirs()) {
                throw new IllegalStateException("Couldn't createJson dir: " + parent)
            }


            // Write schema to the file
            resourceSchemaFile.write(
                    new JsonBuilder(
                            // Generate schema
                            jsonSchemaGenerator.toSchema(model, JsonSchemaGenerator.SchemaType.get)
                    ).toPrettyString()
            )

            logger.info("Wrote output jsonschema: " + resourceSchemaFileName)
        }

    }
}
