package com.gratex.bl.test.dialect

// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: ignore clause no longer emits empty NOT IN; Patterns filtered in Groovy (TestSnapshot)

import groovy.sql.GroovyRowResult
import groovy.sql.Sql
import groovy.transform.CompileStatic

import java.sql.*
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@CompileStatic
class MySqlDialect implements DatabaseSchemaDialect {
    String id() { 'mysql' }
    String quoteIdent(String s) { '`' + s.replace('','``') + '`' }
    String qualify(String schema, String table) { quoteIdent(schema) + "." + quoteIdent(table) }

    List<GroovyRowResult> getTableRows(Sql sql, String ignore) {
        sql.rows(
        """
            SELECT table_schema, table_name
            FROM information_schema.tables
            WHERE table_type = 'BASE TABLE'
            AND table_schema NOT IN ('mysql','information_schema','performance_schema','sys')
            ${ignore}
            ORDER BY table_schema, table_name
            """.toString())
    }

    List<String> getPkCols(Sql sql, String schema, String table) {
        sql.rows("""
            SELECT kcu.column_name
            FROM information_schema.table_constraints tc
            JOIN information_schema.key_column_usage kcu
            ON tc.constraint_name = kcu.constraint_name
            AND tc.table_schema   = kcu.table_schema
            AND tc.table_name     = kcu.table_name
            WHERE tc.constraint_type = 'PRIMARY KEY'
            AND tc.table_schema = ?
            AND tc.table_name   = ?
            ORDER BY kcu.ordinal_position
            """, [schema, table] as List<Object>).collect { it.column_name as String }
    }

    List<String> getColumns(Sql sql, String schema, String table) {
        sql.rows("""
            SELECT column_name
            FROM information_schema.columns
            WHERE table_schema = ?
            AND table_name   = ?
            ORDER BY ordinal_position
            """, [schema, table] as List<Object>).collect { it.column_name as String }
    }

    String toSqlLiteral(Object v) {
        if (v == null) return "NULL"
        switch (v) {
            case Number:
                return (v instanceof BigDecimal) ? ((BigDecimal)v).toPlainString() : v.toString()
            case Boolean:
                // MySQL accepts TRUE/FALSE, maps to 1/0
                return v ? "TRUE" : "FALSE"
            case Date:
                return "CAST('" + ((Date) v).toLocalDate().toString().replace("'", "''") + "' AS DATE)"
            case Time:
                return "CAST('" + ((Time) v).toLocalTime().toString().replace("'", "''") + "' AS TIME)"
            case Timestamp:
                def s = ((Timestamp) v).toLocalDateTime().toString().replace('T',' ')
                // microseconds preserved if column supports it
                return "CAST('" + s.replace("'", "''") + "' AS DATETIME)"
            case OffsetDateTime:
                def s = ((OffsetDateTime) v).toInstant().toString().replace('T',' ').replace('Z','')
                return "CAST('" + s.replace("'", "''") + "' AS DATETIME)"
            case ZonedDateTime:
                def s = ((ZonedDateTime) v).toInstant().toString().replace('T',' ').replace('Z','')
                return "CAST('" + s.replace("'", "''") + "' AS DATETIME)"
            case Instant:
                def s = DateTimeFormatter.ISO_INSTANT.format((Instant) v).replace('T',' ').replace('Z','')
                return "CAST('" + s.replace("'", "''") + "' AS DATETIME)"
            case UUID:
                return "'" + v.toString().replace("'", "''") + "'"
            case byte[]:
                // MySQL binary literal: 0xDEADBEEF
                return "0x" + ((byte[]) v).collect { String.format("%02x", it) }.join('')
            case Blob:
                def bytes = ((Blob) v).getBytes(1L, (int)((Blob) v).length())
                return "0x" + bytes.collect { String.format("%02x", it) }.join('')
            case CharSequence:
                def s = v.toString().replace("\\", "\\\\").replace("'", "''")
                return "'${s}'"
            default:
                throw new IllegalArgumentException("Unsupported literal type: " + v.getClass().getName())
        }
    }

    void exportSql(Sql sql, File sqlFile, List<GroovyRowResult> tableRows) {
        sqlFile.withWriter('UTF-8') { w ->
            w.println("-- Generated INSERT dump (MySQL)")
            w.println("START TRANSACTION;")

            tableRows.each { t ->
                def schema = t.table_schema as String
                def table = t.table_name as String
                def qualified = quoteIdent(schema) + "." + quoteIdent(table)

                // Quickly skip empty tables
                def hasData = sql.firstRow("SELECT 1 FROM " + qualified + " LIMIT 1") != null
                if (!hasData) return

                List<String> cols = getColumns(sql, schema, table) as List<String>
                def colListSql = cols.collect { quoteIdent(it as String) }.join(", ")

                def pkCols = getPkCols(sql, schema, table)
                def orderBy = pkCols && !pkCols.isEmpty()
                        ? " ORDER BY " + pkCols.collect { quoteIdent(it as String) }.join(", ")
                        : ""

                def selectSql = "SELECT " + colListSql + " FROM " + qualified + orderBy

                // Stream rows to avoid high memory usage
                sql.eachRow(selectSql) { row ->
                    def vals = cols.collect { c -> toSqlLiteral(row[c]) }.join(", ")
                    w.println("INSERT INTO ${qualified} ( ${colListSql} ) VALUES ( ${vals} );")
                }
            w.println()
        }
            w.println("COMMIT;")
        }
    }

    void deleteAllRows(Sql sql, List<GroovyRowResult> tableRows) {
        sql.withTransaction {
            // Temporarily disable FK checks for bulk delete
            sql.execute('SET FOREIGN_KEY_CHECKS = 0')
            try {
                tableRows.each { t ->
                    String schema = t.table_schema as String
                    String table  = t.table_name  as String
                    String qualified = quoteIdent(schema) + "." + quoteIdent(table)
                    sql.execute("DELETE FROM ${qualified}")
                }
            } finally {
                sql.execute('SET FOREIGN_KEY_CHECKS = 1')
            }
        }
    }

    List<String> getColumnNames(Sql sql, String schema, String table) {
        sql.rows("""
            SELECT COLUMN_NAME
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?
            ORDER BY ORDINAL_POSITION
            """, [schema, table] as List<Object>)
                .collect { it.COLUMN_NAME as String }
    }
    void configureStreaming(Statement stmt, Connection conn, int fetchSize) {
        // For modern MySQL drivers with useCursorFetch=true, set a positive fetchSize.
        // For older drivers, streaming often requires Integer.MIN_VALUE.
        try {
            stmt.setFetchSize(fetchSize)
        } catch (Throwable ignore) {
            stmt.setFetchSize(Integer.MIN_VALUE)
        }
    }
    boolean requiresNonAutoCommitForStreaming() { false }

    Object normalizeValue(Object v) { v }

    String getIgnoredClause(List<String> exportIgnore) {
        if (exportIgnore == null || exportIgnore.isEmpty()) return ""
        def escaped = exportIgnore
                .findAll{ it instanceof String}
                .collect { it.replace("'", "''") }
        // Patterns are filtered in Groovy (TestSnapshot), not in SQL
        if (escaped.isEmpty()) return ""
        def ignored = escaped.join("','")
        return "AND table_name NOT IN ('${ignored}')"
    }
}