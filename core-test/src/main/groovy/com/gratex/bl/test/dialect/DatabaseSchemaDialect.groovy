package com.gratex.bl.test.dialect

import groovy.sql.GroovyRowResult
import groovy.sql.Sql
import groovy.transform.CompileStatic

import java.sql.Connection
import java.sql.Statement

@CompileStatic
interface DatabaseSchemaDialect {
    String id()                             // e.g., "postgres", "mysql", "oracle"
    String quoteIdent(String ident)         // identifier quoting
    String qualify(String schema, String table)  // schema.table qualified name
    List<GroovyRowResult> getTableRows(Sql sql, String ignoreClauseS)
    List<String> getPkCols(Sql sql, String schema, String table)
    List<String> getColumns(Sql sql, String schema, String table)
    String toSqlLiteral(Object v)           // best-effort portable literal
    void exportSql(Sql sql, File sqlFile, List<GroovyRowResult> tableRows)
    void deleteAllRows(Sql sql, List<GroovyRowResult> tableRows)
    List<String> getColumnNames(Sql sql, String schema, String table)
    void configureStreaming(Statement stmt, Connection conn, int fetchSize)
    boolean requiresNonAutoCommitForStreaming()
    Object normalizeValue(Object v)
    getIgnoredClause(List<String> exportIgnore)
}