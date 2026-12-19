// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.generator

import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.model.EntityModel
import groovy.text.Template
import groovy.transform.CompileStatic
import org.apache.tomcat.util.http.fileupload.IOUtils
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import java.beans.Introspector

@Component
@CompileStatic
class GroovyEntityGenerator {

    @Autowired
    private ApplicationContext context

    @Autowired List<EntityRepository> repositoryBeans

    Template template = GeneratorUtils.getTemplate("generator/groovyEntityTemplate.groovy", getClass().getClassLoader())

    File tmpDir = File.createTempDir()

    final List blacklist = ["abstract","continue","for","new","switch","assert","default","goto","package","synchronized","boolean","do","if","private","this","break","double","implements","protected","throw","byte","else","import","public","throws","case","enum","instanceof","return","transient","catch","extends","int","short","try","char","final","interface","static","void","class","finally","long","strictfp","volatile","const","float","native","super","while"]

    Map<String, EntityRepository> getEntities(List<String> modules) {

        Map<String, EntityRepository>  entities = [:]
        repositoryBeans.each ( repoBean ->{

            if ( modules != null ) {
                if ( !repoBean.modules?.find ( item-> modules.contains(item) ) )
                    return
            }

            entities.put(repoBean.beanName, repoBean)
        })
        return entities
    }

    String getImport(DslType type) {
        switch(type) {
            case DslType.String : return "import com.gratex.bl.repository.type.LocalizedString"
            case DslType.Array : return "import com.gratex.bl.object.ListExt"
            case DslType.Object : return "import com.gratex.bl.object.MapExt"
            case DslType.Date : return "import java.time.LocalDate"
            case DslType.Datetime : return "import java.time.LocalDateTime"
            case DslType.DatetimeOffset : return "import java.time.DateTime"
            case DslType.Duration : return "import java.time.Duration"
            case DslType.ObjectId : return "import org.bson.types.ObjectId"
            case DslType.String : return "import com.gratex.bl.repository.type.LocalizedString"
            case DslType.Binary : return "import org.bson.types.Binary"
        }
    }

    String getType(DslType type) {
        switch(type) {
            case DslType.Array : return "ListExt"
            case DslType.Any : return "Object"
            case DslType.Object : return "MapExt"
            case DslType.Date : return "LocalDate"
            case DslType.Datetime : return "LocalDateTime"
            case DslType.DatetimeOffset : return "DateTime"
            case DslType.Int : return "Integer"
            case DslType.Decimal : return "BigDecimal"
            case DslType.Currency : return "BigDecimal"
            case DslType.Long : return "Long"
            default : return type.toString()
        }
    }

    String getTypeName(DslOneOf item) {
        DslFactory.getClassName(item)
    }

    String getTypeName(DslObject item) {
        DslFactory.getClassName(item)
    }

    Map<String, DslModelItem> cachedItems
    Map<String, DslObject> beans = [:]
    List<Map<String,DslObject>> listBeans = []
    Map<String, String> fwEntities
    Map<String, Set> baseClasses
    Set imports
    Map baseProps = [:]
    List processedItems = []

    EntityModel getBean(String s) {
        return context.getBean(Introspector.decapitalize(s), EntityModel)
    }

    static String getBeanName(String path) {
        return path.split("\\.").last()
    }

    String getBaseClassName(String path) {
        Object bean = getBean(Introspector.decapitalize(getBeanName(path)))
        DslObject dslObj = (DslObject) bean.properties.model
        String baseClassName = dslObj.className

        if(baseClassName == null)
            baseClassName = DslFactory.entityShortClassName( dslObj.beanPath )

        return baseClassName
    }

    String getBaseEntityClassName(String path) {
        String importPath

        Object bean = getBean(Introspector.decapitalize(getBeanName(path)))
        DslObject dslObj = (DslObject) bean.properties.model

        String className

        if (dslObj.className != null) {
            className = dslObj.className
        } else {
            className = DslFactory.entityShortClassName( dslObj.beanPath )
        }

        String r = DslFactory.entityShortClassName(path)

        try {
            importPath = DslFactory.entityClassName(path).replace(r, className)
        } catch (Exception ex) {
            if(className == null) {
                throw new RuntimeException("Error generating entity: $r. ClassName is not defined", ex)
            } else {
                throw new RuntimeException("Error generating entity: $r", ex)
            }
        }

        return importPath

    }

    void generate (OutputStream outputStream, List<String> modules) {
        GeneratorUtils.makeDirs(tmpDir.toString() +  "/entity")

        Map<String, EntityRepository> entityRepositories = getEntities(modules)

        fwEntities = [:]
        baseClasses = [:]

        for (entityRepo in entityRepositories) {
            DslObject entity = entityRepo.value.model()

            if(!entity.generateJavaClass || !entity.useJavaClass)
                continue

            if(entity.baseClass) {
                String baseClassName = DslFactory.entityClassName(entity.baseClass)
                EntityModel baseClass = getBean(getBeanName(entity.beanPath))

                Map<String, DslModelItem> baseClassProps =  baseClass.model.objectProperties

                Set keys = baseClassProps.keySet()

                baseClasses.put(baseClassName, keys)
            }

            Map<String, DslObject> beanPathEntities = entity.findItems((DslModelItem item) -> {
                return item instanceof DslObject &&
                        item.useJavaClass &&
                        item.beanPath != null &&
                        item.beanPath != entity.beanPath
            }) as Map<String, DslObject>

            if(beanPathEntities)
                listBeans << beanPathEntities
        }

        for(Map<String, DslObject> beans in listBeans) {
            for(Map.Entry<String, DslObject> b in beans) {

                processedItems.clear()

                DslObject fEntity = b.value

                String beanName = getBeanName(fEntity.beanPath)

                if(fwEntities.containsKey(beanName))
                    continue

                cachedItems = fEntity.findItems((DslModelItem item) -> {
                    return item instanceof DslObject || item instanceof DslOneOf
                })

                if(fEntity.generateJavaClass) {
                    generateGroovyEntity(beanName.capitalize(), null, fEntity)
                }
                String clsName = DslFactory.entityClassName( fEntity.beanPath )
                fwEntities.put(beanName, "import " + clsName)
            }
        }

        for (entityRepo in entityRepositories) {

            processedItems.clear()

            EntityModel entityModel = entityRepo.value.modelBean
            String entityName = ((String) entityRepo.key).capitalize()
            DslObject entity = entityRepo.value.model()

/*            if(entityName != "ReiAccountingPeriodRepository")
                continue*/

            if(!entity)
                continue

            if(!entity.generateJavaClass)
                continue

            if(!entityModel)
                // for reiCessionTypeRepository is null for some reason
                continue

/*            if(entityModel.getBeanName().replace("Model", "").capitalize() != entityName.capitalize().replace("Repository", ""))
                continue*/

            cachedItems = entity.findItems((DslModelItem item) -> {
                return item instanceof DslObject || item instanceof DslOneOf
            })

            generateGroovyEntity(entityName, entityModel, entity)
        }

        GeneratorUtils.zipFile(tmpDir.toString() +'/entity/groovyEntity.zip', tmpDir.getPath() + "/entity")

        InputStream zipFileStream = new FileInputStream(new File(tmpDir.toString() +'/entity/groovyEntity.zip'))

        IOUtils.copy(zipFileStream, outputStream)

        GeneratorUtils.cleanDirectory(new File(tmpDir.toString() + "/entity"))
    }

    void generateGroovyEntity(String entityName, EntityModel entityModel, DslObject entity) {

        String namespace
        String beanName

        if(entityModel != null) {
            namespace = entityModel.metaClass.theClass.package.name
            beanName = entityModel.getBeanName().capitalize()
        } else {
            namespace = entity.beanPath.replace("." + entityName + "Model", "").replace("." + entityName, "")
            beanName = entityName.replace("Repository", "").capitalize()
        }

        String dir = namespace.replaceAll("bl\\.", "bl\\.entity\\.").replaceAll("upm3\\.","bl\\.entity\\.")

        imports = new HashSet()

        baseProps = [:]

        //imports.add("""import $namespace.${entityName.replace("Repository", "")}""")

        String beanClass = """$namespace.$beanName"""

        Map<String,Map> retVal = processModel(entityName, entity)

        namespace = namespace.replaceAll("bl\\.", "bl\\.entity\\.").replaceAll("upm3\\.","bl\\.entity\\.")

        String name = entityName.capitalize().replace("Repository", "")

        if(entityModel != null && entity.getBeanPath() != null) {
            name = DslFactory.entityShortClassName(entity.getBeanPath()).replace("Entity", "")

            String entityClassName = DslFactory.entityClassName(entity.getBeanPath())
            namespace = Arrays.copyOf(entityClassName.split("\\."), entityClassName.split("\\.").length - 1).join(".")
        }

        def binding = [:]
        binding.name = name
        binding.beanClass = beanClass
        binding.namespace = namespace
        binding.imports = imports
        binding.props = retVal.get(entityName) != null ? retVal.get(entityName) : [:]
        binding.innerClasses = retVal.findAll{it.key != entityName}.sort()
        binding.blacklist = blacklist
        binding.baseClass = entity.beanPath != null ? getBaseClassName(entity.beanPath) : null
        binding.baseClassImport = entity.beanPath != null ? getBaseEntityClassName(entity.beanPath) : null
        binding.baseClassConstructor = entity.baseClassConstructor

        Writable writable = GeneratorUtils.createOutput(template, binding)

        String path = dir.replaceAll('\\.', '\\/').split("entity")[1].replace("model", "entity")

        GeneratorUtils.makeDirs(tmpDir.toString() +  "/entity/" + path)

        GeneratorUtils.writeToFile((String) (tmpDir.getPath() + "/entity/" + path + "/" + name.replace("Model", "") + "Entity.groovy"), writable.toString())
    }

    Map<String,Map> processModel(String name, DslModelItem item, Map<String,Map> result = [:], String path = '$') {

        if(item instanceof  DslObject) {

            if (item.objectProperties != null) {

                for (Map.Entry<String, DslModelItem> entry : item.objectProperties.entrySet()) {

                    String baseClass = null

                    if(item.baseClass) {
                        baseClass = DslFactory.entityShortClassName(item.baseClass)
                        //baseClass = baseClass.replace("EntityEntity","Entity")

                        if (baseClasses.get(DslFactory.entityClassName(item.baseClass)) != null) {
                            if (((Set) baseClasses.get(DslFactory.entityClassName(item.baseClass))).contains(entry.key)) {
                                continue
                            }
                        }
                    }

                    if (entry.value instanceof DslObject) {
                        DslObject obj = (DslObject) entry.value

                        if(obj.useJavaClass) {
                            if(item.baseClass) {
                                if(baseClasses.get(getBeanName(item.baseClass)) != null) {
                                    if(!((Set)baseClasses.get(getBeanName(item.baseClass))).contains(entry.key)) {
                                        result = processItem(name, entry.key, obj, result, path, baseClass)
                                    }
                                } else {
                                    result = processItem(name, entry.key, obj, result, path, baseClass)
                                }
                            } else {
                                result = processItem(name, entry.key, obj, result, path, baseClass)
                            }
                        }

                        continue
                    }

                    if (entry.value instanceof DslArray) {
                        DslArray arr = (DslArray) entry.value

                        String imp = getImport(DslType.Array)
                        if(imp)
                            imports.add(imp)

                        if(arr.items instanceof DslObject) {

                            result = processItem(name, entry.key, arr, result, path, baseClass)
                        }

                        if(arr.items instanceof DslProperty) {

                            result = processProperty(name.capitalize(), (String) entry.key, (DslProperty) arr.items, DslType.Array, (Map<String,Map>) result, path )

                        }

                        if(arr.items instanceof DslOneOf) {

                            imp = getImport(DslType.Array)
                            if(imp)
                                imports.add(imp)

                            DslOneOf oo = (DslOneOf) arr.items

                            String objName = ((String) entry.key)
                            String type = getTypeName(oo)

                            result = addFields(name, objName, 'ListExt<' + type + '>', result, path, baseClass)

                            result = processOneOf(type, entry.key, oo, result)
                        }

                        continue
                    }

                    if (entry.value instanceof DslOneOf) {

                        DslOneOf oo = (DslOneOf) entry.value

                        String objName = ((String) entry.key)
                        String type = getTypeName(oo)

                        result = addFields(name, objName, type, result, path, baseClass)

                        result = processOneOf(entry.key.capitalize(), entry.key, oo, result)

                        continue
                    }

                    DslProperty property = (DslProperty) entry.value

                    result = processProperty(name.capitalize(), entry.key, property, property.type, (Map<String,Map>) result, path, baseClass)
                }
            } else {
                result = addFields(name, name.uncapitalize(), name.uncapitalize(), result, path, null)
            }
        }

        return result

    }

    Map processItem(String name, String objName, DslModelItem item, Map<String,Map> result, String path, String baseClass) {

        boolean nameConflict = false
        if(processedItems.contains(name)) {
            nameConflict = true
        }

        DslObject obj = null

        if(item instanceof DslObject) {
            obj = item
        }

        if(item instanceof DslArray && item.items instanceof DslObject) {
            obj = (DslObject) item.items
        }

        def res = cachedItems.findAll ( item1-> item1.value === obj)

        String objPath = ((java.util.Map.Entry) ((LinkedHashMap) res).iterator().next()).key

        String type = getTypeName( obj)

        if(type == null) {
            imports.add(getImport(DslType.Object))
            type = "MapExt"
        }

        if(obj.beanPath && fwEntities.containsKey(getBeanName(obj.beanPath))) {
            if(obj.useJavaClass) {
                imports.add(fwEntities.get(getBeanName(obj.beanPath)))

                type = getBeanName(obj.beanPath).replace("Model", "").capitalize() + "Entity"
            } else {
                imports.add(getImport(DslType.Object))
                type = "MapExt"
            }
        }

        if(obj.additionalProperties != null) {
            if (obj.additionalPropertiesAny && obj.objectProperties == null) {

                result = addFields(name, objName, item instanceof DslObject ? 'Map<String,Object>' : 'ListExt<' + type + '>', result, path, nameConflict, baseClass)
                return result

            } else {
                if (obj.objectProperties) {
                    result = addFields(name, objName, item instanceof DslObject ? type : 'ListExt<' + type + '>', result, path, nameConflict, baseClass)

                    result = processModel(type, obj, (Map<String, Map>) result, objPath)
                    processedItems.add(type.toString())
                    return result
                } else {
                    switch(obj.additionalProperties) {
                        case DslProperty :
                            result = addFields(name, objName, item instanceof DslObject ? 'Map<' + getType(((DslProperty) obj.additionalProperties).type) + ',Object>' : 'ListExt<Map<' + getType(((DslProperty) obj.additionalProperties).type) + ',Object>>', result, path, nameConflict, baseClass)
                            break
                        default :
                            result = addFields(name, objName, item instanceof DslObject ? type : 'ListExt<' + type + '>', result, path, nameConflict, baseClass)

                            result = processModel(type, obj.additionalProperties, (Map<String, Map>) result, objPath)
                            processedItems.add(type.toString())

                    }

                    return result
                }
            }
        } else if(obj.additionalPropertiesAny && obj.objectProperties == null) {
            result = addFields(name, objName, item instanceof DslObject ? 'Map<String,Object>' : 'ListExt<Map<String,Object>>', result, path, baseClass)
            return result
        } else {
            result = addFields(name, objName, item instanceof DslObject ? type : 'ListExt<' + type + '>', result, path, nameConflict, baseClass)

            if(obj.beanPath && fwEntities.containsKey(getBeanName(obj.beanPath)) || type == "MapExt") {
                return result
            }

            result = processModel(type, obj, (Map<String,Map>) result, objPath)
            processedItems.add(type.toString())
            return result
        }
    }

    Map processProperty(String name, String propName, DslProperty property, DslType type, Map<String,Map> result, String path = '$', String baseClass) {

        String imp = getImport(type)
        if(imp)
            imports.add(imp)

        switch (type) {
            case DslType.Array :
                imp = getImport(property.type)
                if(imp)
                    imports.add(imp)

                result = addFields(name, propName.uncapitalize(), 'List<' + getType(property.type) + '>', result, path, baseClass)

                break
            case DslType.String :
                if(property.localized) {
                    imports.add(getImport(type))
                    result = addFields(name, propName.uncapitalize(), 'Localized' + getType(type), result, path, baseClass)
                } else {
                    result = addFields(name, propName.uncapitalize(), getType(type), result, path, baseClass)
                }

                break
            default :
                result = addFields(name, propName.uncapitalize(), getType(type), result, path, baseClass)

                break
        }

        return result
    }

    Map processOneOf(String name, String propName, DslOneOf oneOf, Map<String,Map> result) {

        List typ = intersectOneOf(propName)

        if(baseProps.containsKey(name)) {
            ((Set) baseProps[name]).add(typ.toSet())
        } else {
            baseProps[name] = typ.toSet()
        }

        oneOf.types.eachWithIndex { type, index ->

            def res = cachedItems.findAll ( item-> item.value === oneOf)

            String oneOfPath = ((java.util.Map.Entry) ((LinkedHashMap) res).iterator().next()).key

            DslObject typeCopy = type.copy(DslCopyFlag.All)

            typeCopy.objectProperties = typeCopy.objectProperties.findAll ( item-> {
                return ((Set) baseProps[name])?.contains(item.key)
            })

            result[name] = [
                    'path' : oneOfPath,
                    'extend' : 'MapObject',
                    'fields' : new HashSet()
            ]

            result = processModel(name, typeCopy, result, oneOfPath)
        }

        oneOf.types.eachWithIndex { type, index ->

            DslObject typeCopy = type.copy(DslCopyFlag.All)

            def res = cachedItems.findAll ( item-> item.value === type)

            String typePath = ((java.util.Map.Entry) ((LinkedHashMap) res).iterator().next()).key

            typeCopy.objectProperties = typeCopy.objectProperties.findAll( item-> {
                return !((Set) baseProps[name])?.contains(item.key)
            })

            result[name + type.oneOfIdProperty.enumValues[0].toString().capitalize()] = [
                    'path' : typePath,
                    'extend' : name,
                    'fields' : new HashSet()
            ]

            result = processModel(name + type.oneOfIdProperty.enumValues[0].toString().capitalize(), typeCopy, result, typePath)
        }

        return result
    }

    Map addFields(String name, String propName, String type, Map<String,Map> result, String path, boolean nameConflict = false, String baseClass) {
        if (result[name] && nameConflict) {
            result[name].error = "Name Conflict"
            ((Set) result[name]['fields']).add([
                    'name': propName.uncapitalize(),
                    'baseClass':baseClass,
                    'type': type
            ]) as Map
        } else if (result[name]) {
            ((Set) result[name]['fields']).add([
                    'name': propName.uncapitalize(),
                    'baseClass':baseClass,
                    'type': type
            ]) as Map
        } else {
            result[name] = [
                    'path'  : path,
                    'baseClass':baseClass,
                    'fields': (Set)([
                            [
                                    'name': propName.uncapitalize(),
                                    'type': type
                            ]
                    ])
            ]
        }

        result
    }

    List intersectOneOf(String propName) {

        Map<String, DslModelItem> oneOfObjects = cachedItems.findAll(item -> {
            return item.value instanceof DslOneOf &&
                    (item.key.split("\\.")[item.key.split("\\.").size() - 2] == propName)
        })

        List oneOfTypes = oneOfObjects.collect(item1 -> {
            return ((DslOneOf) item1.value).types.collect(item2 -> {
                return item2.objectProperties.collect(item -> item.key)
            })
        })

        List allTypes = []

        oneOfTypes.each(item1 ->
                item1.each(item -> allTypes.add(item))
        )

        def intersection
        allTypes = allTypes.sort { -((List) it).size() }
        for (int i = 0; i + 1 <= allTypes.size() - 1; i++) {
            intersection = ((List) allTypes[i]).intersect((List) allTypes[i + 1])
        }

        return intersection != null ? intersection.toList() : []
    }
}
