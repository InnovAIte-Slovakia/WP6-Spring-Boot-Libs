package com.gratex.bl.context


import com.gratex.bl.exception.ExceptionCode
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.ValidationExceptions
import com.gratex.bl.interfaces.DynamicContext
import com.gratex.bl.interfaces.ExecutionContext
import com.gratex.bl.interfaces.RuleResult
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.service.CoreDynamicContext
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import org.bson.types.ObjectId

import java.text.MessageFormat

@CompileStatic
abstract class CoreExecutionContext extends CoreDynamicContext  implements ExecutionContext {

    TransactionContext transactionContext

    /**
     *
     * @return metadata of current scope
     */
//    DslModelItem meta


    RuleResult ruleResult


    List<Map> errors
    List<Map> warnings

    /**
     * @return cache scoped on primary entity
     */
    DynamicContext getCache() {
        transactionContext.entityManager.cache
    }

    @Override
    void assertEntity(MapExt entity, Object entityId ) {
        if ( entity == null ) {
            throw new FrameworkException( ApplicationExceptions.ENTITY_NOT_FOUND, null, entityId )
        }
    }

    @Override
    void error(ExceptionCode exceptionCode, Object... paramList ) {
        Assert.notNull(exceptionCode)?.message("errorCodeEnum")

        String localMessage = exceptionCode.message.toString()
        String message = MessageFormat.format(localMessage, paramList)
        error ( message)
    }

    @Override
    void exception( ExceptionCode exceptionCode, Object... paramList) {
        error(exceptionCode,paramList)
        throwIfErrors()
    }

    @Override
    void error( String reason ) {
        if ( errors == null)
            errors = []

        errors.add( [ message : reason ] )
    }

    @Override
    void exception( String reason ) {
        error(reason)
        throwIfErrors()
    }

    @Override
    void throwIfErrors () {
        if ( errors) {
            throw new FrameworkException(ValidationExceptions.MODEL_VALIDATION_ERROR, [reasons:errors],null)
        }
    }

    @Override
    void warning( String reason ) {
        warning ( reason, null)
    }

    void warning( String reason , Map hints ) {
        warnings.add( [id: new ObjectId(), message: reason, hints:hints ] )
    }

    void warning(ExceptionCode exceptionCode, Map hints, Object... paramList ) {
        Assert.notNull(exceptionCode)?.message("errorCodeEnum")

        String localMessage = exceptionCode.message.toString()
        String message = MessageFormat.format(localMessage, paramList)
        warning ( message, hints)
    }

}
