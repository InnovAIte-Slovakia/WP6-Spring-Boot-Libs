package com.gratex.bl.dsl

import groovy.transform.CompileStatic

@CompileStatic
enum DslType {
    String, Int, Long, Object, Array,
    Double, Currency, Decimal,
    Date, Datetime, DatetimeOffset, Time, Duration, Boolean,
    ObjectId, Binary,
    Json,  // Type used only for SQL relational DBs with json support
    Any // Type is not specified, no conversions are applied. Can be used only for internal properties ( like _id )
}
