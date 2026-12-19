package com.gratex.bl.dsl

import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import groovy.transform.CompileStatic
import org.springframework.util.Assert

import java.util.function.Function
import java.util.function.Predicate

/**
 * Object type. Object contains named properties
 */
@CompileStatic
class DslOneOf extends DslModelItem<List> {
    List<DslObject> types
    String className
    boolean classModelSplit

    DslOneOf build() {
        if ( alreadyBuilt )
            return this
        super.build()
        for (type in types) {

            type.build()
            String firstOneOfVal = type.oneOfIdProperty?.enumValues?.first()?.toString()?.capitalize()
            Assert.notNull(firstOneOfVal, 'One of type value not defined on property: ' + this.propertyId)
            type.propertyId = this.propertyId + firstOneOfVal

            refreshRecursiveFlags((DslModelItem)type)
            //TODO: assert oneofid prop and enum values
        }
        return this
    }

    DslOneOf types(List<DslObject> types) {
        alreadyBuilt = false
        if ( types == null)
            this.types = types
        else
            this.types.addAll(types)
        return this
    }

    DslOneOf type(DslObject type) {
        if ( types == null)
            this.types = [type]
        else
            this.types.add(type)
        return this
    }

    @Override
    boolean isEmpty() { return types == null || types.isEmpty() }

    @Override
    DslOneOf copy(DslCopyFlag... flags) {
        DslOneOf result = new DslOneOf()
        flags = defaultCopyFlags(flags)
        mergeTo(result, flags)
        if (types != null)
            result.types = new LinkedList<>(this.types)
        result.className = this.className
        result.classModelSplit = this.classModelSplit
        return result
    }

    @Override
    Map saveModel() {
        Map map = [
                type: types.collect ( item -> item.saveModel() ) ,
        ]
        return map

    }

/*
    boolean matchPathPart(DslObject type, String pathPart) {
        boolean isWildcard = pathPart.contains('*') || pathPart.contains('?')

        String pathPartStr = isWildcard ? pathPart.toString() : null

        for (value in type.oneOfIdProperty.enumValues)
            if (isWildcard) {
                if (StringUtils.wildcardMatch(value.toString(), pathPartStr))
                    return true
            } else
                return value == pathPart

        return false
    }
*/

    DslObject findType(Map value) {
        for (type in types) {
            Object oneOfVal = value.get(type.oneOfIdProperty.propertyId)
            if ( oneOfVal instanceof Map && oneOfVal.size() == 1 )
                oneOfVal = oneOfVal.values().first()

            if (type.oneOfIdProperty.enumValues.contains(oneOfVal))
                return type
        }
        return null

        //  Assert.notNull(null,"OneOf type not found on path $path")

    }

    DslObject trySpecificPart(String pathPart) {
        if ( pathPart.startsWith('#')) {
            try {
                int index = Integer.parseInt(pathPart.substring(1))
                return types[index]
            } catch (NumberFormatException ex) {
                return null
            } catch (ArrayIndexOutOfBoundsException ex) {
                return null
            }
        } else if (pathPart.startsWith('@')) {
            String enumVal = pathPart.substring(1)

            for (obj in types) {
                if (obj.oneOfIdProperty != null && obj.oneOfIdProperty.enumValues.contains(enumVal)) {
                    return obj
                }
            }
        }

        return null
    }

    DslOneOf classModelSplit(boolean value = true) {
        this.classModelSplit = value
        return this
    }

    @Override
    DslModelItem selectOne(String pathPart) {
        if (types == null)
            return null

        DslModelItem result = trySpecificPart(pathPart)
        if ( result != null )
            return result

        for (type in types) {
            //return the first path matching
            result = type.selectOne(pathPart)
            if ( result != null )
                return result
        }
        return null
    }

    @Override
    Map<String, DslBase> selectAll(Collection<String> pathParts) {
        Map<String, DslBase> result = [:]

        if (types == null)
            return result

        for (part in pathParts) {
            DslModelItem item = trySpecificPart(part)
            if ( item != null )
                result.put(part, item)
            else {
                int i = 0
                for (type in types) {
                    boolean found = type.selectOne(part) != null
                    if (found)
                        result.put('#'+i , type)
                    i++
                }
            }
        }

        return result

    }

    @Override
    void setPath(String pathPart, DslBase item) {

        if (types == null)
            types = []

        if ( pathPart.startsWith('#')) {
            int i = Integer.parseInt(pathPart.substring(1))
            while ( types.size() <= i)
                types.add(null)
            types.set(i, (DslObject) item)
        } else {

            DslModelItem part = trySpecificPart(pathPart)
            if (part == null) {
                types.add((DslObject) item)
            } else {
                types.set(types.indexOf(part), (DslObject)item)
            }



        }

    }

/*
    @Override
    protected void removeAll(Collection<String> pathParts) {
        if (types == null)
            return
        alreadyBuilt = false
        Map<String, DslBase> complements = selectAll(pathParts)
        for ( entry in complements )
            entry.value.removeAll(pathParts)
    }
*/

    @Override
    <T extends DslModelItem> Map<String, T> findAll(Class<T> cls, List<String> path, Predicate<T> closure) {
        Map<String, T> result
        if (cls.isAssignableFrom(this.class) && closure.test((T) this)) {
            result = [:]
            result.put(path.join('.'), (T) this)
        }

        if (types != null) {
            int i = 0
            for (item in types) {
                path.add('#'+i)
                Map<String, T> subResult = item.findAll(cls, path, closure)
                path.removeLast()
                if (subResult != null) {
                    if (result == null)
                        result = subResult
                    else
                        result.putAll(subResult)
                }
                i++
            }

        }

        return result
    }


    @Override
    protected <T extends DslModelItem> void traverseAll (DslModelContext<T> ctx, Function<DslModelContext<T>,Boolean> closure) {
        ctx.item = (T)this
        if (ctx.cls.isAssignableFrom(this.class))
            if ( !closure.apply(ctx) )
                return

        if (types != null) {
            int i = 0
            for (item in types) {
                ctx.path.add('#'+i)
                ctx.itemPath.add(item)
                item.traverseAll(ctx, closure)
                ctx.path.removeLast()
                ctx.itemPath.removeLast()
                i++
            }
        }
    }

    @Override
    protected DslModelItem applyAll(List<String> path, JsonSchemaGenerator.SchemaType schemaType, Function<DslModelItem, DslModelItem> closure) {
        if ( this.schemaType != null )
            schemaType = this.schemaType
        else
            this.schemaType = schemaType

        if (closure.apply(this) == null) {
            return null
        }

        if (types != null) {
            List<DslObject> items = []
            int i = 0
            for (item in types) {
                path.add('#'+i)
                DslObject subType = (DslObject)item.applyAll(path, schemaType, closure)
                path.removeLast()
                if (subType != null) {
                    items.add(subType)
                }

            }
            types = items
        }
        return types.isEmpty()?null:this
    }

    DslOneOf className (String value) {
        this.className = value
        return this
    }

    @Override
    DslBase copyEmpty( DslCopyFlag ... flags ) {
        if (types != null) {
            if ( flags.contains(DslCopyFlag.All) || flags.contains(DslCopyFlag.Flatten) ) {
                List<DslObject> copyTypes = []
                for (t in types)
                    copyTypes.add(t.copyEmpty(flags))

                DslOneOf result = DslFactory.oneOf(copyTypes)
                return result
            } else
                return DslFactory.oneOf([])

        }
        return copyEmpty(flags)
    }

}