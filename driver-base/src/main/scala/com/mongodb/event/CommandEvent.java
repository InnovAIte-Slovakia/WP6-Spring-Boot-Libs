package com.mongodb.event;

import com.mongodb.connection.ConnectionDescription;

public abstract class CommandEvent {

    public String getCommandName(){
        return "null";
    }

    public ConnectionDescription getConnectionDescription(){
        return new ConnectionDescription();
    }

}
