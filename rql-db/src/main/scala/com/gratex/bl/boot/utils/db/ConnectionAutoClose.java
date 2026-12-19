package com.gratex.bl.boot.utils.db;

import java.sql.Connection;

public interface ConnectionAutoClose {

    void register(Connection c);

}
