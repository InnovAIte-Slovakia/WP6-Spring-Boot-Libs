package com.mongodb.connection;

import com.mongodb.ServerAddress;

public class ConnectionDescription {

    public ConnectionId getConnectionId(){
        return new ConnectionId();
    }

    public ServerAddress getServerAddress(){
        return new ServerAddress("null", 1234);
    }

}
