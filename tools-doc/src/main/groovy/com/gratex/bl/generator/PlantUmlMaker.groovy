/*
package com.gratex.bl.generator

import com.gratex.bl.dsl.DslArray
import com.gratex.bl.dsl.DslModelItem
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.dsl.DslOneOf
import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.dsl.DslType
import com.gratex.bl.interfaces.persistence.EntityRepository

import java.lang.reflect.Array


class PlantUmlMaker {

    Map<String,Array> processed = [:]

    static final MINSTRING = 0

    static final MAXSTRING = 512

    static final DECIMAL_PRECISION = 0.0001

    static final CURRENCY_PRECISION = 0.01

    Map generate(String name, List<DslObject> models) {

        Map processedModels = [:]

        for(DslObject model in models) {
            processedModels = processModel(name, model)
        }

        for(Map.Entry<String,String> processedModel in processedModels) {

            processedModel.value = """@startuml\n$processedModel.value@enduml"""

        }

        processedModels

    }

    Map processModel(name, DslModelItem item, Map<String,String> result = [:], String parentName = '$') {

        name = name.replaceAll("\\s","")

        if(item instanceof  DslObject) {

            if (item.objectProperties) {

                if (result[parentName]) {
                    result[parentName] += """hide $name circle\n"""
                } else {
                    result[parentName] = """hide $name circle\n"""
                }

                if(name != parentName && item.classModelSplit) {
                    return result
                }

                for (Map.Entry<String, DslProperty> entry : item.objectProperties.entrySet()) {

                    if (entry.value instanceof DslObject) {
                        DslObject obj = entry.value

                        if (obj.framework)
                            continue

                        if(obj.classModelSplit) {
                            String propName = entry.key
                            if(entry.value.required)
                                propName = """**$propName**"""

                            result[parentName] += """$name : $propName : $entry.key\n"""

                            result = processModel(entry.key, obj, result, entry.key)

                            continue
                        }

                        if(processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(entry.key)) {
                            String propName = entry.key
                            if(entry.value.required)
                                propName = """**$propName**"""

                            result[parentName] += """$name : $propName : $entry.key\n"""
                            result[parentName] += """$name \"0\" --* \"1\" $entry.key\n"""
                        }

                        result = processModel(entry.key, obj, result, parentName)

                        if (processed["""${parentName}_${name}"""]) {
                            ((List) processed["""${parentName}_${name}"""]).add(entry.key)
                        } else {
                            processed["""${parentName}_${name}"""] = [entry.key]
                        }

                        continue
                    }

                    if (entry.value instanceof DslArray) {
                        DslArray arr = entry.value

                        if (arr.framework)
                            continue

                        if(arr.items instanceof DslObject) {
                            if (processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(entry.key)) {
                                String propName = entry.key
                                if(entry.value.required)
                                    propName = """**$propName**"""

                                if(arr.items?.objectProperties) {
                                    result[parentName] += """$name : $propName : Array<$entry.key>\n"""
                                    result[parentName] += """$name \"0\" --* \"n\" $entry.key\n"""
                                }
                            }

                            result = processModel(entry.key, arr.items, result, parentName)
                        }

                        if(arr.items instanceof DslProperty) {
                            if (processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(entry.key)) {
                                result = processProperty(name, entry.key, arr.items, DslType.Array, result, parentName )
                            }
                        }

                        if(arr.items instanceof DslOneOf) {
                            List<DslObject> types = arr.items.types
                            result = processOneOf(name, entry.key, types, result, parentName)
                        }

                        if (processed["""${parentName}_${name}"""]) {
                            ((List) processed["""${parentName}_${name}"""]).add(entry.key)
                        } else {
                            processed["""${parentName}_${name}"""] = [entry.key]
                        }

                        continue
                    }

                    if (entry.value instanceof DslOneOf) {

                        List<DslObject> types = entry.value.types

                        result = processOneOf(name, entry.key, types, result, parentName)

                        continue
                    }

                    DslProperty property = entry.value

                    result = processProperty(name, entry.key, property, property.type, result, parentName)

                    if (processed["""${parentName}_${name}"""]) {
                        ((List) processed["""${parentName}_${name}"""]).add(entry.key)
                    } else {
                        processed["""${parentName}_${name}"""] = [entry.key]
                    }

                }
            }
        }

        return result

    }

    Map processProperty(String name, String propName, DslProperty property, DslType type, Map<String,String> result, String parentName = '$') {

        if(processed["""${parentName}_${name}"""] != null && ((List) processed["""${parentName}_${name}"""]).contains(propName))
            return result

        if (property.framework) {
            return result
        }

        if (property.type && DslType.Any == property.type) {
            return result
        }

        if(property.required) {
            propName = """**$propName**"""
        }

        switch (type) {
            case DslType.Array :
                if (property.ref) {
                    if (property.ref.data) {
                        result[parentName] += """$name :  $propName  : Array<Ref<Data>>\n"""
                    } else {
                        result[parentName] += """$name : $propName : Array<Ref<$property.ref.repository.beanName>>\n"""
                        //result[parentName] += """$name \"0\" --* \"n\" $property.ref.repository.beanName\n"""
                        if(name != property.ref.repository.beanName)
                            result = processModel("""$property.ref.repository.beanName""", property.ref.repository.model(), result, parentName)

                        result[parentName] += """$name::${((String) propName).replaceAll("\\*", "")} --> $property.ref.repository.beanName::${((EntityRepository) property.ref.repository).entityIdField()}\n"""
                    }
                } else {
                    result[parentName] += """$name : $propName : Array<$property.type>\n"""
                }
                break;
            case DslType.Long :
                def max =  property.maximum ?: Long.MAX_VALUE
                def min =  property.minimum ?: Long.MIN_VALUE
                result[parentName] += """$name : $propName : $property.type ($max,$min)\n"""
                break;
            case DslType.Int :
                def max = property.maximum ?: Integer.MAX_VALUE
                def min = property.minimum ?: Integer.MIN_VALUE
                result[parentName] += """$name : $propName : $property.type ($max,$min)\n"""
                break;
            case DslType.Decimal :
                def precision = property.multipleOf ? property.multipleOf : DECIMAL_PRECISION
                if(property.maximum && property.minimum)
                    result[parentName] += """$name : $propName : $property.type ($property.maximum,$property.minimum,$precision)\n"""
                if (property.maximum)
                    result[parentName] += """$name : $propName : $property.type ($property.maximum,$precision)\n"""
                if (property.minimum)
                    result[parentName] += """$name : $propName : $property.type ($property.minimum,$precision)\n"""
                break;
            case DslType.Currency :
                def precision = property.multipleOf ? property.multipleOf : CURRENCY_PRECISION
                if(property.maximum && property.minimum)
                    result[parentName] += """$name : $propName : $property.type ($property.maximum,$property.minimum,$precision)\n"""
                if (property.maximum)
                    result[parentName] += """$name : $propName : $property.type ($property.maximum,$precision)\n"""
                if (property.minimum != null)
                    result[parentName] += """$name : $propName : $property.type ($property.minimum,$precision)\n"""
                break;
            case DslType.String :
                def maxLength = property.maxLength ? property.maxLength : MAXSTRING
                def minLength = property.minLength ? property.minLength : MINSTRING
                if (property.ref) {
                    if (property.ref.data) {
                        result[parentName] += """$name : $propName : String<Ref<Data>> ($maxLength)\n"""
                    } else {
                        result[parentName] += """$name : $propName : String<Ref<$property.ref.repository.beanName>> ($maxLength)\n"""
                        //result[parentName] += """$name \"1\" --* \"1\" $property.ref.repository.beanName\n"""
                        if(name != property.ref.repository.beanName)
                            result = processModel("""$property.ref.repository.beanName""", property.ref.repository.model(), result, parentName)

                        result[parentName] += """$name::${((String) propName).replaceAll("\\*", "")} --> $property.ref.repository.beanName::${((EntityRepository) property.ref.repository).entityIdField()}\n"""
                    }
                } else {
                    result[parentName] += """$name : $propName : $property.type ($maxLength)\n"""
                }
                break;
            default :
                if (property.ref) {
                    if (property.ref.data) {
                        result[parentName] += """$name : $propName : Ref<Data>\n"""
                    } else {
                        result[parentName] += """$name : $propName : Ref<$property.ref.repository.beanName>\n"""
                        //result[parentName] += """$name \"1\" --* \"1\" $property.ref.repository.beanName\n"""
                        if(name != property.ref.repository.beanName)
                            result = processModel("""$property.ref.repository.beanName""", property.ref.repository.model(), result, parentName)

                        result[parentName] += """$name::${((String) propName).replaceAll("\\*", "")} --> $property.ref.repository.beanName::${((EntityRepository) property.ref.repository).entityIdField()}\n"""
                    }
                } else {
                    result[parentName] += """$name : $propName : $property.type\n"""
                }
                break;
        }

        return result
    }

    Map processOneOf(String name, String propName, List<DslObject> types, Map<String,String> result, String parentName = '$') {
        if( processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(propName) ) result[parentName] += """$name : $propName : $propName\n"""
        if( processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(propName) ) result[parentName] += """$name \"0\" --* \"1\" $propName\n"""
        if( processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(propName) ) result[parentName] += """hide $propName circle\n"""

        //List<DslObject> types = entry.value.types

        types.eachWithIndex { type, index ->
            result[parentName] += """$propName : option_${type.oneOfIdProperty.enumValues[0]} : option_${type.oneOfIdProperty.enumValues[0]}\n"""
            if( index < 1 && (processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(propName)) ) result[parentName] += """<> ${propName}OneOf\n"""
            if( index < 1 && (processed["""${parentName}_${name}"""] == null || !((List) processed["""${parentName}_${name}"""]).contains(propName)) ) result[parentName] += """$propName <|-- ${propName}OneOf\n"""
            result[parentName] += """${propName}OneOf <|-- option_${type.oneOfIdProperty.enumValues[0]}\n"""
            result = processModel("""option_${type.oneOfIdProperty.enumValues[0]}""", type, result, parentName)
        }

        return result
    }

}
*/
