package com.mongodb.client.result;

public class DeleteResult {

    final long deletedCount;

    public DeleteResult(long deletedCount) {
        this.deletedCount = deletedCount;
    }

    public long getDeletedCount(){
        return deletedCount;
    }

    private String sql;

    public DeleteResult withSql(String s){
        this.sql = s;
        return this;
    }

    public String getSql() {
        return sql;
    }
}
