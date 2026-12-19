package com.gratex.bl.generator

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.context.CoreRuleContext
import com.gratex.bl.controller.GenericController
import com.gratex.bl.controller.JsonRest
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository
import com.gratex.bl.interfaces.persistence.EnumFullCacheRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EnumEntity
import com.gratex.bl.object.ListExt
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import com.gratex.bl.util.MapPathResolver
import com.gratex.bl.util.QueryUtils
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Lazy

@CompileStatic
abstract class JsonSchemaGeneratorBase {
    @Autowired
    EnumEntity enumEntity

    @Autowired
    @Lazy
    GenericController genericController

    @Autowired
    ApplicationEnvironment applicationEnvironment

    static final BigDecimal DECIMAL_PRECISION = 0.0001G
    static final BigDecimal CURRENCY_PRECISION = 0.01G
    static final int MINSTRING = 0 //TODO: should be 1 after mum is revised
    static final int MAXSTRING = 512 //default string limit, for longer multiline strings limit should be defined

    static final int DECIMAL128_MAXSTRING = 37

    static final int DOUBLE_MAXSTRING = 19

    Map transformed(DslModelItem prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, CoreRuleContext rctx) {
        if (prop.schemaType && !forceSchemaType) {
            schemaType = JsonSchemaGenerator.SchemaType.valueOf(prop.schemaType.toString())
        }

        Map jsonSchemaType = transformCommon(prop, schemaType)
        try {
            if (prop instanceof DslObject) {
                DslModelItem parentMeta = rctx.meta(1)
                if (parentMeta instanceof DslOneOf)
                    parentMeta = rctx.meta(2)

                if (schemaType == JsonSchemaGenerator.SchemaType.update &&
                        !rctx.meta.revisionId && parentMeta instanceof DslObject) {
                    return transformUpdateObject(jsonSchemaType, prop, propName, resolve, rctx)
                } else
                    return transformObject(jsonSchemaType, prop, propName, resolve, schemaType, false, rctx)
            }
            if (prop instanceof DslArray)
                return transformArray(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
            if (prop instanceof DslOneOf)
                return transformList(jsonSchemaType, prop, propName, resolve, schemaType, false, rctx)

            if (prop instanceof DslProperty) {
                switch (prop.type) {
                    case DslType.Time: return transformTime(jsonSchemaType, prop, schemaType)
                    case DslType.Date: return transformDate(jsonSchemaType, prop, schemaType)
                    case DslType.Datetime: return transformDateTime(jsonSchemaType, prop, schemaType)
                    case DslType.DatetimeOffset: return transformDateTimeOffset(jsonSchemaType, prop, schemaType)
                    case DslType.Boolean: return transformBoolean(jsonSchemaType, prop, schemaType)
                    case DslType.Int: return transformInt(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
                    case DslType.Long: return transformLong(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
                    case DslType.Currency: return transformCurrency(jsonSchemaType, prop, schemaType)
                    case DslType.Decimal: return transformDecimal(jsonSchemaType, prop, schemaType)
                    case DslType.Json: return transformJson(jsonSchemaType, prop, schemaType)
                    case DslType.Double: return transformDouble(jsonSchemaType, prop, schemaType)
                    case DslType.Duration: //the same case as string , format is ISO period
                    case DslType.String: return transformString(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
                    case DslType.Binary: return transformBinary(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
                    case DslType.ObjectId: return transformObjectId(jsonSchemaType, prop, schemaType)
                    case DslType.Any: return [:]
                        //TODO: default should be assert 'unknown data type' ???
                    default: return handleDefault(prop, schemaType, rctx)
                }
            }
        } catch (Exception e) {
            throw new RuntimeException('Error generating property on path: ' + rctx.path, e)
        }
    }

    protected Map transformUpdateObject(Map jsonSchemaType, DslObject prop, String propName, Map resolve, CoreRuleContext rctx) {
        Map jsonSchemaTypeUpdate = transformCommon(prop, JsonSchemaGenerator.SchemaType.update)
        Map updateSchema = transformObject(jsonSchemaTypeUpdate, prop, propName, resolve, JsonSchemaGenerator.SchemaType.update, true, rctx)

        if (prop.itemIdGenerated != null) {
            Map updateProperties = (Map) updateSchema.get('properties')
            updateProperties?.remove(prop.itemIdGenerated.propertyId)
            List required = (List) updateSchema.get('required')
            required?.remove(prop.itemIdGenerated.propertyId)
        }
        if (prop.itemIdProperties != null) {
            return transformChoice([
                    updateSchema,
                    transformObject(jsonSchemaType, prop, propName, resolve, JsonSchemaGenerator.SchemaType.create, true, rctx)
            ],
                    true)
        } else
            return updateSchema
    }

    Map initDescriptionExtended(DslModelItem prop, JsonSchemaGenerator.SchemaType schemaType) {
        Map jsonSchemaType = [:]
        if (prop.description)
            jsonSchemaType.description = prop.description

        String wording = null
        if (prop instanceof DslProperty && prop.itemId) {
            wording = "Unique ID of the entity used in all URL references and in location header"

            if (schemaType == JsonSchemaGenerator.SchemaType.update) {
                jsonSchemaType.required = prop.required
            }
        }

        if (prop instanceof DslProperty && prop.ref && prop.ref.repository) {
            // describe reference in form of url.
            EntityRepository repo = prop.ref.repository
            for (entry in genericController.getControllers()) {
                JsonRest controller = entry.value
                if (controller.service instanceof EntityService) {
                    EntityService service = controller.service as EntityService
                    if (repo === service.repository) {
                        String repositoryUrl = entry.key
                        if (repo instanceof EntityVersionedRepository) {
                            wording = "Allowed values are entity group identifiers (property ${repo.versionGroupIdField()}) of versioned entities provided by relative url : $repositoryUrl\n\n"
                        } else {
                            wording = "Allowed values are entity identifiers (property ${repo.entityIdField()}) of entities provided by relative url : $repositoryUrl\n\n"
                        }

                        if (prop.ref.filter) {
                            wording += "Entity must satisfy the RQL filter ${QueryUtils.toRql(prop.ref.filter.get())} \n\n"
                        }
                        prop.ref.predicates?.each(entryPredicate -> {
                            if (entryPredicate.value.left().description) {
                                DslFunction function = entryPredicate.value.left()
                                wording += "Entity must satisfy predicate ${function.name} having ${function.description}\n"
                            }
                        })

                        break
                    }
                }

            }

        }

        if (wording) {
            jsonSchemaType.description = jsonSchemaType.description ? "${jsonSchemaType.description} \n\n $wording".toString() : wording
        }
        return jsonSchemaType
    }

    protected Map transformCommon(DslModelItem prop, JsonSchemaGenerator.SchemaType schemaType) {

        Map jsonSchemaType = initDescriptionExtended(prop, schemaType)

        if (prop.required) {
            if (schemaType == JsonSchemaGenerator.SchemaType.create) {
                jsonSchemaType.required = prop.required
            }
        }
        if (prop instanceof DslProperty) {
            if (prop.regexp != null) {
                jsonSchemaType.pattern = prop.regexp
            }
            if (prop.format != null) {
                jsonSchemaType.format = prop.format
            }

            if (prop.defaultValue != null && schemaType == JsonSchemaGenerator.SchemaType.create) {
                jsonSchemaType.put('default', prop.defaultValue)
            }

            transformEnumValues(jsonSchemaType, prop)
        }
        if (prop.revisionId && schemaType == JsonSchemaGenerator.SchemaType.update) {
            jsonSchemaType.required = prop.required
        }

        jsonSchemaType
    }

    protected transformEnumValues(Map jsonSchemaType, DslProperty prop) {
        if (prop.enumValues != null) {
            jsonSchemaType.put('enum', prop.enumValues)

            if (prop.oneOfId) {
                jsonSchemaType.required = true
            }
        }
    }

    protected Map transformJson(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type                  : 'object',
                "additionalProperties": true
        ])
    }

    protected Map transformDate(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type  : transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required),
                format: "date"
        ])
    }

    protected Map transformTime(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type   : transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required),
                // unfortunatelly json format:time contains also timezone suffix, which makes no sense in gdf3 schemas
                // that is why here is regexp equivalent
                pattern: '^\\d{2}:\\d{2}:\\d{2}(\\.\\d{3})?$'

        ])
    }

    protected Map transformDateTime(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type  : transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required),
                format: "date-time"
        ])
    }

    protected Map transformDateTimeOffset(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type  : transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required),
                format: "date-time"
        ])
    }

    protected Map transformBoolean(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type: transformSchemaType("boolean", schemaType, (Boolean) jsonSchemaType.required),
        ])
    }

    protected Map transformNumber(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([
                type: transformSchemaType("number", schemaType, (Boolean) jsonSchemaType.required)
        ])

    }

    protected Map transformInt(Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        transformNumber(jsonSchemaType, prop, schemaType)
        if (prop.ref != null) {
            jsonSchemaType = resolveEnum(prop, propName, resolve, rctx, jsonSchemaType, schemaType)
        }
        return jsonSchemaType
    }

    protected Map transformLong(Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        transformNumber(jsonSchemaType, prop, schemaType)
        if (prop.ref != null) {
            jsonSchemaType = resolveEnum(prop, propName, resolve, rctx, jsonSchemaType, schemaType)
        }
        return jsonSchemaType
    }

    protected Map transformCurrency(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        transformDecimal(jsonSchemaType, prop, schemaType)
    }

    protected Map transformDecimal(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        transformNumber(jsonSchemaType, prop, schemaType) << [
                maxLength: prop.maxLength ?: DECIMAL128_MAXSTRING
        ]
    }

    protected Map transformDouble(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        transformNumber(jsonSchemaType, prop, schemaType) << [
                maxLength: prop.maxLength ?: DOUBLE_MAXSTRING
        ]
    }

    protected Map transformMinMaxV5(DslProperty prop, Number minVal = null, Number maxVal = null) {
        Map jsonSchemaType = [:]
        Number exclusiveMaximum = prop.exclusiveMaximum
        Number maximum = prop.maximum ?: maxVal
        if (exclusiveMaximum != null) {
            //model new v6 format -> schema old v5 format
            jsonSchemaType.exclusiveMaximum = true
            jsonSchemaType.maximum = exclusiveMaximum
        } else if (maximum != null) {
            jsonSchemaType.maximum = maximum
        }

        Number exclusiveMinimum = prop.exclusiveMinimum
        // FIX: Use explicit null check instead of Elvis operator (Groovy treats 0 as falsy)
        Number minimum = prop.minimum != null ? prop.minimum : minVal
        if (exclusiveMinimum != null) {
            //model new v6 format -> schema old v5 format
            jsonSchemaType.exclusiveMinimum = true
            jsonSchemaType.minimum = exclusiveMinimum
        } else if (minimum != null) {
            jsonSchemaType.minimum = minimum
        }

        return jsonSchemaType
    }

    protected Map transformMinMaxV6(DslProperty prop, Number minVal = null, Number maxVal = null) {
        Map jsonSchemaType = [:]
        Number exclusiveMaximum = prop.exclusiveMaximum
        // FIX: Use explicit null check instead of Elvis operator (Groovy treats 0 as falsy)
        Number maximum = prop.maximum != null ? prop.maximum : maxVal
        if (exclusiveMaximum != null) {
            //model new v6 format -> schema new v6 format
            jsonSchemaType.exclusiveMaximum = exclusiveMaximum
        } else if (maximum != null) {
            jsonSchemaType.maximum = maximum
        }

        Number exclusiveMinimum = prop.exclusiveMinimum
        Number minimum = prop.minimum != null ? prop.minimum : minVal
        if (exclusiveMinimum != null) {
            //model new v6 format -> schema new v6 format
            jsonSchemaType.exclusiveMinimum = exclusiveMinimum
        } else if (minimum != null) {
            jsonSchemaType.minimum = minimum
        }

        return jsonSchemaType
    }

    protected BigDecimal precisionDefault(DslProperty prop, BigDecimal defaultPrecision) {
        prop.precision != null ? 1G / 10G.pow(prop.precision) : defaultPrecision
    }

    protected Map transformPrecisionV3(DslProperty prop, BigDecimal defaultPrecision) {

        BigDecimal precision = prop.multipleOf ?: precisionDefault(prop, defaultPrecision)
        return [
                divisibleBy: precision
        ]

    }

    protected Map transformPrecisionV4(DslProperty prop, BigDecimal defaultPrecision) {
        BigDecimal precision = prop.multipleOf ?: precisionDefault(prop, defaultPrecision)
        [
                multipleOf: precision
        ]

    }


    protected Map addDiscriminator(List<Map> oneOf) {

        String discriminatorProperty = oneOf.findResult((Map choice) -> ((Map<String, Map>) (choice.get('properties')))
                .findResult(entry ->
                        (entry.value.containsKey('enum') || entry.value.containsKey('const')) ? entry.key : null))

        Assert.notNull(discriminatorProperty)?.message("Discriminator property not found, missing enum specifier in oneOf configuration")
        return [
                discriminator: [propertyName: discriminatorProperty],
                oneOf        : oneOf
        ]
    }


    protected abstract Map transformChoice(List items, boolean anyOf = false)

    protected Map transformString(Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        jsonSchemaType << transformJsonType(transformLocalized([
                maxLength: prop.maxLength ?: MAXSTRING,
                minLength: prop.minLength ?: MINSTRING,
                type     : transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required),
        ], schemaType, (Boolean) prop.localized))
        // generate enum values https://spacetelescope.github.io/understanding-json-schema/reference/generic.html
        if (prop.ref != null) {
            jsonSchemaType = resolveEnum(prop, propName, resolve, rctx, jsonSchemaType, schemaType)
        }
        return jsonSchemaType
    }

    protected base64Size(int strSize) {
        ((int) (strSize * 4 / 3)) + ((strSize * 4 % 3) ? 1 : 0)
    }

    protected Map transformBinary(Map jsonSchemaType, DslProperty prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        transformString(jsonSchemaType, prop, propName, resolve, schemaType, rctx)
        jsonSchemaType.minLength = base64Size((Integer) jsonSchemaType.minLength)
        jsonSchemaType.maxLength = base64Size((Integer) jsonSchemaType.maxLength)
        return jsonSchemaType
    }

    protected Map transformObjectId(Map jsonSchemaType, DslProperty prop, JsonSchemaGenerator.SchemaType schemaType) {
        jsonSchemaType << transformJsonType([type: transformSchemaType("string", schemaType, (Boolean) jsonSchemaType.required)])
    }

    protected Map handleDefault(DslProperty prop, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {
        throw new IllegalArgumentException("Unknown type: ${prop.type} in model on path: ${rctx.path}")
    }

    protected Object additionalPropertiesAny() {
        return [:]
    }

    protected Map transformObject(Map jsonSchemaType, DslObject prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, CoreRuleContext rctx) {
        boolean objectRequired = true
        for (int up = 1; ; up++) {
            DslModelItem meta = rctx.meta(up)
            if (meta == null || meta instanceof DslArray)
                break
            if (meta instanceof DslObject) {
                objectRequired = false
                break
            }
        }

        jsonSchemaType << transformJsonType([
                type                : transformSchemaType("object", schemaType, prop.required || objectRequired), // prop is required or it is root object
                additionalProperties: prop.additionalPropertiesAny ? additionalPropertiesAny() : false, // if overriden default false set it
        ])

        if (prop.additionalProperties != null) {
            // if it is object transform it
            rctx.push(rctx.value, null, prop, '*')
            jsonSchemaType.additionalProperties = transformed(
                    prop.additionalProperties, propName, resolve, schemaType, false, rctx)

            rctx.pop()

        }

        jsonSchemaType.put('properties', processProps(prop.objectProperties, propName, schemaType, forceSchemaType, rctx))
        jsonSchemaType
    }


    protected Map transformList(Map jsonSchemaType, DslOneOf prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, CoreRuleContext rctx) {

        jsonSchemaType << addDiscriminator(prop.types.collect {
            transformed(it, propName, resolve, schemaType, forceSchemaType, rctx)
        })


    }

    Map transformArray(Map jsonSchemaType, DslArray prop, String propName, Map resolve, JsonSchemaGenerator.SchemaType schemaType, CoreRuleContext rctx) {

        List child = [null]
        ((Map) rctx.value).propName = child
        rctx.push(child, null, prop, '[0..*]')

        Map items
        if (schemaType == JsonSchemaGenerator.SchemaType.update && !prop.isSimpleTypeArray()) {
            items = transformChoice([
                    transformItems(prop.items, JsonSchemaGenerator.SchemaType.update, true,
                            transformed(prop.items, propName, resolve, JsonSchemaGenerator.SchemaType.update, true, rctx)),
                    transformItems(prop.items, JsonSchemaGenerator.SchemaType.create, true,
                            transformed(prop.items, propName, resolve, JsonSchemaGenerator.SchemaType.create, true, rctx))

            ], true)
        } else {
            items = transformItems(prop.items, schemaType, false, transformed(prop.items, propName, resolve, schemaType, false, rctx))
        }


        jsonSchemaType << transformJsonType([
                type    : transformSchemaType("array", schemaType, prop.required),
                minItems: prop.minItems != null ? prop.minItems : 1,
                maxItems: prop.maxItems ?: ApplicationEnvironment.limitMaxItems,
                items   : items
        ])

        //TODO: uncomment, default uniqueItems=true for simple types
/*
        if ( prop.items instanceof Map && prop.items.type instanceof String && !prop.containsKey('uniqueItems') )
            jsonSchemaType.uniqueItems = true
*/

        rctx.pop()
        jsonSchemaType
    }


    protected def transformSchemaType(Object propertyType, JsonSchemaGenerator.SchemaType schemaType, boolean required) {
        if (schemaType == JsonSchemaGenerator.SchemaType.get) {
            return propertyType
        }

        if (required)
            return propertyType
        else {

            if (propertyType instanceof List) {
                propertyType.add("null")
                return propertyType
            } else
                return [propertyType, "null"]
        }

    }

    protected Map transformJsonType(Map jsonSchemaType) {
        return jsonSchemaType
    }

    protected Map transformRoot(DslModelItem entityModel, Map schema, JsonSchemaGenerator.SchemaType schemaType) {
        Map res = [:]
        CoreRuleContext rctx = new CoreRuleContext()
        rctx.push(MapExt.create(entityModel), null, entityModel, '$')
        schema << transformed(entityModel, '$', res, schemaType, false, rctx)

        if (entityModel instanceof DslObject) {
            Map props = (Map) schema.get('properties')
            if (props != null)
                props << res

        }

        return schema
    }

    protected Map transformLocalized(Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType, boolean localized) {
        if (!localized || schemaType == JsonSchemaGenerator.SchemaType.get)
            return jsonSchemaType

        def propertyType = jsonSchemaType.type
        if (propertyType instanceof List) {
            propertyType.add("object")
        } else
            jsonSchemaType.type = [propertyType, "object"]

        jsonSchemaType << [
                patternProperties: [
                        '^[a-z]{2}(-[A-Z]{2})?$': [
                                type: 'string'
                        ]
                ]

        ]

        return jsonSchemaType
    }

    /*  protected Map<String,DslProperty> resolveEnumProps (DslProperty prop, boolean resolveProps, boolean includeEntityId, CoreRuleContext rctx) {
          DslReference ref = prop.ref
          if ( ref == null )
              return null

   //       EntityRepository repo = ref?.repository
          DslObject modelObj = ref.model

          if (  modelObj.objectProperties == null )
              return null

          Map<String,DslProperty> resolveMap = ref.resolvedProperties
          if (!resolveMap )
              return null

          if ( !resolveProps)
              resolveMap = [:]



          return resolveMap

      }
  */

    protected Map transformItems(DslModelItem items, JsonSchemaGenerator.SchemaType schemaType, boolean forceSchemaType, Map children) {
        if (items instanceof DslOneOf) {
            DslOneOf oneOf = (DslOneOf) items
            List<Map> chList = (List<Map>) (children.oneOf ?: children.type)
            for (int i = 0; i < oneOf.types.size(); i++) {
                transformItems(oneOf.types[i], schemaType, forceSchemaType, chList[i])
            }
        } else if (items instanceof DslObject && schemaType == JsonSchemaGenerator.SchemaType.update) {
            ((Map) children.get('properties')).put('_delete', [type: 'boolean'])
        }

        return children
    }


    protected Map<String, Map> processProps(Map<String, ? extends DslModelItem> properties, String parentProp, JsonSchemaGenerator.SchemaType parentSchemaType, boolean forceSchemaType, CoreRuleContext rctx) {
        Map<String, Map> res = [:]
        Map<String, Map> props = [:]
        if (properties != null) {
            for (entry in properties) {
                String k = entry.key
                DslModelItem v = entry.value
                if (v.internal)
                    continue

                JsonSchemaGenerator.SchemaType schemaType = v.schemaType ?: parentSchemaType

                if (v.calculated) {
                    if (schemaType == JsonSchemaGenerator.SchemaType.create || schemaType == JsonSchemaGenerator.SchemaType.update) {
                        continue
                    }
                }

                if (v instanceof DslProperty && v.itemId && v.generated && schemaType == JsonSchemaGenerator.SchemaType.create)
                    continue

                if (v.revisionId && schemaType == JsonSchemaGenerator.SchemaType.create)
                    continue

                if (v instanceof DslProperty && v.versionGroupId && schemaType == JsonSchemaGenerator.SchemaType.update)
                    continue

                Map child = [:]
                if (rctx.value instanceof Map)
                    rctx.value[parentProp] = child
                else if (rctx.value instanceof List)
                    ((List) rctx.value)[0] = child

                rctx.push(child, null, v, k)
                Map prop = transformed(v, k, res, schemaType, forceSchemaType, rctx)
                rctx.pop()

                if (rctx.value instanceof Map)
                    ((Map) rctx.value).remove(parentProp)
                else if (rctx.value instanceof List)
                    ((List) rctx.value)[0] = null

                if (prop)
                    props[k] = prop
            }
        }
        props.putAll(res)
        return props
    }

    protected boolean isRequiredProperty(JsonSchemaGenerator.SchemaType schemaType, DslObject dslObject, String propName) {
        DslModelItem item = dslObject.selectOne(propName)
        if (item == null)
            return false
        if (schemaType == JsonSchemaGenerator.SchemaType.update && (
                item.schemaType == null || item.schemaType == JsonSchemaGenerator.SchemaType.update)) {
            return (item instanceof DslProperty && (item.itemId || item.oneOfId || (item.required && item.revisionId))) ||
                    (item instanceof DslObject && item.required && item.revisionId)
        } else {
            return item.required
        }
    }

    protected Map transformObjectRequired(Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType, DslObject objModel) {
        return jsonSchemaType
    }

    protected Map resolveEnumObject(DslProperty prop, String propName, CoreRuleContext rctx, JsonSchemaGenerator.SchemaType schemaType, Map jsonSchemaType) {
        Map<String, DslModelItem> enumProps = prop.ref.resolvedProperties
        DslProperty uniqueIdProp = prop.ref.model.versionGroupIdProperty ?: prop.ref.model.uniqueIdProperty

        // if enum object passed then id prop is required always
        List<String> toResolve = [uniqueIdProp.propertyId]
        if (schemaType == JsonSchemaGenerator.SchemaType.get)
            toResolve.addAll(enumProps.keySet())

        DslObject subModel = prop.ref.model.include(toResolve)

        Map subModelTransformed = transformObject([:], subModel, propName, [:], JsonSchemaGenerator.SchemaType.get, true, rctx)

        Map keyProp = MapPathResolver.path(subModelTransformed, 'properties.' + uniqueIdProp.propertyId)
        if (jsonSchemaType.enum != null)
            keyProp.enum = jsonSchemaType.enum
        return subModelTransformed
    }

    protected void resolveEnumUnderscore(DslProperty prop, String propName, Map res, CoreRuleContext rctx) {
        Map<String, DslModelItem> enumProps = prop.ref.resolvedProperties

        Map<String, Map> resolvedProps = processProps(enumProps, propName, JsonSchemaGenerator.SchemaType.get, true, rctx)
        DslModelItem parentMeta = rctx.meta(1)
        boolean isSimpleList = parentMeta instanceof DslArray && parentMeta.isSimpleTypeArray()

        for (entry in resolvedProps) {
            entry.value.remove('required')
            res[propName + '_' + entry.key.replace('.', '_')] = isSimpleList ?
                    [type: 'array', items: [entry.value]] :
                    entry.value
        }
    }

    protected Map resolveEnum(DslProperty prop, String propName, Map resolve, CoreRuleContext rctx, Map jsonSchemaType, JsonSchemaGenerator.SchemaType schemaType) {
        Map<String, DslModelItem> enumProps = prop.ref.resolvedProperties
        DslProperty uniqueIdProp = prop.ref.model.uniqueIdProperty

        if (enumProps == null || uniqueIdProp == null)
            return jsonSchemaType

        rctx.push('', null, prop, propName)

        Collection<Object> codesCollection = enumCodes(prop, rctx)

        if (codesCollection) {
            Set<Object> codes = new HashSet<>(codesCollection)
            if (codesCollection.size() > codes.size()) {
                print("enum codes are not unique,  codes:$codesCollection   unique codes:$codes")
            }
            if (!prop.required && schemaType != JsonSchemaGenerator.SchemaType.get)
                codes << null
            jsonSchemaType << ['enum': codes]
        }
        rctx.pop()

        switch (applicationEnvironment.schemaEnumMode) {
            case ApplicationEnvironment.SchemaEnumMode.underscore:

                if (schemaType == JsonSchemaGenerator.SchemaType.get) {
                    resolveEnumUnderscore(prop, propName, resolve, rctx)
                }

                break
            case ApplicationEnvironment.SchemaEnumMode.object:
                Map backup = jsonSchemaType.subMap('required', 'description')
                jsonSchemaType.remove('required') // for V4+ schemas this is critical
                Map enumObject = resolveEnumObject(prop, propName, rctx, schemaType, jsonSchemaType)
                Object jsonType = jsonSchemaType.type
                boolean isArray = rctx.meta instanceof DslArray
                //         jsonSchemaType.type = 'string'
                if (schemaType == JsonSchemaGenerator.SchemaType.get || !applicationEnvironment.schemaEnumAllowCode) {

                    // for get schemas replace original string type with object
                    if (jsonType instanceof List && !isArray)
                        jsonSchemaType = transformChoice(['null', enumObject], true)
                    else
                        jsonSchemaType = enumObject

                } else {
                    // for change schemas create one of type from original type or enum object if both code and object are allowed
                    if (jsonType instanceof List && !isArray) {
                        jsonSchemaType = transformChoice(['null', jsonSchemaType, enumObject], true)
                    } else
                        jsonSchemaType = transformChoice([jsonSchemaType, enumObject], true)

                }

                jsonSchemaType << backup
                break

        }
        return jsonSchemaType
    }

    protected Collection<Object> enumCodes(DslProperty prop, CoreRuleContext rctx) {
        //manually added enum list has higher precedence over calculated enum list
        if (prop.enumValues != null)
            return null

        DslReference ref = prop.ref
        ListExt<? extends MapExt> data = ref.data

        EntityRepository repo = ref.repository

        if (ref.selectEntity != null || ref.validOn != null || repo instanceof EntityVersionedRepository)
            return null

        if (!data && !(repo != null && repo instanceof EnumFullCacheRepository))
            return null

        if (repo != null) {

            EnumFullCacheRepository eRepo = (EnumFullCacheRepository) repo
            if (eRepo.allowChanges || !eRepo.enableSchemaEnum)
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
