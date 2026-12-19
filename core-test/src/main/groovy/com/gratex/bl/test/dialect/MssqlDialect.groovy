package com.gratex.bl.test.dialect

// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: ignore clause no longer emits empty NOT IN; Patterns filtered in Groovy (TestSnapshot)

import groovy.sql.GroovyRowResult
import groovy.sql.Sql
import groovy.transform.CompileStatic

import java.sql.*
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@CompileStatic
class MssqlDialect implements DatabaseSchemaDialect {
    String id() { 'mssql' }
    String quoteIdent(String s) {
        if (s == null) return '[]'
        '[' + s.replace(']', ']]') + ']'
    }

    String qualify(String schema, String table) {
        def sch = schema ?: 'dbo'
        quoteIdent(sch) + '.' + quoteIdent(table)
    }

    List<GroovyRowResult> getTableRows(Sql sql, String ignoreClause) {
        sql.rows(("""
        SELECT s.name AS table_schema, t.name AS table_name
        FROM sys.tables t
        INNER JOIN sys.schemas s ON s.schema_id = t.schema_id
        WHERE t.is_ms_shipped = 0
        ${ignoreClause ?: ''}
        ORDER BY s.name, t.name
    """).toString())
    }

    List<String> getPkCols(Sql sql, String schema, String table) {
        sql.rows(("""
        SELECT c.name AS column_name
        FROM sys.tables t
        JOIN sys.schemas s         ON s.schema_id = t.schema_id
        JOIN sys.key_constraints kc ON kc.parent_object_id = t.object_id AND kc.type = 'PK'
        JOIN sys.index_columns ic  ON ic.object_id = t.object_id AND ic.index_id = kc.unique_index_id
        JOIN sys.columns c         ON c.object_id = t.object_id AND c.column_id = ic.column_id
        WHERE s.name = ?
          AND t.name = ?
        ORDER BY ic.key_ordinal
    """).toString(), [schema ?: 'dbo', table] as List<Object>).collect { it.column_name as String }
    }

    List<String> getColumns(Sql sql, String schema, String table) {
        sql.rows(("""
        SELECT column_name
        FROM information_schema.columns
        WHERE table_schema = ?
          AND table_name   = ?
        ORDER BY ordinal_position
    """).toString(), [schema ?: 'dbo', table] as List<Object>).collect { it.column_name as String }
    }

    String toSqlLiteral(Object v) {
        if (v == null) return "NULL"
        switch (v) {
            case Number:
                return (v instanceof BigDecimal) ? ((BigDecimal) v).toPlainString() : v.toString()
            case Boolean:
                return v ? "1" : "0" // BIT
            case Date:
                return "'" + ((Date) v).toLocalDate().toString() + "'" // ISO date
            case Time:
                return "'" + ((Time) v).toLocalTime().toString() + "'" // ISO time
            case Timestamp:
                def ts = ((Timestamp) v).toInstant()
                def s = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSS").withZone(ZoneOffset.UTC).format(ts)
                return "'" + s + "'"
            case OffsetDateTime:
                return "'" + ((OffsetDateTime) v).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME) + "'"
            case ZonedDateTime:
                return "'" + ((ZonedDateTime) v).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME) + "'"
            case Instant:
                def s = OffsetDateTime.ofInstant((Instant) v, ZoneOffset.UTC).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                return "'" + s + "'"
            case UUID:
                return "'" + v.toString().replace("'", "''") + "'" // uniqueidentifier accepts string form
            case byte[]:
                return "0x" + ((byte[]) v).collect { String.format("%02X", it) }.join('')
            case Blob:
                def bytes = ((Blob) v).getBytes(1L, (int)((Blob) v).length())
                return "0x" + bytes.collect { String.format("%02X", it) }.join('')
            case CharSequence:
                def s = v.toString().replace("'", "''")
                return "'" + s + "'"
            default:
                def s = v.toString().replace("'", "''")
                return "'" + s + "'"
        }
    }

    void exportSql(Sql sql, File sqlFile, List<GroovyRowResult> tableRows){
        sqlFile.withWriter('UTF-8') { w ->
            w.println("-- Generated INSERT dump for SQL Server")
            w.println("BEGIN TRANSACTION;")

            tableRows.each { t ->
                def schema = (t.table_schema as String) ?: 'dbo'
                def table  = t.table_name as String
                def qualified = qualify(schema, table)

                def hasData = sql.firstRow("SELECT TOP 1 1 FROM " + qualified) != null
                if (!hasData) return

                List<String> cols = getColumns(sql, schema, table) as List<String>
                def colListSql = cols.collect { quoteIdent(it as String) }.join(", ")

                def pkCols = getPkCols(sql, schema, table)
                def orderBy = pkCols && !pkCols.isEmpty()
                        ? " ORDER BY " + pkCols.collect { quoteIdent(it as String) }.join(", ")
                        : ""

                def selectSql = "SELECT " + colListSql + " FROM " + qualified + orderBy

                sql.eachRow(selectSql) { row ->
                    def vals = cols.collect { c -> toSqlLiteral(row[c]) }.join(", ")
                    w.println("INSERT INTO ${qualified} ( ${colListSql} ) VALUES ( ${vals} );")
            }
            w.println()
            }

            w.println("COMMIT TRANSACTION;")
        }
    }

    void deleteAllRows(Sql sql, List<GroovyRowResult> tableRows){
        sql.withTransaction {
            tableRows.each { t ->
                String schema = (t.table_schema as String) ?: 'dbo'
                String table  = t.table_name  as String
                String qualified = qualify(schema, table)
                sql.execute(("DELETE FROM ${qualified}").toString())
            }
        }
    }

    List<String> getColumnNames(groovy.sql.Sql sql, String schema, String table) {
        sql.rows("""
            SELECT column_name
            FROM all_tab_columns
            WHERE owner = ? AND table_name = ?
            ORDER BY column_id
            """, [schema ?: 'dbo', table] as List<Object>)
        .collect { (it.column_name as String)?.toUpperCase(java.util.Locale.ROOT) }
    }

    void configureStreaming(Statement stmt, Connection conn, int fetchSize) {
        stmt.setFetchSize(fetchSize) // Oracle uses row prefetch under the hood
        // Optional: if using Oracle-specific Connection, you can configure defaultRowPrefetch
    }

    boolean requiresNonAutoCommitForStreaming() { false }

    Object normalizeValue(Object v) {
        if (v instanceof Clob) {
            return v.getSubString(1L, (int) v.length())
        }
        if (v instanceof Blob) {
            def len = (int) v.length()
            def bytes = v.getBytes(1L, len)
            return Base64.encoder.encodeToString(bytes)
        }
        return v
    }

    String getIgnoredClause(List<String> exportIgnore) {
        if (exportIgnore == null || exportIgnore.isEmpty()) return ""
        def escaped = exportIgnore
                .findAll{ it instanceof String}
                .collect { it.replace("'", "''") }
        // Patterns are filtered in Groovy (TestSnapshot), not in SQL
        if (escaped.isEmpty()) return ""
        def ignored = escaped.join("','")
        // Uses alias t from your sys.tables query
        return "AND t.name NOT IN ('${ignored}')"
    }
}