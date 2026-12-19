package com.mongodb.client;

public class DatabaseStack {

    private static final ThreadLocal<String> currentDatabase = new ThreadLocal<>();

    public static String set(String nm){
        String old = currentDatabase.get();
        currentDatabase.set(nm);
        return old;
    }

    public static String get(){
        return currentDatabase.get();
    }

}
