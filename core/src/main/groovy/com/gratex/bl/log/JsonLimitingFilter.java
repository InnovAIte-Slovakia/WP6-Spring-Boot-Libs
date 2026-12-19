package com.gratex.bl.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import com.fasterxml.jackson.core.JsonGenerator;
import net.logstash.logback.composite.JsonWritingUtils;
import net.logstash.logback.composite.loggingevent.MessageJsonProvider;

import java.io.IOException;

public class JsonLimitingFilter extends MessageJsonProvider {

    protected String formatedMessage(ILoggingEvent event){
        String m = event.getFormattedMessage();
        if(m != null && m.length() > 1000 ){
            m = m.substring(0, 1000);
        }
        return m;
    }

    @Override
    public void writeTo(JsonGenerator generator, ILoggingEvent event) throws IOException {
        JsonWritingUtils.writeStringField(generator, getFieldName(), formatedMessage(event));
    }

}
