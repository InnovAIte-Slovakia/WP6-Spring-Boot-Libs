package com.gratex.bl.database;

import java.sql.Connection;
import java.sql.SQLException;

public interface ModelCollection<T> {

    T getCollection(String collectionName, IMapInfo pi);

     void createCollection(String p, IMapInfo mi);

     String getSchema();

     void clear();

    Connection session() throws SQLException;
}
