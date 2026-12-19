package com.gratex.bl.database;

public interface EscapedBson {
    Object value();

    static Object unescape(Object v){
        if(v instanceof EscapedBson){
            return ((EscapedBson) v).value();
        }
        return v;
    }
}
