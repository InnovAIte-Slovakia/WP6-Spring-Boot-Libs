package com.gratex.bl.config.el;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

public class ElConfig {

//    @Bean
//    @Lazy(false)
//    public ElValueFn customSpelFunctions(){
//        return new ElValueFn();
//    }

    @Bean
    @Lazy(false)
    public ElPropSource elPropSources(){
        return new ElPropSource();
    }

}
