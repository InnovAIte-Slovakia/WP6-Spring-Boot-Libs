package com.gratex.bl.mongo;

import com.gratex.bl.object.MapExt;

import java.util.Map;

public interface PersistenceListener {

    void onInsert(MapExt entity);

    void onUpdate(MapExt entity, Map dbDiff);

    void onDelete(MapExt entity);

}
