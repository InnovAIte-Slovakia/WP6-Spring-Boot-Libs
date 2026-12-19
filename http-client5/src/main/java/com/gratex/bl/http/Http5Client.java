package com.gratex.bl.http;

import com.gratex.bl.config.EnvironmentProperties;
import org.apache.hc.client5.http.impl.DefaultConnectionKeepAliveStrategy;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.HttpRequestInterceptor;
import org.apache.hc.core5.http.HttpResponseInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
//import org.zalando.logbook.Logbook;
//import org.zalando.logbook.httpclient5.LogbookHttpRequestInterceptor;
//import org.zalando.logbook.httpclient5.LogbookHttpResponseInterceptor;

import java.util.Map;

@Component
public class Http5Client {
    static final Logger LOGGER = LoggerFactory.getLogger(Http5Client.class);

    public static final String time = "Http5Client-time";
    public static final String uri = "Http5Client-uri";

    private static final PoolingHttpClientConnectionManager clientConnectionManager = new PoolingHttpClientConnectionManager();

    @Autowired
    EnvironmentProperties environmentProperties;
    
    @Autowired
    protected MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter;

    public Http5Session session(String name){
        return new Http5Session(this, name);
    }

    @Autowired(required = false)
    Map<String, HttpRequestInterceptor> requestInterceptors;

    @Autowired(required = false)
    Map<String, HttpResponseInterceptor> responseInterceptors;

//    public HttpClientBuilder builder(){
//        return builder(null);
//    }

    public HttpClientBuilder builder(/*Logbook logbook*/){
        HttpClientBuilder b = HttpClients.custom()
                .addRequestInterceptorFirst(new RequestInterceptor())
                .addResponseInterceptorLast(new ResponseInterceptor())
                .setConnectionManager(clientConnectionManager)
                .setKeepAliveStrategy(DefaultConnectionKeepAliveStrategy.INSTANCE);

//        if(logbook != null){
//            b = b.addRequestInterceptorFirst(new LogbookHttpRequestInterceptor(logbook))
//                 .addResponseInterceptorLast(new LogbookHttpResponseInterceptor());
//        }
        return b;
    }

}
