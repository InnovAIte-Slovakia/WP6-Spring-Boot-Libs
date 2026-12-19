package com.gratex.bl.mongo;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.Map;

public interface EnumPersisterCustomizer {

    MongoDatabase getDatabase();

    String collectionName(String s);

    MongoCollection<Document> getCollection(String s, Map<Object, Object> objectObjectLinkedHashMap);

    Document process(Document document);
}
