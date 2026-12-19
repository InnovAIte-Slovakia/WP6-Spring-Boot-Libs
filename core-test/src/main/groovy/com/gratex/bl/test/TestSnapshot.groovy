package com.gratex.bl.test

import com.gratex.bl.test.dialect.DatabaseSchemaDialect
import com.gratex.bl.test.dialect.Dialects
import groovy.json.JsonOutput
import groovy.sql.GroovyRowResult
import groovy.sql.Sql
import groovy.transform.CompileStatic
import io.restassured.response.Response

import java.util.Locale
import java.util.regex.Pattern

// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
// Modified by AI Kilo Code 7.8.1-gratex-019, used model deepseek-v4.1-flash: apply exportIgnore (String + Pattern) to load path too
// Modified by AI Kilo Code 7.4.22-gratex-016, used model gti-litellm/deepseek-v4.1-flash: match ignored table names exactly (schema dropped) so "security.user" no longer hides "sla.security.user" on load
@CompileStatic
class TestSnapshot {
    static Sql sql
    private static List exportIgnore
    private static Set<String> ignoredTables
    static List<GroovyRowResult> tableRows
    static DatabaseSchemaDialect dialect
    static String metadata

    private static void init() {
        if ( sql == null ) {
            sql = TestContext.getSql()
            exportIgnore = TestContext.getExportIgnore() ?: []
            dialect = Dialects.from(sql.connection)
            String ignoredClause = dialect.getIgnoredClause(exportIgnore)
            ignoredTables = new LinkedHashSet<String>()
            // String entries are already removed by the SQL clause; keep their names for the load skip
            exportIgnore.each { Object item ->
                if (item instanceof CharSequence) ignoredTables.add(item.toString())
            }
            tableRows = new ArrayList<GroovyRowResult>()
            dialect.getTableRows(sql, ignoredClause).each { GroovyRowResult row ->
                String tableName = row.table_name as String
                // Patterns are compared against the plain table name only (no DB specifics)
                if (matchesPattern(tableName)) {
                    ignoredTables.add(tableName)
                } else {
                    tableRows.add(row)
                }
            }
            metadata = TestContext.getMetadata()
        }
    }

    private static boolean matchesPattern(String tableName) {
        for (Object item : exportIgnore) {
            if (item instanceof Pattern && ((Pattern) item).matcher(tableName).matches()) {
                return true
            }
        }
        return false
    }

    static exportSql(File sqlFile) {
        if (isMigrationActive()) return

        init()
        sqlFile.createParentDirectories()
        sqlFile.createNewFile()

        dialect.exportSql(sql, sqlFile, tableRows)
    }

    static exportJson(File filePath) {
        if (isMigrationActive()) return

        init()
        filePath.createParentDirectories()
        filePath.createNewFile()
        def dump = SnapshotHelper.tableDump(tableRows, sql, dialect, metadata)
        def json = JsonOutput.prettyPrint(JsonOutput.toJson([dump: dump]))
        filePath.write(json, 'UTF-8')
    }

    private static Boolean migrationActive

    static reloadTables(File ... files) {
        if (isMigrationActive()) return

        init()
        deleteData()
        sql.connection.autoCommit = true
        for ( file in files)
            runSqlScript(file)
    }

    static boolean isMigrationActive() {
        if (migrationActive != null)
            return migrationActive

        migrationActive = false

        List<String> apps = TestContext.getApps()
        if (apps.isEmpty())
            return false
        Response response = TestHttp.get('/fw/registry/?name=migration')
        if (response.statusCode == 200) {
            List body = response.body().as(List)
            migrationActive = body.size() >= 2 && body[1].toString() == '1'
        }

        return migrationActive
    }

    static deleteData() {
        dialect.deleteAllRows(sql, tableRows)
    }

    static runSqlScript(File file) {
        String text = file.getText('UTF-8')

        // Remove only full-line -- comments; keep content otherwise
        def cleaned = new StringBuilder()
        text.eachLine { line ->
            def t = line.trim()
            if (!t.startsWith('--')) cleaned.append(line).append('\n')
        }

        // Split on semicolons not inside single quotes
        def statements = []
        def buf = new StringBuilder()
        boolean inString = false
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i)
            if (c == '\'') {
                // handle escaped single quote ''
                if (i + 1 < cleaned.length() && cleaned.charAt(i + 1) == '\'') {
                    buf.append("''")
                    i++
                    continue
                } else {
                    inString = !inString
                    buf.append(c)
                    continue
                }
            }
            if (c == ';' && !inString) {
                def stmt = buf.toString().trim()
                if (stmt) statements << stmt
                buf.setLength(0)
            } else {
                buf.append(c)
            }
        }
        def tail = buf.toString().trim()
        if (tail) statements << tail

        statements.each { stmt ->
            String statement = stmt.toString()
            if (targetsIgnoredTable(statement)) {
                return
            }
            sql.execute(statement)
        }
    }

    /**
     * The dump is generated by this class, so every DML statement names its table in the
     * prefix before the first '(' (the column list / values). The schema prefix is dropped
     * and the remaining plain table name is compared exactly, so a shorter ignore entry
     * (e.g. "security.user") cannot accidentally match a longer table name
     * ("sla.security.user") that merely contains it.
     */
    private static boolean targetsIgnoredTable(String statement) {
        if (ignoredTables == null || ignoredTables.isEmpty()) {
            return false
        }
        int cut = statement.indexOf('(')
        String head = cut >= 0 ? statement.substring(0, cut) : statement
        String tableName = extractTableName(head)
        return tableName != null && ignoredTables.contains(tableName)
    }

    /**
     * Extracts the plain table name from an INSERT statement head, dropping the schema
     * prefix and any identifier quoting used by the supported dialects. The table name
     * itself may contain dots (e.g. "gratex.pm.taskCategory"), so only the first dot is
     * treated as the schema separator.
     */
    private static String extractTableName(String head) {
        String normalized = head
                .replace('"', '')
                .replace('`', '')
                .replace('[', '')
                .replace(']', '')
                .trim()
        int into = normalized.toUpperCase(Locale.ROOT).indexOf('INTO')
        if (into < 0) {
            return null
        }
        String qualified = normalized.substring(into + 4).trim()
        int end = 0
        while (end < qualified.length() && !Character.isWhitespace(qualified.charAt(end))) {
            end++
        }
        qualified = qualified.substring(0, end)
        int dot = qualified.indexOf('.')
        return dot >= 0 ? qualified.substring(dot + 1) : qualified
    }
}