package com.gratex.bl.database;

import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.sql.Connection;
import java.util.List;

public interface MapInfo extends IMapInfo {

    /** @return  true ak sa tabulka vytvorila  */
    default boolean createModel(String name, Connection connection){
        return false;
    }

    /** return true ak sa zmenila struktura */
    default boolean updateModel(String name, List<SqlColumnDefinition> cols, Connection connection){
        return false;
    }

    default List<String> primaryKey() { return null; }

    default List<String> getColumnName(List<String> paths) { return paths; }

    default boolean insert(String name, Connection connection, List<Document> data){
        return false;
    }

    default UpdateResult replace(String name, Connection connection, List<Replace> toReplace){
        return null;
    }

    default UpdateResult update(String name, Connection connection, boolean one, List<Update> toUpdate){
        return null;
    }

    /** ak tam pride one true tak DELETE TOP (1) FROM ....
     * inak DELETE FROM ... */
    default DeleteResult delete(String name, Connection connection, boolean one, List<Bson> filter){
        return null;
    }

}
