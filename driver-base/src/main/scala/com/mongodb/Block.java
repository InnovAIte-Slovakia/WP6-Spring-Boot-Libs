package com.mongodb;

public interface Block<T> {

    void apply(T t);
}