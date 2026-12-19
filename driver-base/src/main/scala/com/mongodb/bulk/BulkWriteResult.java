package com.mongodb.bulk;

public class BulkWriteResult {

    int insertedCount;
    int matchedCount;

    public BulkWriteResult(int insertedCount, int matchedCount) {
        this.insertedCount = insertedCount;
        this.matchedCount = matchedCount;
    }

    public int getInsertedCount(){
        return insertedCount;
    }

    public int getMatchedCount(){
        return matchedCount;
    }

}
