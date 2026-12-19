package com.gratex.bl.http;

import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;

public class JsonStringEntity extends StringEntity {

    public JsonStringEntity(String string) {
        super(string, ContentType.APPLICATION_JSON);
    }
}
