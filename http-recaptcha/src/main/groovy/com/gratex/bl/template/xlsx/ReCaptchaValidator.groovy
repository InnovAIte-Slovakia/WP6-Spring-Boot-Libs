package com.gratex.bl.template.xlsx

import com.gratex.bl.http.Http5Client
import groovy.json.JsonSlurper
import groovy.transform.CompileStatic
import org.apache.hc.client5.http.classic.methods.HttpPost
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder
import org.apache.hc.core5.http.HttpEntity
import org.apache.hc.core5.http.HttpHost
import org.apache.hc.core5.http.NameValuePair
import org.apache.hc.core5.http.io.entity.EntityUtils
import org.apache.hc.core5.http.message.BasicNameValuePair
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value

//import groovyx.net.http.HttpResponseDecorator
//import groovyx.net.http.RESTClient
//import org.apache.http.HttpResponse

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.util.Assert

//import org.zalando.logbook.Logbook


/**
 * Installation notes:
 *
 * import google certificate if needed ( in case of SSLHandshakeException )
 *
 * see https://wiki.xnat.org/display/XKB/Accessing+HTTPS+sites+with+Java+tools
 *
 *
 *
 * set JVM DNS caching   -Dsun.net.inetaddr.ttl=30
 * see https://developers.google.com/recaptcha/old/docs/java
 *
 *
 */
@Component
@CompileStatic
class ReCaptchaValidator {
    protected final static String ReCaptchaUrl = "https://www.google.com/recaptcha/api/siteverify"

    @Value('${security.recaptcha.secret.key}')
    String secretKey

    @Value('${security.recaptcha.proxy.server:}')  //host:port
    String proxyServer

    @Value('${security.recaptcha.proxy.server.protocol:http}')  //host:port
    String protocol

    @Autowired
    Http5Client client

//    @Autowired(required = false)
//    private Logbook logbook;

    /** https://developers.google.com/recaptcha/docs/verify */
    boolean isReCaptchaValid(String response) {

        Assert.isTrue( !!secretKey , "Secret key for reCaptcha validation service is required. Please define parameter security.recaptcha.secret" )

        //temporarily if recaptcha secret is dev key then return true
    //    if ( secretKey == '6LeIxAcTAAAAAGG-vFI1TnRWxMZNFuojJ4WifJWe' )
     //       return true

        HttpPost httpPost = new HttpPost(ReCaptchaUrl)

        List<NameValuePair> nvps = new ArrayList<>()
        nvps.add(new BasicNameValuePair("secret", secretKey))
        nvps.add(new BasicNameValuePair("response", response))
        httpPost.setEntity(new UrlEncodedFormEntity(nvps))

        HttpClientBuilder b = client.builder()
        if(proxyServer != null && !proxyServer.isEmpty()){
            if(proxyServer.contains(":")) {
                def s = proxyServer.split("\\:")
                b = b.setProxy(new HttpHost(protocol, s[0], s[1].toInteger()))
            }else{
                b = b.setProxy(new HttpHost(protocol, proxyServer))
            }
        }

        CloseableHttpClient httpclient = b.build()
        httpclient.execute(httpPost ,res -> {
            HttpEntity entity = res.getEntity()
            String data = entity != null ? EntityUtils.toString(entity) : null
            Assert.isTrue(res.getCode() == HttpStatus.OK.value(),
                    'Google recaptcha web service failed. Response status: ' + res.getCode() + ' '+ res.getReasonPhrase() + ' data: '+ data)

            Map json = (Map)new JsonSlurper().parseText(data)
            Object success = json.get("success")

            Assert.isTrue(Boolean.parseBoolean(success.toString()),
                    'Google recaptcha web service failed.' + data)

        })

        return true
    }
}

