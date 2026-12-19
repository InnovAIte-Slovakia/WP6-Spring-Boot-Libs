package com.mongodb.client;

import com.mongodb.MongoClientSettings;
import com.mongodb.MongoDriverInformation;

public class MongoClients {

    public static MongoClient create(){
        return new MongoClient(null, false);
    }

    public static MongoClient create(MongoClientSettings s, MongoDriverInformation i){
        return create();
    }

    public static MongoClient create(MongoClientSettings s){
        return create();
    }

}
