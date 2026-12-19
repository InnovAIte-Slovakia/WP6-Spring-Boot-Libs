package com.gratex.bl.test.dialect

import groovy.transform.CompileStatic

import java.sql.Connection

@CompileStatic
class Dialects {
    static DatabaseSchemaDialect from(Connection conn) {
        def name = conn.metaData.databaseProductName?.toLowerCase()
        if (name?.contains('postgres')) return new PostgresDialect()
        if (name?.contains('mysql')) return new MySqlDialect()
        if (name?.contains('mssql')) return new MssqlDialect()
        throw new IllegalArgumentException("Unsupported DB: $name")
    }
}