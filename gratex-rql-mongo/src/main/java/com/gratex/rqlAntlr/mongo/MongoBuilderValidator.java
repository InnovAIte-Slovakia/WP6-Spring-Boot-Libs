package com.gratex.rqlAntlr.mongo;

import com.gratex.rqlAntlr.Localize;
import com.gratex.rqlAntlr.RqlException;

public class MongoBuilderValidator {

    int chars = -1;
    boolean valid = false;

    public void add(boolean ok, int znaky){
        this.chars = znaky;
        if(ok) valid = true;
    }

    public void validate(){
        if(chars != -1 && !valid){
            throw new RqlException(Localize.localize("rqlRestrictions.search.min.length", "At least " + chars + " chars are required")).httpStatus(400).errorCode("rqlRestrictionError");
        }
    }

}
