package com.mongodb.client.result;

import org.bson.BsonValue;

import java.util.Objects;

public class UpdateResult {

    final Long matchedCount;
    final Long modifiedCount;
    final BsonValue upsertedId;

    public UpdateResult(Long matchedCount, Long modifiedCount, BsonValue upsertedId) {
        this.matchedCount = matchedCount;
        this.modifiedCount = modifiedCount;
        this.upsertedId = upsertedId;
    }

    public static UpdateResult acknowledged(Long matchedCount, Long modifiedCount, BsonValue upsertedId) {
        return new UpdateResult(matchedCount, modifiedCount, upsertedId);
    }

    public long getModifiedCount(){
        return modifiedCount;
    }

    public BsonValue getUpsertedId() {
        return upsertedId;
    }

    public long getMatchedCount() {
        return matchedCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UpdateResult that = (UpdateResult) o;
        return Objects.equals(matchedCount, that.matchedCount) &&
                Objects.equals(modifiedCount, that.modifiedCount) &&
                Objects.equals(upsertedId, that.upsertedId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matchedCount, modifiedCount, upsertedId);
    }

    private String sql;

    public UpdateResult withSql(String s){
        this.sql = s;
        return this;
    }

    public String getSql() {
        return sql;
    }
}
