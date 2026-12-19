package com.gratex.bl.http;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.HttpRequestInterceptor;
import org.apache.hc.core5.http.HttpResponseInterceptor;
import org.apache.hc.core5.net.URIBuilder;

import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class Http5Session {

    final Http5Client http5Client;

    final String name;

    Properties props;

    public Http5Session(Http5Client http5Client, String name) {
        this.http5Client = http5Client;
        this.name = name;

        props = http5Client.environmentProperties.properties("http."+this.name);
    }

    String prop(String name){
        Object x = props.getProperty("http."+this.name+"."+name);
        return x == null ? null : x.toString();
    }

    public URIBuilder uri(String path){
        URIBuilder b = uri();
        String contextPath = prop("contextPath");
        if(contextPath != null){
            if(contextPath.endsWith("/")) contextPath = contextPath.substring(0, contextPath.length()-1);
            if(path.startsWith("/")) path = path.substring(1);
            b.setPath(contextPath+"/"+path);
        }else{
            b.setPath(path);
        }
        return b;
    }

    public URIBuilder uri(){
        URIBuilder b = URIBuilder.loopbackAddress();
        b.setScheme("https");
        b.setHost( prop("host") );
        String port = prop("port");
        if(port != null) b.setPort( Integer.parseInt(port) );
        return b;
    }

    public JsonStringEntity jsonEntity(Object value){
        try {
            String s = http5Client.mappingJackson2HttpMessageConverter.getObjectMapper().writeValueAsString(value);
            return new JsonStringEntity(s);
        }catch (Exception exc){
            throw new RuntimeException(exc.getMessage(), exc);
        }
    }

    public HttpClientBuilder builder(){
        HttpClientBuilder b = http5Client.builder();

        String timeout = prop("timeout");
        if(timeout != null) {
            long to = Long.parseLong(timeout);

            RequestConfig.Builder requestBuilder = RequestConfig.custom();
            requestBuilder.setConnectionRequestTimeout(to, TimeUnit.MILLISECONDS);
            requestBuilder.setResponseTimeout(to, TimeUnit.MILLISECONDS);
            b.setDefaultRequestConfig(requestBuilder.build());

            ConnectionConfig.Builder connectionConfigBuilder = ConnectionConfig.custom();
            connectionConfigBuilder.setConnectTimeout(to, TimeUnit.MILLISECONDS);
            PoolingHttpClientConnectionManager clientConnectionManager = new PoolingHttpClientConnectionManager();
            clientConnectionManager.setDefaultConnectionConfig(connectionConfigBuilder.build());
            b.setConnectionManager(clientConnectionManager);
        }

        String req = prop("requestInterceptor");
        if(req != null){
            HttpRequestInterceptor i = http5Client.requestInterceptors.get(req);
            if(i == null) throw new RuntimeException("HttpRequestInterceptor "+req+" not found");
            b.addRequestInterceptorFirst(i);
        }

        String res = prop("responseInterceptor");
        if(res != null){
            HttpResponseInterceptor i = http5Client.responseInterceptors.get(res);
            if(i == null) throw new RuntimeException("HttpResponseInterceptor "+req+" not found");
            b.addResponseInterceptorLast(i);
        }


        return b;
    }

}
