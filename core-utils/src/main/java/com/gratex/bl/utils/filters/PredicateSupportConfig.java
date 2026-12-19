package com.gratex.bl.utils.filters;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class PredicateSupportConfig implements InitializingBean , ApplicationContextAware {

    private static volatile boolean _yLike = true;
    private static volatile boolean _fLike = true;
    private static volatile boolean _xLike = true;

    @Value("${application.rql.yLike.enabled:true}")
    public boolean yLike = _yLike;

    @Value("${application.rql.fLike.enabled:true}")
    public boolean fLike = _fLike;

    @Value("${application.rql.xLike.enabled:true}")
    public boolean xLike = _xLike;

    @Override
    public void afterPropertiesSet() throws Exception {
        _yLike = yLike;
        _fLike = fLike;
        _xLike = xLike;
    }

    private static volatile ApplicationContext context;

    public static ApplicationContext context(){
        return context;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }
}
