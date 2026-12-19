package com.gratex.bl.model

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@Component
@CompileStatic
class Locale extends EntityModel {  //implements ApplicationContextAware

/*    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        enumEnt = new LazyRef<>(EnumEntity.class, applicationContext, true, 'enumEntity')
    }*/

//    @Autowired
//    @Lazy
/*
    LazyRef<EnumEntity> enumEnt

    EnumEntity enumEntity(){
        return enumEnt.get()
    }
*/

    @Autowired ApplicationEnvironment applicationEnvironment

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        enumEntity.model
    }

    List<? extends Map> data () {
        List<java.util.Locale> locales = applicationEnvironment.allowedLanguageIds().collect {
            java.util.Locale.forLanguageTag(it)
        }

        List<Map> result = []
        java.util.Locale.getAvailableLocales().each { java.util.Locale locale->
            if ( !locale.getCountry())
                return

            Map<String,String> displayNames = [:]
            locales.each {
                displayNames.put( it.toLanguageTag(),locale.getDisplayName(it))
            }
            result.add ([
                    code : locale.toLanguageTag(),
                    name : new LocalizedString(displayNames)
            ])
        }
        return result
    }
}