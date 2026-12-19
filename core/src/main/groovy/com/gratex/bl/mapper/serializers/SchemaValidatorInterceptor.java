package com.gratex.bl.mapper.serializers;

import com.gratex.bl.mapper.serializers.read.WebMappingJackson2HttpMessageConverter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class SchemaValidatorInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(handler instanceof HandlerMethod m){
            Validate v = m.getMethod().getAnnotation(Validate.class);
            WebMappingJackson2HttpMessageConverter.setValidate(v);
        }else{
            WebMappingJackson2HttpMessageConverter.setValidate(null);
        }

        return HandlerInterceptor.super.preHandle(request, response, handler);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        WebMappingJackson2HttpMessageConverter.setValidate(null);
    }
}
