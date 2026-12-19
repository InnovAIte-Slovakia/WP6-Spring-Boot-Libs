// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.model

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.repository.type.LocalizedString
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

import java.time.ZoneId
import java.time.format.TextStyle

@Component
@CompileStatic
class TimeZone extends EntityModel { //implements ApplicationContextAware

/*    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        enumEnt = new LazyRef<>(EnumEntity.class, applicationContext, true, 'enumEntity')
    }

    LazyRef<EnumEntity> enumEnt

    EnumEntity enumEntity(){
        return enumEnt.get()
    }*/

    @Autowired ApplicationEnvironment applicationEnvironment

    @Autowired
    EnumEntity enumEntity

    @Override
    def init() {
        enumEntity.model
    }

    @Override
    List<? extends Map> data(){
        List<java.util.Locale> locales = applicationEnvironment.allowedLanguageIds().collect {
            java.util.Locale.forLanguageTag(it)
        }

        List<? extends Map> result = []
        ZoneId.getAvailableZoneIds().each { String timeZoneId ->
            if ( timeZoneId.indexOf('/') == -1 )
                return

            ZoneId tz = ZoneId.of(timeZoneId)

            Map<String,String> displayNames = [:]
            String prefix = timeZoneId.replace('_',' ') + ', '
            locales.each {
                displayNames.put( it.toLanguageTag(), prefix + tz.getDisplayName(TextStyle.FULL,it))
            }
            ((List)result).add ([
                    code : timeZoneId,
                    name : new LocalizedString(displayNames)
            ])
        }
        return result
    }
}