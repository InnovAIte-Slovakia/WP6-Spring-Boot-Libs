package com.gratex.bl.database;

public interface SqlQueryCollection<T> {

    Iterable<T> find(SqlQuery sql);

    Iterable<T> find(SqlQuery sql, Object filter);

    void setMapInfo(IMapInfo mapInfo);

    IMapInfo getMapInfo();

    SqlWhere sqlWhere(Object filter, String prefix, String op);

    void dropCreate();

    Object deleteMany(Object bson, int top);
}
