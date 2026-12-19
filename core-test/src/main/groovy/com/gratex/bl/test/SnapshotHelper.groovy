package com.gratex.bl.test

import com.gratex.bl.test.dialect.DatabaseSchemaDialect
import groovy.io.FileType
import groovy.json.JsonSlurper
import groovy.sql.GroovyRowResult
import groovy.sql.Sql

import java.sql.PreparedStatement
import java.sql.ResultSet

class SnapshotHelper {

    static collectIgnoredCols(String metadata) {
        String directory = new File(System.getProperty('user.dir')).parent
        def metaDir = new File (directory, metadata)
        if (!metaDir.exists() || !metaDir.isDirectory()) {
            throw new IllegalArgumentException("Not a directory: $metaDir")
        }
        def ignored = [:]
        metaDir.eachFile(FileType.FILES) { file ->
            def json = new JsonSlurper().parse(file)
            def ignoredCols = collectIgnoredPropPaths(file.toString())
            def table = json?.collection ?: ""
            if (table != ""){
                ignored[table] = ignoredCols
            }
        }
        return ignored
    }

    static Set<String> collectIgnoredPropPaths(String metaPath) {
        def metaFile  = new File(metaPath)
        assert metaFile.exists() : "Meta file not found: ${metaFile.absolutePath}"
        def metaJson = new JsonSlurper().parse(metaFile)

        Map<String, Object> propsMeta = (metaJson.entityModel?.properties ?: [:]) as Map<String, Object>

        def out = [] as Set

        def walk
        walk = { Map meta, List<String> path ->
            meta.each { k, cfg ->
                String name = String.valueOf(k)
                if (!(cfg instanceof Map)) return

                // If this node is marked to ignore, record its path
                if (!(cfg.resolve ?: false) && !(cfg.entityId ?: false)) {
                    out << (path + name).join('_')
                }

                // Recurse into nested object properties
                if (cfg.properties instanceof Map) {
                    walk(cfg.properties as Map, path + name)
                }

                // Recurse into arrays of objects (items.properties)
                if (cfg.items instanceof Map && (cfg.items.properties instanceof Map)) {
                    walk((cfg.items.properties as Map), path + (name + '[]'))
                }
            }
        }

        walk(propsMeta, [])
        return out
    }

    static Map<String, List<Map>> tableDump(List<GroovyRowResult> tableRows, Sql sql, DatabaseSchemaDialect dialect, String metadata, int fetchSize = 1000) {
        def ignoreCols = metadata ? collectIgnoredCols(metadata) : [:]
        def dump = [:] as Map<String, List<Map>>
        def conn = sql.connection
        boolean originalAutoCommit = conn?.autoCommit
        boolean manageTx = conn && originalAutoCommit
        boolean changedAuto = false

        // For PostgreSQL streaming, autocommit must be false. Only change it if we own the transaction.
        if (manageTx && dialect.requiresNonAutoCommitForStreaming()) {
            conn.autoCommit = false
            changedAuto = true
        }

        try {
            tableRows.each { t ->
                String schema = t.table_schema as String
                String table  = t.table_name as String
                String qualified = dialect.qualify(schema, table)
                String key = qualified

                List<String> pkCols = dialect.getPkCols(sql, schema, table) ?: []
                List<String> cols   = dialect.getColumnNames(sql, schema, table) ?: []

                Set<String> ignored = (ignoreCols[key] ?: ignoreCols[table] ?: []) as Set<String>
                List<String> selectCols = cols.findAll { c -> !ignored.contains(c) }
                if (selectCols.isEmpty()) {
                    // nothing to select; skip
                    return
                }

                String orderBy = pkCols ? " ORDER BY " + pkCols.collect { dialect.quoteIdent(it) }.join(", ") : ""
                String select = "SELECT " + selectCols.collect { dialect.quoteIdent(it) }.join(", ") +
                        " FROM " + qualified + orderBy

                def data = []

                // Use JDBC directly to avoid Groovy Sql recursion.
                PreparedStatement ps = null
                ResultSet rs = null
                try {
                    ps = conn.prepareStatement(select,
                            ResultSet.TYPE_FORWARD_ONLY,
                            ResultSet.CONCUR_READ_ONLY)
                    // Configure streaming/fetch size per dialect
                    dialect.configureStreaming(ps, conn, fetchSize)

                    rs = ps.executeQuery()
                    while (rs.next()) {
                        def m = [:]
                        for (String c : selectCols) {
                            // getObject by column label; normalize for LOBs/timezones/etc.
                            def v = rs.getObject(c)
                            m[c] = dialect.normalizeValue(v)
                        }
                        data << m
                    }
                } finally {
                    try { rs?.close() } catch (Throwable ignore) {}
                    try { ps?.close() } catch (Throwable ignore) {}
                }

                if (!data.isEmpty()) {
                    dump[key] = data
                }
            }

            return dump
        } finally {
            // Restore autoCommit if we changed it, after all statements/resultsets are closed
            if (conn && manageTx && changedAuto) {
                try { conn.rollback() } catch (Throwable ignore) {}
                conn.autoCommit = originalAutoCommit
            }
        }
    }
}