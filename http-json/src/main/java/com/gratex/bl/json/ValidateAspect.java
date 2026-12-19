package com.gratex.bl.json;

/*
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;


@Aspect
public class ValidateAspect {

    @Autowired
    JsonSchemaValidator validator;

    @Before("execution(@com.gratex.json.JsonValidate public * *(..))")
    public void advice(JoinPoint jp) {
        MethodSignature ms = (MethodSignature) jp.getSignature();
        Method m = ms.getMethod();
        JsonValidate v = m.getAnnotation(JsonValidate.class);

        int i = 0;
        for(Parameter p : m.getParameters()){
            RequestBody rb = p.getAnnotation(RequestBody.class);
            if(rb != null) validator.validate(v.value(), jp.getArgs()[i]);
            i++;
        }

    }

}
*/
