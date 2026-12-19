package org.bson.json;

public class JsonWriterSettings {

    public JsonWriterSettings(JsonMode m){

    }

    public static JsonWriterSettings builder(){
        return new JsonWriterSettings(null);
    }

    public JsonWriterSettings outputMode(JsonMode m){
        return this;
    }

    public JsonWriterSettings build(){
        return this;
    }

}
