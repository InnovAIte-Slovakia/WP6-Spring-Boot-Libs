package com.mongodb.client;

import com.gratex.bl.database.SqlQuery;
import com.gratex.bl.database.SqlQueryCollection;
import com.mongodb.MongoNamespace;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.*;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.conversions.Bson;

import java.util.List;

public interface MongoCollection<TDocument> extends SqlConnection, SqlQueryCollection<TDocument> {

    CodecRegistry getCodecRegistry();

    MongoNamespace getNamespace();

    FindIterable<TDocument> find();

    FindIterable<TDocument> find(Bson filter);

    FindIterable<TDocument> find(SqlQuery sql);

    FindIterable<TDocument> find(SqlQuery sql, Object filter);

    AggregateIterable<TDocument> aggregate(List<Bson> pipeline);

    <TResult> DistinctIterable<TResult> distinct(String fieldName, Class<TResult> resultClass);

    <TResult> DistinctIterable<TResult> distinct(String fieldName, Bson filter, Class<TResult> resultClass);

    long countDocuments();

    long countDocuments(Bson filter);


    void insertOne(TDocument document);

    UpdateResult updateMany(Bson filter, Bson update);

    UpdateResult updateMany(Bson filter, Bson update, UpdateOptions options);

    UpdateResult updateOne(Bson filter, Bson update);

    UpdateResult updateOne(Bson filter, Bson update, UpdateOptions options);

    UpdateResult replaceOne(Bson filter, TDocument replacement);

    UpdateResult replaceOne(Bson filter, TDocument replacement, UpdateOptions updateOptions);

    UpdateResult replaceOne(Bson filter, TDocument replacement, ReplaceOptions updateOptions);

    void deleteOne(Bson filter);

    BulkWriteResult bulkWrite(List<WriteModel<TDocument>> requests, BulkWriteOptions options);

    ListIndexesIterable<Document> listIndexes();

    void dropIndex(String indexName);

    void drop();

    void createIndex(Bson p);

    void createIndex(Bson p, IndexOptions o);

    /** ALTER TABLE [this] ADD {name} AS JSON_VALUE(data,'${path}') */
    void createVirtualColumn(String name, String path);

    TDocument findOneAndUpdate(Bson filter, Bson update, FindOneAndUpdateOptions options);

    void insertMany(List<TDocument> documents);

    void renameCollection(MongoNamespace nm, RenameCollectionOptions p);

    DeleteResult deleteMany(Bson bson);

    DeleteResult deleteMany(Bson bson, int top);
}
