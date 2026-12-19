package com.gratex.bl.object;

import com.gratex.bl.dsl.DslModelItem;

public interface ObjectExt {

    DslModelItem getModel();

    default MapExt object() {
        return (MapExt) this;
    }

    default <T extends MapExt> ListExt<T> array() {
        return (ListExt<T>) this;
    }
}
