package com.gratex.bl.database;

public interface SqlColumnDefinition {

    String name();
    String type();

    String definition();

    boolean nullable();

    long charLength();

    int numPrecision();
    int numRadixPrecision();

    int datePrecision();


}
