package com.mongodb.connection;

import com.mongodb.ServerAddress;

public class ClusterSettings {

    public static final class Builder{

        public Builder hosts(java.util.List<ServerAddress> hosts){
            return this;
        }

        public ClusterSettings build(){
            return new ClusterSettings();
        }

        public Builder requiredReplicaSetName(String replicaSetName) {
            return this;
        }

    }

    public static Builder builder(){
        return new Builder();
    }

}
