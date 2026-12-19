package com.gratex.bl.config

import com.gratex.bl.application.ApplicationEnvironment
import com.gratex.bl.config.el.ElValueFn
import com.gratex.bl.util.Assert
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.stereotype.Component

@CompileStatic
@Component
class EnvironmentProperties {

    @Autowired
    ApplicationEnvironment applicationEnvironment

    /**
     * Finds properties in environment by prefix and optional suffix
     * @param prefix
     * @param suffix
     * @return
     */
    Properties properties(String prefix, String suffix = null) {

        Assert.notNull(prefix)?.message( 'prefix')
        Properties props = new Properties()

        applicationEnvironment.properties.each { k, v ->
            String nm = k.toString()
            if (nm.startsWith(prefix) && (suffix == null || nm.endsWith(suffix))) {
                if (v instanceof String) {
                    props.put(k, ElValueFn.decode((String) v))
                } else {
                    props.put(k, v)
                }
            }
        }

        return props
    }

}
