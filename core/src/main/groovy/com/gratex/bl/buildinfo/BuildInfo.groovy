package com.gratex.bl.buildinfo

import com.gratex.bl.application.ApplicationEnvironmentStatic
import com.gratex.bl.interfaces.monitoring.AppVersion
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.support.ResourcePatternResolver
import org.springframework.stereotype.Component

import java.security.SecureRandom
import java.util.jar.Manifest

@Component
@CompileStatic
class BuildInfo implements InitializingBean, AppVersion {
    static Logger log = LoggerFactory.getLogger(BuildInfo.class)

    Manifest manifest = null

    @Autowired
    ResourcePatternResolver resourceResolver

    static String appVersion() {
        // registry.example.com/gnotheia/polycontext-processor:63
        String img = System.getenv("APP_IMAGE");
        if(img == null || img.isBlank()){
            img = System.getProperty("APP_IMAGE");
        }
        if(img != null && !img.isBlank()){
            int si = img.indexOf(':');
            if(si != -1){
                return img.substring(si+1);
            }
        }
        return null;
    }

    @Override
    void afterPropertiesSet() throws Exception {
        def url = getClass().getProtectionDomain().getCodeSource().getLocation().toString()
        def ind = url.indexOf('!')
        if(ind > 0){
            url = url.substring(0, ind)+'!/META-INF/MANIFEST.MF'
            url = url.replace(':nested:',':file:')
            try {
                url.toURL().openStream().withCloseable { is ->
                    Manifest m = new Manifest()
                    m.read(is)

                    def v = manifest.getMainAttributes().getValue('Project-Version')
                    if (v != null && !v.isEmpty()) {
                        manifest = m
                    }
                }
            }catch (Exception exc){
                log.debug(exc.getMessage(), exc)
            }
        }else{
            def res = resourceResolver.getResources('classpath:/META-INF/MANIFEST.MF')
            for(def r : res) {
                Manifest m = new Manifest()
                r.inputStream.withCloseable { i ->
                    m.read(i)
                }

                def v = m.getMainAttributes().getValue('Project-Version')
                if(v != null && !v.isEmpty()){
                    manifest = m
                }
            }

        }

        if(manifest == null){
            def f = new File('/home/user/app/META-INF/MANIFEST.MF')
            if(f.isFile()){
                f.newInputStream().withCloseable { is ->
                    manifest = new Manifest()
                    manifest.read(is)
                }
            }
        }

        if(manifest == null){
            manifest = new Manifest()
        }

        buildTime = manifest.getMainAttributes().getValue('Build-Time')
        if(buildTime == null || buildTime.isEmpty()) buildTime = Long.toString(System.currentTimeMillis(), Character.MAX_RADIX)

        version = manifest.getMainAttributes().getValue('Project-Version')
        if(version == null || version.isEmpty()){
            def v = appVersion()
            if(v == null || v.isEmpty()) {
                version = Integer.toString(new SecureRandom().nextInt(), Character.MAX_RADIX)
            }else{
                version = v
            }
        }
    }

    String buildTime

    String version

    String getEnvironmentType() { return ApplicationEnvironmentStatic.environmentType }

    String getInstanceType() { return ApplicationEnvironmentStatic.instanceType }

}
