package com.gratex.bl.generator

import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.RuleContext
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapPathResolver
import groovy.transform.CompileStatic
import org.springframework.stereotype.Component
import org.springframework.util.Assert

@Component
@CompileStatic
class JsonDocGenerator {

    static final DECIMAL_PRECISION = 0.0001
    static final CURRENCY_PRECISION = 0.01
    static final MINSTRING = 0 //TODO: should be 1 after mum is revised
    static final MAXSTRING = 512 //default string limit, for longer multiline strings limit should be defined

    void transformed(List result, DslModelItem prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx, JsonDocGeneratorParams jsonDocGeneratorParams) {
        rctx.push(prop instanceof DslObject ? MapExt.create(prop.asObject()) : [:],
                null, prop, propName)
        try {
            Assert.notNull(prop, "Property: $propName is null on path: ${rctx.path}")

            if (jsonDocGeneratorParams.businessDoc && prop.framework)
                return

            Map docType = [:]

            if (prop.schemaType) {
                schemaType = JsonSchemaGenerator.SchemaType.valueOf(prop.schemaType.toString())
            }
            docType.path = rctx.path

            if (rctx.path != rctx.conditionalPath) {
                docType.conditionalPath = rctx.conditionalPath
            }

            if (prop.name) {
                docType.name = prop.name
            }

            if (prop.description) {
                docType.description = prop.description
            }
            if (prop.required) {
                if (schemaType == JsonSchemaGenerator.SchemaType.create) {
                    docType.required = prop.required
                }
            }

            if (prop instanceof DslProperty) {

                if (prop.itemId && prop.framework) {
                    def wording = "Uniqe ID of the object within the list, to be used for updates"
                    docType.description = docType.description ? "${docType.description}; $wording" : wording
                }

                docType.type = prop.type

                /*       if ( prop.revisionId == true && schemaType != SchemaType.create){
                docType << [
                        required: prop.required
                ]
            }*/
                if (prop.enumValues != null) {
                    docType.put('enum', prop.enumValues)
                    if (prop.oneOfId) {
                        docType.required = true
                    }
                }

                switch (prop.type) {
                    case DslType.Int: docType.putAll([
                            maximum: prop.maximum ?: Integer.MAX_VALUE,
                            minimum: prop.minimum ?: Integer.MIN_VALUE,
                    ])
                        break
                    case DslType.Long: docType.putAll([
                            maximum: prop.maximum ?: Long.MAX_VALUE,
                            minimum: prop.minimum ?: Long.MIN_VALUE,
                    ])
                        break
                    case DslType.Currency: docType.multipleOf = prop.multipleOf ? prop.multipleOf : CURRENCY_PRECISION

                        if (prop.maximum != null)
                            docType.maximum = prop.maximum
                        if (prop.minimum != null)
                            docType.minimum = prop.minimum

                        break


                    case DslType.Double:
                    case DslType.Decimal: docType.multipleOf = prop.multipleOf ? prop.multipleOf : DECIMAL_PRECISION
                        if (prop.maximum != null)
                            docType.maximum = prop.maximum
                        if (prop.minimum != null)
                            docType.minimum = prop.minimum

                        break
                    case DslType.String:
                        docType.putAll([
                                maxLength: prop.maxLength ? prop.maxLength : MAXSTRING,
                                minLength: prop.minLength ? prop.minLength : MINSTRING,
                        ])
                        // generate enum values https://spacetelescope.github.io/understanding-json-schema/reference/generic.html
                        if (prop.ref) {

                            if (schemaType == JsonSchemaGenerator.SchemaType.get && jsonDocGeneratorParams.resolveRef) {
                                resolveEnum(result, prop, propName, resolve, rctx, jsonDocGeneratorParams)
                            }

                            Collection<Object> codes = enumCodes(prop, rctx)
                            if (codes) {
                                if (!prop.required && schemaType != JsonSchemaGenerator.SchemaType.get)
                                    codes << null
                                docType.put('enum', codes)
                            }

                        }
                        break

                }
            } else if (prop instanceof DslObject) {

                if (MapPathResolver.path(prop.extensions, 'docTags') != null && rctx.stack.size() > 1)
                    return
                // SUBJECT
                if (prop.additionalPropertiesAny)
                    docType.additionalProperties = prop.additionalPropertiesAny // if overriden default false set it

                if (prop.additionalProperties != null) {
                    // if it is object transform it
                    transformed(result,
                            prop.additionalProperties, '*', resolve, schemaType, rctx, jsonDocGeneratorParams)
                }

                /*               if (prop.ref) {

                    Collection<String> codes = enumCodes(prop, rctx)
                    codes.each {
                        Map copy = CloneUtils.clone(docType)
                        copy.properties = processProps(result, (Map) prop.properties, it, schemaType, rctx, jsonDocGeneratorParams)
                        if (schemaType == JsonSchemaGenerator.SchemaType.get && jsonDocGeneratorParams.resolveRef) {
                            resolveEnum(result, prop, propName, (Map) copy.properties, rctx, jsonDocGeneratorParams)
                        }
                        resolve[it] = copy
                    }

                    docType = null
                } else {*/
                processProps(result, (Map) prop.objectProperties, propName, schemaType, rctx, jsonDocGeneratorParams)


            } else if (prop instanceof DslArray) {
                docType.minItems = prop.minItems ?: 1
                List child = [null]
                ((Map) rctx.value).propName = child

                if (prop.isSimpleTypeArray()) {
                    docType.type = "Array of " + prop.items.asProperty().type
                } else {
                    transformed(result, prop.items, '[0..*]', resolve, schemaType, rctx, jsonDocGeneratorParams)
                    if (prop.items instanceof Map) {
                        if (prop.framework) {
                            transformed(result, DslFactory.bool(), '_delete', resolve, schemaType, rctx, jsonDocGeneratorParams)
                        }
                    }
                }
            } else if (prop instanceof DslOneOf) {
                docType.type = prop.types
                for (item in prop.types) {
                    transformed(result, item, '[0..*]', resolve, schemaType, rctx, jsonDocGeneratorParams)
                    if (prop.framework) {
                        transformed(result, DslFactory.bool(), '_delete', resolve, schemaType, rctx, jsonDocGeneratorParams)
                    }
                }
            }
            if (addCollection(rctx, docType)) {
                result << docType
            }

        } catch (Exception e) {
            throw new RuntimeException("Error generating property: $propName on path: ${rctx.path}", e)
        }
        finally {
            rctx.pop()
        }
    }

    protected boolean addCollection(RuleContext rctx, Map result) {
        if (rctx.get('resolvingEnums') != null)
            return false
        //!((String) docType.path).endsWith('*') &&
        DslModelItem rootMeta = rctx.meta
        if (!rootMeta.persistent)
            return false

        result.jsonColumn = false

        if (rootMeta instanceof DslObject) {
            if (rootMeta.subCollection != null || rootMeta.propertyId == null)
                result.type = 'Table'
            else
                result.type = 'Object'
        }

        List path = [rootMeta.propertyId ?: '']
        result.attributeName = rootMeta.propertyId
        for (int i = 1; i < rctx.size(); i++) {
            DslModelItem meta = rctx.meta(i)
            if (meta instanceof DslObject) {
                if (meta.subCollection != null) {
                    //TODO: better condition, maybe framework ??
                    if (meta.internal)
                        return false
                    result.collectionName = rctx.repository.subCollectionName(meta.subCollection).replace('#', '.')
                    result.columnName = path.reverse().join('.')
                    return true
                } else if (meta.propertyId != null)
                    path.add(meta.propertyId)
            } else if (meta instanceof DslArray)
                result.jsonColumn = true
        }
        result.collectionName = rctx.repository.collectionName.replace('#', '.')
        result.columnName = path.reverse().join('.')
        return true

    }

    protected void processProps(List result, Map<String, ? extends DslModelItem> properties, String parentProp, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx, JsonDocGeneratorParams jsonDocGeneratorParams) {
        Map res = [:]
        if (properties != null) {
            for (entry in properties) {
                String k = entry.key
                DslModelItem v = entry.value
                if (v.internal)
                    continue

                if (v.calculated) {
                    if (schemaType == JsonSchemaGenerator.SchemaType.create || schemaType == JsonSchemaGenerator.SchemaType.update) {
                        continue
                    }
                }

                if (v.revisionId && schemaType == JsonSchemaGenerator.SchemaType.create)
                    continue

                if (v instanceof DslProperty && v.versionGroupId && schemaType == JsonSchemaGenerator.SchemaType.update)
                    continue

                Map child = [:]
                if (rctx.value instanceof Map)
                    rctx.value[parentProp] = child
                else if (rctx.value instanceof List)
                    ((List) rctx.value)[0] = child

                //     rctx.push(child, null, v, k)
                transformed(result, v, k, res, schemaType, rctx, jsonDocGeneratorParams)
                //        rctx.pop()

                if (rctx.value instanceof Map)
                    ((Map) rctx.value).remove(parentProp)
                else if (rctx.value instanceof List)
                    ((List) rctx.value)[0] = null

            }
        }

    }


    void resolveEnum(List result, DslProperty prop, String propName, Map res, CoreRuleContext rctx, JsonDocGeneratorParams jsonDocGeneratorParams) {
        DslReference ref = prop.ref
        Boolean oldVal = rctx.get('resolvingEnums')
        rctx.set('resolvingEnums', true)
        processProps(result, ref.resolvedProperties, propName, JsonSchemaGenerator.SchemaType.get, rctx, jsonDocGeneratorParams)
        rctx.set('resolvingEnums', oldVal)
    }

    protected Collection<Object> enumCodes(DslProperty prop, CoreRuleContext rctx) {
        //manually added enum list has higher precedence over calculated enum list
        if (prop.enumValues == null)
            return null

        DslReference ref = prop.ref
        ListExt<? extends MapExt> data = ref.data

        EntityRepository repo = ref.repository

        if (ref.selectEntity != null || repo instanceof EntityVersionedRepository)
            return null

        if (!data && !(repo != null && repo instanceof EnumFullCacheRepository))
            return null

        if (repo != null) {

            EnumFullCacheRepository eRepo = (EnumFullCacheRepository) repo
            if (eRepo.allowChanges || eRepo.enableSchemaEnum)
                return null

            List<Object> codes = []
            TraversableTypedEnumCache cache = eRepo.findCache()

            cache.forEach {
                codes << repo.entityId(it)
            }
            return codes
        } else {
            return data.collect {
                it.code
            }
        }

    }
}
