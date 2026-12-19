package com.gratex.bl.httpreport.definition

import com.gratex.bl.interfaces.persistence.RegistryService
import groovy.transform.CompileStatic
import org.springframework.beans.BeansException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Lazy

import java.sql.Connection
import java.sql.PreparedStatement
import java.time.LocalDate

@CompileStatic
abstract class SqlPrecomputedReport implements PrecomputedReport, ApplicationContextAware{

    @Autowired(required = false)
    RegistryService registryService

    abstract void doPrecompute(LocalDate posting, LocalDate from, LocalDate to)

    ApplicationContext ac

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ac = applicationContext
    }

    void handleError(LocalDate from, LocalDate to, Throwable ex){
        if(reportQueryLogger != null){
            reportQueryLogger.precomputedReportQuery(this.getClass(), ex.getMessage())
        }else {
            def eh = ac.getBean(PrecomputedReportErrorHandler)
            eh.writeError(from , to, ex)
        }
    }

    @Override
    void precompute(LocalDate postingMonth, LocalDate from, LocalDate to) {
        def nm = getClass().simpleName
        def d = registryService.getDate('rei.report.dwh.'+nm+'.processedBy')

        registryService.putDate('rei.report.dwh.'+nm+'.processedBy', from.minusMonths(1))
        try {
            doPrecompute(postingMonth, from, to)
        }catch (Exception exc){
            handleError(from, to, exc)
            throw exc
        }

        if(d == null) d = to
        registryService.putDate('rei.report.dwh.'+nm+'.processedBy', d > to ? d : to)
    }

    boolean exists(String nm, Connection conn, boolean exc){
        def e = SqlReportUtils.exists(nm, conn)
        if(exc && !e){
            throw new RuntimeException(nm+' does not exist' )
        }
        e
    }

    void setParameters(PreparedStatement ps, List params){
        SqlReportUtils.setParameters(ps, params)
    }

    @Lazy @Autowired(required = false)
    ReportQueryLogger reportQueryLogger

    String precomputedReportQuery(String query){
        if(reportQueryLogger != null){
            reportQueryLogger.precomputedReportQuery(this.getClass(), query)
        }
        SqlReportUtils.precomputedReportQuery(query)
    }

}
