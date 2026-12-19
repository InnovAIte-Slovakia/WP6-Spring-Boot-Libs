package com.gratex.bl.generator;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Documentation annotation for controllers and their methods
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Description {
    /**
     * Text description of controller or controller method
     */

    String value() default "";

    /**
     * Free string references to other artifacts like use cases, ...
     */
    String[] references() default  {};

    String[] clients() default  {};
}