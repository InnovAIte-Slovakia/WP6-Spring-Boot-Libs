package com.gratex.bl.util

import com.gratex.bl.exception.ExceptionObject
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.interfaces.TransactionContext
import org.slf4j.Logger

/**
 * Writes exception to log with hints if hints are available
 */
class LogUtils {

    static void error(Logger logger, Throwable ex) {
        if (ex instanceof FrameworkException) {
            logger.error("Framework exception thrown hints: ${ex.hints}", ex)
        } else {
            logger.error('Exception thrown: ', ex)
        }
    }

    static void error(Logger logger, String message, Throwable ex) {
        if (ex instanceof FrameworkException) {
            logger.error("$message , hints: ${ex.hints}", ex)
        } else {
            logger.error(message, ex)
        }
    }

    static Map toError( ExceptionObject error , TransactionContext transactionContext){
        return [
                code : error.code,
                messages : error.allMessages,
                params : error.params?.findAll{ it }?.collect { it.toString() },
                hints : error.hints,
                caller : transactionContext.callerName
        ]
    }

    static Map toError( Throwable ex , TransactionContext transactionContext, boolean includeStackTrace = true){
        ExceptionObject error = new ExceptionObject( ex, true )
        Map err = toError(error,transactionContext)
        if ( includeStackTrace )
            err.stackTrace = error.stackTrace
        return err
    }


}
