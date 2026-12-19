package com.gratex.bl.boot.utils;

import com.gratex.bl.database.IsSql;
import org.bson.BsonDocument;

public class Mode {

    public final static boolean isSql = new BsonDocument() instanceof IsSql;

}
