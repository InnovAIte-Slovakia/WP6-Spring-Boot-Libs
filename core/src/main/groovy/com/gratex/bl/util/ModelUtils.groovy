package com.gratex.bl.util

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.database.PathInfo
import com.gratex.bl.dsl.*
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.http.JsonSchemaGenerator.SchemaType
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId

import java.time.*

@CompileStatic
class ModelUtils {

    static void convertMapByModel( Map map, DslModelItem model, TransactionContext ctx, boolean preserveNullValues = true) {
        ModelGenericReadMapper genericMapper = new ModelGenericReadMapper()
        genericMapper.preserveNullValues(preserveNullValues)
        genericMapper.apply(ctx, map, model)
    }

    static convertByProperty(DslModelItem prop, Object value, TransactionContext transactionContext) {
        if ( value instanceof String ) {
            String str = (String)value

            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.String:
                    if (prop instanceof DslProperty && prop.localized )
                        return new LocalizedString(str)
                    break
                case DslType.Date:
                    return LocalDate.parse(str)

                case DslType.DatetimeOffset:
                    return ZonedDateTime.parse(str)

                case DslType.Datetime:
                    return LocalDateTime.parse(str).atZone(
                            (transactionContext == null?ApplicationEnvironment.tctx():transactionContext)
                                    .getTimeZone()).withZoneSameInstant( ZoneId.of("UTC").normalized() ).toLocalDateTime()

                case DslType.Time:
                    return LocalTime.parse(str)

                case DslType.Duration:
                    return Duration.parse(str)

                case DslType.ObjectId:
                    return new ObjectId (str)

                case DslType.Long:
                    return Long.parseLong(str)

                case DslType.Int:
                    return Integer.parseInt(str)

                case DslType.Boolean:
                    return Boolean.parseBoolean(str)

                case DslType.Double:
                    return Double.parseDouble(str)

                case DslType.Binary:
                    return new Binary(Base64.decoder.decode(str))

                case DslType.Currency:
                case DslType.Decimal:
                    return new BigDecimal (str)
            }

        } else if (value instanceof Integer ) {
            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.Long:
                    return (Long)value
                case DslType.Decimal:
                case DslType.Currency:
                    return new BigDecimal((Integer)value)
            }
        } else if ( value instanceof Long) {
            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.Int:
                    return (Integer)value
                case DslType.Decimal:
                case DslType.Currency:
                    return new BigDecimal((Long)value)
            }
        } else if (value instanceof Float ) {
            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.Decimal:
                case DslType.Currency:
                    return new BigDecimal((Float)value)
                case DslType.Double:
                    return value as Double
            }
        } else if ( value instanceof Double) {
            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.Decimal:
                case DslType.Currency:
                    return new BigDecimal((Double)value)
            }
        } else if ( value instanceof BigDecimal) {
            DslType propType = prop.asProperty().type
            switch (propType) {
                case DslType.Double:
                    return ((BigDecimal)value).doubleValue()
            }
        } else if ( value instanceof Map ) {
            if ( prop instanceof DslProperty ) {
                if ( prop.localized )
                    return new LocalizedString(null, value)
                else if ( prop.ref != null)
                    return value.values().first()
            }
        }
        //return null if value was not modified
        return null
    }

    static PathInfo.Type dsl2PathInfoType(DslType type) {

        switch (type) {
            case DslType.String:
                return PathInfo.Type.String
                
            case DslType.Long:
                return PathInfo.Type.Long
                
            case DslType.Int:
                return PathInfo.Type.Int
                
            case DslType.Decimal:
                return PathInfo.Type.Decimal
                
            case DslType.Currency:
                return PathInfo.Type.Currency
                
            case DslType.Double:
                return PathInfo.Type.Double
                
            case DslType.Date:
                return PathInfo.Type.Date
                
            case DslType.Datetime:
                return PathInfo.Type.Datetime

            case DslType.DatetimeOffset:
                return PathInfo.Type.DatetimeOffset
                
            case DslType.Time:
                return PathInfo.Type.Time
                
            case DslType.Boolean:
                return PathInfo.Type.Boolean
                
            case DslType.ObjectId:
                return PathInfo.Type.ObjectId
                
            case DslType.Duration:
                return PathInfo.Type.Duration
                
            case DslType.Binary:
                return PathInfo.Type.Binary
                
        }
        return null
    }

    static DslObject modelBySchema (DslObject model, SchemaType schemaType ) {
        if (!model)
            return model

        return model.applyRecursive(DslCopyFlag.Properties, schemaType,   item -> {
            if (item.internal)
                return null

            switch (item.schemaType) {
                case SchemaType.create:
                    if (item.calculated)
                        return null
                    break

                case SchemaType.update:
                    if (item.calculated)
                        return null
                    break

                case SchemaType.get:
                    if (!item.persistent )
                        return null
                    break
            }
            return item
        }).asObject()

    }

    static DslObject modified( DslObject model, ModelModificationOption mmo ) {
        return model.applyRecursive(DslCopyFlag.Properties, SchemaType.create) { DslModelItem item ->
            if (mmo.allFieldsOptionals()) { item.required( false ) }
            if (mmo.noInputRules()) { item.clearInputRules() }
            if (mmo.noSaveRules()) { item.clearSaveRules() }
            if (mmo.noInputValidations()) { item.clearInputValidations() }
            if (mmo.noSaveValidations()) { item.clearSaveValidations() }
            if (mmo.noPermissions()) { item.clearPermissions() }
            return item
        }.asObject()
    }

    static Collection<String> compareRequired(DslObject contextModel, DslObject repoModel) {
        Set<String> result = new HashSet<>()
        compareRequired(result,contextModel,repoModel,null)
        return result
    }

    static void compareRequired(Set<String> paths, DslModelItem model1, DslModelItem model2, String path) {
        if ( model1 === model2)
            return

        //String innerPath = path == null ? entry.key : path + '.' + entry.key
        if ( model1.required && (model2 == null || !model2.required))
            paths.add(path)

        if ( model1 instanceof DslArray) {
            if ( model1.items instanceof DslObject || model1.items instanceof DslOneOf)
                compareRequired(paths , model1.items, model2 instanceof DslArray ? model2.items : null, path)

        } else if ( model1 instanceof DslOneOf ) {
            boolean sameType =  model2 instanceof DslOneOf && model2.types.size() == model1.types.size()
            for (int i = 0; i < model1.types.size(); i++ )
                compareRequired(paths , model1.types[i], sameType? model2.asOneOf().types[i] : null, path)
        } else if ( model1 instanceof DslObject && model1.objectProperties != null) {
            Map<String,DslModelItem> props2 = model2 instanceof DslObject ? model2.objectProperties : null
            for (entry in model1.objectProperties) {
                DslModelItem prop = entry.value
                String innerPath = path == null ? entry.key : path + '.' + entry.key
                compareRequired(paths , prop , props2 == null ? null : props2.get(entry.key), innerPath)
            }
        }
    }

    static void removeByModel ( DslObject model , Collection<String> props ) {
        if ( props == null )
            return

        props.removeAll( prop -> model.path(prop) == null )

    }
}
