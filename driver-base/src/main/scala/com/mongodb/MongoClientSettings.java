package com.mongodb;

import com.mongodb.connection.ClusterSettings;
import com.mongodb.event.CommandListener;
import org.bson.UuidRepresentation;
import org.bson.codecs.configuration.CodecRegistry;

/** see org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration */
public class MongoClientSettings {

    public static final class Builder{
        public  MongoClientSettings build(){
            return new MongoClientSettings();
        }

        public Builder uuidRepresentation(UuidRepresentation representation){
            return this;
        }

        public Builder applyConnectionString(ConnectionString string){
            return this;
        }

        public Builder applyToClusterSettings(Block<ClusterSettings.Builder> block){
            return new Builder();
        }

        public Builder credential(MongoCredential c){
            return this;
        }

        public Builder addCommandListener(CommandListener c){
            return this;
        }

        public Builder codecRegistry(CodecRegistry codecRegistry) { return this; }

    }

    public static Builder builder(MongoClientSettings s){
        return new Builder();
    }

    public static Builder builder(){
        return new Builder();
    }

    public static CodecRegistry getDefaultCodecRegistry() { return new CodecRegistry(); }

}
