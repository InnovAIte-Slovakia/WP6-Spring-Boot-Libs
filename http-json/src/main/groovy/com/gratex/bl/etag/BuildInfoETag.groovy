package com.gratex.bl.etag

import com.gratex.bl.buildinfo.BuildInfo
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.EnumCacheListener
import groovy.transform.CompileStatic
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.BeansException
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.http.HttpStatus

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException

@CompileStatic
class BuildInfoETag implements EnumCacheListener, InitializingBean, ApplicationContextAware{

    @Override
    void onRelease(String tpe) {}

    @Override
    void onRelease(String tpe, Object code) {}

    volatile String time

    @Override
    void onReleaseAll(long t) {
        this.time = Long.toString(t, Character.MAX_RADIX)
    }

    @Override
    void afterPropertiesSet() throws Exception {
        time = buildInfo.buildTime
    }

    @Autowired
    private BuildInfo buildInfo

    ApplicationContext applicationContext

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext
    }

    static String toSHA1(byte[] convertme) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1")
        return Base64.getEncoder().encodeToString(md.digest(convertme))
    }

    boolean apply(HttpServletRequest req, HttpServletResponse res, String ver = ''){
        if(ver) ver = '-'+ver
        def tag = buildInfo.buildTime+'-'+buildInfo.version+ver
        if(time) tag = time +'-' + tag

        def tctx = applicationContext.getBean(TransactionContext.class)
        def lang = tctx?.getLanguage()?.getLanguage()

        def qs = req.getQueryString()
        if(qs == null){
            qs = ''
        }else{
            qs = toSHA1(qs.getBytes(StandardCharsets.UTF_8))
        }

        if(lang) tag = lang + qs +'-' + tag

        res.setHeader('Cache-Control', 'private')
        res.setHeader('ETag', tag)

        def eTag = req.getHeader('If-None-Match')
        if(eTag == tag && req.getHeader("Range") == null){
            res.setStatus(HttpStatus.NOT_MODIFIED.value())
            return  true
        }

        return false
    }

}
