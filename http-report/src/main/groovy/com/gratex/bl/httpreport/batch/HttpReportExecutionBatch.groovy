package com.gratex.bl.httpreport.batch

import com.gratex.bl.batch.BatchParallelPageProcessor
import com.gratex.bl.interfaces.cron.CronService
import com.gratex.bl.interfaces.persistence.AnyQuery
import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.util.MapPathResolver
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
@CompileStatic
class HttpReportExecutionBatch extends BatchParallelPageProcessor implements InitializingBean, Runnable, ReportNotify {

    @Value('${application.report.engine:event}')
    String engine

    @Autowired
    CronService cronService

    volatile JsonEntityService httpReportRequestService

    @Override
    JsonEntityService getEntityService() {
        JsonEntityService s = httpReportRequestService
        if (s == null) {
            s = applicationContext.getBean('httpReportRequestService', JsonEntityService)
            httpReportRequestService = s
        }
        s
    }

    @Override
    boolean processEntity() {
        return true
    }

    @Override
    void notify(String code) {
        if (!enabled) return

        cronService.runAsync('httpReportExecutionBatch')
    }

    @Autowired
    RegistryService registryService

    @Override
    Integer getNumberOfThreads(Map context) {
        return super.getNumberOfThreads(context) ?: 4
    }

    @Override
    Integer getPageSize(Map context) {
        return 1
    }

    boolean enabled

    @Override
    void afterPropertiesSet() throws Exception {
        if ('batch' == engine) {
            enabled = true
            cronService.add(beanName, '0 0/1 * * * ?', this)
        }
    }

    @Override
    AnyQuery getQuery(Map context) {
        AnyQuery.query(Filters.in('workflow.state', 'queued', 'inProgress'))
                .limit(100) //max 100 reports to execute to avoid out of memory
    }

    @Override
    void handle(Map ctx) {
        if (logger.isDebugEnabled()) logger.debug("Execution of report ${ctx.entityId}")
        def reportRequest = getEntityService().repository.getByEntityId(ctx.entityId as String)

        persistProcessingStart(ctx, reportRequest)
        processReport(ctx)
    }

    def processReport(Map ctx) {
        getEntityService().updatePrimary(ctx.entityId as String, null,
                new UpdateOptions().set('applyAction', 'process') as UpdateOptions)
    }

    void persistProcessingStart(Map ctx, reportRequest) {

        String state = MapPathResolver.path(reportRequest, 'workflow.state')
        if (state == 'queued') {
            def processingStart = getEntityService().tctx().transactionTime
            getEntityService().updatePrimary(
                    ctx.entityId as String,
                    [
                            dates: [
                                    processingStart: processingStart,
                            ]
                    ],
                    new UpdateOptions().set('applyAction', "toInProgress") as UpdateOptions
            )
        }

    }
}
