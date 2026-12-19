package com.gratex.bl.database;

import groovy.lang.Tuple2;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public interface PathInfo {
    PathInfo DEFAULT = new PathInfo(){

        @Override
        public boolean isArray(List<String> paths) {
            return false;
        }

        @Override
        public Type getType(List<String> paths) {
            return Type.Object;
        }

        @Override
        public Type getType(List<String> paths, boolean exception) {
            return Type.Object;
        }

        @Override
        public String getSchema() {
            return null;
        }

        @Override
        public String localized(List<String> paths) {
            return null;
        }

        @Override
        public boolean isSubCollection(List<String> paths) {
            return false;
        }

  /*      @Override
        public boolean isJsonData(List<String> paths) { return true; }
*/
        @Override
        public Tuple2<String,String> getSubCollection(List<String> paths) {
            return null;
        }

        @Override
        public boolean isReference(List<String> paths) {
            return false;
        }

        @Override
        public Tuple2 getReference(List<String> paths) {
            return null;
        }

        @Override
        public String getEntityId() {
            return null;
        }

        @Override
        public PathInfo getModelPathInfo(List<String> paths) {
            return null;
        }

        @Override
        public boolean isDiacriticRemoved(List<String> paths) { return false; }

        @Override
        public List<String> mapColumn(String columnName) {
            return (List<String>) CollectionUtils.arrayToList(StringUtils.split(columnName, "_"));
        }
    };

    enum JsonType {Object, String, Boolean, Number}

    enum Type {
        Object(JsonType.Object),
        String(JsonType.String),
        Boolean(JsonType.Boolean),
        ObjectId(JsonType.String),
        Date(JsonType.String),
        Datetime(JsonType.String),
        DatetimeOffset(JsonType.String),
        Int(JsonType.Number),
        Long(JsonType.Number),
        Decimal(JsonType.Number),
        Currency(JsonType.Number),
        Time(JsonType.String),
        Json(JsonType.Object),
        Duration(JsonType.Number),
        Double(JsonType.Number) ,
        LocalizedString(JsonType.Object),
        Binary(JsonType.String) ;

        final JsonType json;

        Type(JsonType json) {
            this.json = json;
        }

        public JsonType json(){
            return json;
        }
    }

    boolean isArray(List<String> paths);

    String localized(List<String> paths);

 //   boolean isJsonData(List<String> paths);

    boolean isSubCollection (List<String> paths);

    Tuple2<String,String> getSubCollection (List<String> paths);

    boolean isReference(List<String> paths);

    PathInfo getModelPathInfo(List<String> paths);

    Tuple2<String,String> getReference(List<String> paths);

    String getEntityId();

    boolean isDiacriticRemoved(List<String> paths);

    Type getType(List<String> paths);

    Type getType(List<String> paths, boolean exception);

    List<String> mapColumn( String columnName );

    default Map<String,Object> createMap() { return new LinkedHashMap<>(); }

    default void put(Map<String,Object> map, String path, Object value) { map.put(path, value); }

    default Object get(Map<String,Object> map, String path) { return map.get(path); }

    String getSchema();
}
