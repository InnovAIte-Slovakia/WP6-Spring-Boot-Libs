package com.gratex.bl.database;

public interface SqlFindIterable<T extends  SqlFindIterable<T>>{

    T distinct();

    T distinctSelect();

    /** add: WITH (NOLOCK) */
    T noLock();

}
