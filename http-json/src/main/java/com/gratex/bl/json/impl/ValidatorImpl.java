package com.gratex.bl.json.impl;


public interface ValidatorImpl {

    Object build ( Object json);

    void validate(String sch, Object schema, Object data, boolean input);

}
