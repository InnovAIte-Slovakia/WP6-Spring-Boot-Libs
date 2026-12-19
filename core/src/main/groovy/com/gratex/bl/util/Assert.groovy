package com.gratex.bl.util

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import groovy.transform.CompileStatic
import org.springframework.util.StringUtils

@CompileStatic
/**
 * Util class for more effective assertions where message argument is evaluated only when assertion is false
 * usage is like this ( do not omit the question mark):
 *
 * Assert.notNull(expression)?.message("Message data: $data")
 */
class Assert {

    static Assert instance = new Assert()

    /**
     *
     * @return null if expression is null otherwise return Assert instance
     */
    static Assert notNull( def expression ) {
        expression == null ? instance : null
    }

    static Assert isNull( def expression ) {
        expression !=null ? instance : null
    }
/*    static String testAssert(){
        return "Assert tested"
    }*/

    static Assert isInstanceOf(Class type, def obj ) {
        type != null && type.isInstance(obj)?null:instance
    }

    static Assert hasLength( String text) {
        StringUtils.hasLength(text) ? null: instance
    }
        /**
     *
     * @return null if expression is true otherwise return Assert instance
     */
    static Assert isTrue(def condition){
        condition ? null : instance
    }

    void message( String message ) {
        throw new IllegalArgumentException(message)
    }

    void message404( String message, String id) {
        throw new FrameworkException(ApplicationExceptions.RESOURCE_NOT_FOUND, new IllegalArgumentException(message), id)
    }

}
