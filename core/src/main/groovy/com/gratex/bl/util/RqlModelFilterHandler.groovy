package com.gratex.bl.util

import com.gratex.bl.context.CoreTransactionContext
import com.gratex.bl.dsl.*
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.utils.filters.PredicateSupportConfig
import com.gratex.rqlAntlr.model.IOpType
import com.gratex.rqlAntlr.model.Type
import com.gratex.rqlAntlr.mongo.FilterHandler
import com.gratex.rqlAntlr.mongo.ICustomHandler
import com.gratex.rqlAntlr.mongo.conf.TypeInfo
import groovy.transform.CompileStatic
import org.bson.types.Binary
import org.bson.types.ObjectId

import java.time.*

@CompileStatic
class RqlModelFilterHandler extends FilterHandler{
    DslObject model
    ZoneId zone
    boolean safeOperators

    RqlModelFilterHandler(boolean safeOperators, DslObject model, ZoneId zone ) {
        this.model = model
        this.zone = zone
        this.safeOperators = safeOperators
    }

    void safeOperatorString(String value, Type type, DslProperty prop ) {
        if (type in [Type.eq, Type.in, Type.startsWith, Type.like, Type.gt, Type.lt, Type.ge, Type.le]) {
            if (Type.eq != type && Type.in != type) {
                int minChars = prop.minLengthSearch
                if (minChars != 0) {
                    if (value.length() < minChars)
                        throw new FrameworkException(ApplicationExceptions.RQL_MIN_CHARS_EXCEPTION, null,
                                prop.propertyId, minChars)
                }
            }

            if (type == Type.like && (value.startsWith('%') || value.startsWith('?'))) {
                throw new FrameworkException(ApplicationExceptions.RQL_NOT_ALLOWED_OPERATOR, null, prop.propertyId, type)
            }
        } else {
            throw new FrameworkException(ApplicationExceptions.RQL_NOT_ALLOWED_OPERATOR, null, prop.propertyId, type)
        }

    }

    boolean safeOperator(Type type, DslProperty prop ) {
        if (!(type in [Type.eq, Type.lt, Type.gt, Type.lt, Type.ge, Type.le, Type.in ]))
            throw new FrameworkException(ApplicationExceptions.RQL_NOT_ALLOWED_OPERATOR, null, prop.propertyId, type)
    }


    @Override
    ICustomHandler unApply(IOpType type, TypeInfo i, String name, String baseName) {

        DslModelItem prop = model.path(name)
        if ( prop == null)
            return null

        return new ICustomHandler() {

            @Override
            Object unapply(final Object value) {

                if (prop instanceof DslArray){
                    prop = prop.asArray().items
                }

                Type opType = (Type)type
                if(prop instanceof DslProperty) {
                    DslProperty dslProp = prop.asProperty()
                    if ( safeOperators) {
                        if (dslProp.type == DslType.String) {
                            safeOperatorString(value.toString(), opType, dslProp)
                        } else {
                            safeOperator(opType, dslProp)
                        }
                    }

                    switch (dslProp.type) {

                        case DslType.String:
                            return value.toString()

                        case DslType.Date:
                            var v = value.toString();
                            try{
                                return LocalDate.parse(v);
                            }catch (Exception exc){
                                LocalDateTime t = LocalDateTime.parse(v).atZone(zone).withZoneSameInstant( ZoneId.of("UTC").normalized() ).toLocalDateTime()
                                return t.toLocalDate();
                            }

                        case DslType.Time:
                            return LocalTime.parse(value.toString())

                        case DslType.Datetime:
                            def v = value.toString()
                            LocalDateTime t = LocalDateTime.parse(v).atZone(zone).withZoneSameInstant( ZoneId.of("UTC").normalized() ).toLocalDateTime()
                            def ctx = PredicateSupportConfig.context()
                            if(ctx){
                                def tctx = ctx.getBean(CoreTransactionContext.class)?.getHttpContext()?.rqlRequest()
                                if(tctx) tctx.map(t, v)
                            }
                            return t

                        case DslType.DatetimeOffset:
                            return LocalDateTime.parse(value.toString())

                        case DslType.Decimal:
                            return new BigDecimal(value.toString())

                        case DslType.Currency:
                            return new BigDecimal(value.toString())

                        case DslType.Long:
                            return Long.parseLong(value.toString())

                        case DslType.Int:
                            return Integer.parseInt(value.toString())

                        case DslType.Boolean:
                            return Boolean.parseBoolean(value.toString())

                        case DslType.Double:
                            return Double.parseDouble(value.toString())

                        case DslType.Duration:
                            return Duration.parse(value.toString())

                        case DslType.Binary:
                            return new Binary(Base64.decoder.decode(value.toString()))

                        case DslType.ObjectId:
                            return new ObjectId(value.toString())

                    }
                }

                return value
            }

            @Override
            String name() {
                return baseName
            }
        }

     }

}