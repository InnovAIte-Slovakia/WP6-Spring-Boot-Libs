package com.mongodb.client;

import java.sql.Connection;

public class ClientSession {
    public ClientSession(Connection connection) {
        this.connection = connection;
    }

    public Connection getConnection() {
        return connection;
    }

    Connection connection;

}
