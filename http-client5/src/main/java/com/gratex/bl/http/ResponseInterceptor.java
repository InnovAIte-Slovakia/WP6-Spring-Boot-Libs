package com.gratex.bl.http;

import org.apache.hc.core5.http.EntityDetails;
import org.apache.hc.core5.http.HttpException;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.HttpResponseInterceptor;
import org.apache.hc.core5.http.protocol.HttpContext;

import java.io.IOException;

public class ResponseInterceptor implements HttpResponseInterceptor {

    @Override
    public void process(HttpResponse response, EntityDetails entity, HttpContext context) throws HttpException, IOException {
        Object t = context.getAttribute(Http5Client.time);
        if(t instanceof Long){
            long n = System.currentTimeMillis();
            if(n - (Long)t > 1000){
                String uri = (String) context.getAttribute(Http5Client.uri);
                Http5Client.LOGGER.info("long request "+uri+" : "+ (n - (Long)t) );
            }
        }
    }
}
