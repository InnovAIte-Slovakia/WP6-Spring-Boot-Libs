package com.gratex.bl.httpreport.definition

import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory

import java.sql.Connection
import java.sql.PreparedStatement

@CompileStatic
class SqlReportUtils {
    final static Logger logger = LoggerFactory.getLogger(SqlXlsxHttpReport.class)

    static boolean exists(String nm, Connection conn){
        nm = nm.replace('[', '').replace(']', '')
        try(def ps = conn.prepareStatement("SELECT count(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = N'$nm'")
            def rs = ps.executeQuery()){
            rs.next()
            return rs.getInt(1) != 0
        }
    }

    static void setParameters(PreparedStatement ps, List params){
        int i = 1
        for (def p in params) {
            ps.setObject(i, p)
            i++
        }
    }

    static String precomputedReportQuery(String query){
        logger.info('sql: '+query)
        query
    }

}
