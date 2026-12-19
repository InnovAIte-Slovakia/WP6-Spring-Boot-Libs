package com.gratex.bl.util;

import com.gratex.bl.database.PathInfo;
import com.gratex.bl.dsl.DslObject;
import com.gratex.bl.dsl.DslProperty;
import com.gratex.bl.object.MapExt;
import groovy.lang.Tuple2;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ImportPathInfo implements PathInfo {
    final Map<String, DslProperty> importProps;
    final Map<String, String> pathMapping;
    final DslObject model;

    public ImportPathInfo(DslObject model ) {
        this.model = model;
        this.importProps = model.findProperties(prop->prop.getImportName() != null);
        pathMapping = new LinkedHashMap<>();
        for (Map.Entry<String, DslProperty> entry : importProps.entrySet() ) {
            pathMapping.put( entry.getValue().getImportName(), entry.getKey() );
        }

    }

    @Override
    public Type getType(List<String> paths, boolean exception) {
        return getType(paths);
    }
    
    /*
    @Override
    public boolean isJsonData(List<String> paths) { return true; }
*/

    @Override
    public boolean isArray(List<String> paths) {
        return false;
    }

    @Override
    public String localized(List<String> paths) {
        return null;
    }

    @Override
    public Tuple2<String, String> getSubCollection(List<String> paths) {
        return null;
    }

    @Override
    public boolean isSubCollection(List<String> paths) {
        return false;
    }

    @Override
    public boolean isReference(List<String> paths) {
        return false;
    }

    @Override
    public PathInfo getModelPathInfo(List<String> paths) {
        return null;
    }

    @Override
    public Tuple2<String,String> getReference(List<String> paths) {
        return null;
    }

    @Override
    public String getEntityId() {
        return null;
    }

    @Override
    public Type getType(List<String> paths) {
        String path = paths.get(0);
        String nativePath = pathMapping.get(path);
        if ( nativePath == null )
            return null;
        DslProperty prop = importProps.get(nativePath);
        return Type.valueOf( prop.getType().toString());
    }

    @Override
    public String getSchema() {
        //TODO: database schema
        return null;
    }

    @Override
    public List<String> mapColumn( String columnName ){
        String appCol = columnName;
        if ( model.getColumnMap() != null ) {
            String mapCol = model.getColumnMap().get(columnName);
            if ( mapCol != null )
                appCol = mapCol;
        }

        return StringUtils.split(appCol, "_");
    }

    public Map<String,Object> createMap() {
        return new MapExt(model);
    }

    public void put(Map<String,Object> map, String path, Object value) {
        if ( value == null )
            return;

        String nativePath = pathMapping.get(path);
        if ( nativePath == null )
            return;

        MapExt mapExt = (MapExt)map;
        mapExt.preparePath(nativePath, item->
                item.right().put(item.left(),value));
    }

    public Object get(Map<String,Object> map, String path) {
        String nativePath = pathMapping.get(path);
        if ( nativePath == null )
            return null;
        return map.get(nativePath);
    }

    @Override
    public boolean isDiacriticRemoved(List<String> paths) {
        return false;
    }
}
