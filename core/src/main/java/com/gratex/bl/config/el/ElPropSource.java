package com.gratex.bl.config.el;

import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.util.StringValueResolver;

public class ElPropSource extends PropertySourcesPlaceholderConfigurer{

    @Override
    protected void doProcessProperties(ConfigurableListableBeanFactory beanFactoryToProcess, StringValueResolver valueResolver) {
        super.doProcessProperties(beanFactoryToProcess, strVal -> ElValueFn.decode( valueResolver.resolveStringValue(strVal) ));
    }
}
