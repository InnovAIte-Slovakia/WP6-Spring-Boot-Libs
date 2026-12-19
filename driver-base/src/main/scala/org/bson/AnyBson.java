package org.bson;

import com.gratex.bl.database.EscapedBson;

public class AnyBson  implements BsonValue, EscapedBson {

    Object any;

    public AnyBson(Object any) {
        this.any = any;
    }

    @Override
    public Object value(){
        return any;
    }

    @Override
    public String toString() {
        return "AnyBson(" + any + ')';
    }
}
