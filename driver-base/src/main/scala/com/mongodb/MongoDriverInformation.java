package com.mongodb;

public class MongoDriverInformation {

    public static class Builder{

        public Builder driverName(String nm){
            return this;
        }

        public MongoDriverInformation build(){
            return new MongoDriverInformation();
        }

    }

    public static Builder builder(){
        return new Builder();
    }

    public static Builder builder(MongoDriverInformation i){
        return new Builder();
    }

}
