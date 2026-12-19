// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.httpreport.workflow

import com.gratex.bl.dsl.DslAction
import com.gratex.bl.httpreport.batch.HttpReportExecutionBatch
import com.gratex.bl.httpreport.batch.ReportNotify
import com.gratex.bl.httpreport.definition.HttpReport
import com.gratex.bl.interfaces.EntityContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.interfaces.persistence.dms.FileInfo
import com.gratex.bl.interfaces.persistence.dms.FileStorageService
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.MapPathResolver
import groovy.transform.CompileStatic
import org.apache.commons.lang3.exception.ExceptionUtils
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component

import java.nio.charset.Charset
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.function.Consumer
import java.util.function.Predicate

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class HttpReportRequestWorkflow extends WorkflowModel {

    @Autowired
    FileStorageService fileStorageService
    @Autowired
    DmsService dmsService
    Map<String, HttpReport> reports
    @Autowired
    ApplicationContext appCtx
    @Lazy
    @Autowired
    HttpReportExecutionBatch batch

    @Autowired(required = false)
    List<ReportNotify> reportNotify

    Logger logger = LoggerFactory.getLogger(HttpReportRequestWorkflow)

    @Override
    def init() {
        reports = appCtx.getBeansOfType(HttpReport)

        return workflow()
                .name('Http report request workflow')
                .description('Workflow for processing http report requests')
                .start(action()
                        .gatewayExclusive([
                                followUpSent   : action().state('queued')
                                        .predicate('followUpSent', ctx -> {
                                            !report(ctx).reportParameters() || (MapPathResolver.path(ctx.patch, 'followUp') != null)
                                        })
                                        .rule('copyFollowUp',
                                                ctx -> {
                                                    ctx.entity.reportRequestParameters = ctx.entity.map('followUp')?.reportRequestParameters
                                                    ctx.entity.displayRequestParameters = ctx.entity.map('followUp')?.displayRequestParameters
                                                })
                                        .rule('validateParams', ctx -> validateReportParameters(ctx))
                                        .rule('immediateRun', ctx -> {
                                            String code = ctx.entity.string('code')
                                            ctx.transactionContext.putCloseable('httpReportBatchExecutionCallback', () -> {
                                                for (n in reportNotify)
                                                    n.notify((String) code)

                                            })
                                        }),
                                followUpNotSent: action().followUp([
                                        'reportRequestParameters': responseAction(ctx -> {
                                            String category = ctx.entity.string('categorization.category')
                                            String header = category ? category + '/' : ''
                                            header += ctx.entity.string('categorization.report')
                                            return [
                                                    infoForCaller: [
                                                            followUpType: "customFieldsRequired",
                                                            tabHeader   : "Report Request: $header",
                                                            message     : "Provide input parameters for the report",
                                                            customFields: report(ctx).reportParameters()
                                                    ]
                                            ]
                                        })
                                                .state('queued')
                                ])
                        ])
                )
                .actions([
                        delete: action().rule('deleteEntity', ctx -> {
                            //TODO: delete attachments
                            dmsService.purgeEntityFiles((MapExt) ctx.entity)
                            ctx.repository.purge(ctx)
                        })

                ])
                .states([
                        queued    : state()
                                .name('Queued')
                                .actions([
                                        toInProgress: action().internal().state('inProgress'),
                                        process     : processAction()
                                ]),
                        inProgress: state()
                                .name('In Progress')
                                .actions([
                                        process: processAction()
                                ]),
                        processed : state()
                                .name('Processed'),
                        failed    : state()
                                .name('Failed')
                ])

    }

    DslAction processAction() {
        action().internal()
                .gatewayExclusive([
                        altSuccess: action()
                                .predicate('processReport', ctx -> processReport(ctx))
                                .state('processed'),
                        altFailure: action()
                                .state('failed')
                ])

    }

    void checkInputCombinations(HttpReport report, EntityContext ctx) {
        Map reportRequestParameters = MapPathResolver.path(ctx.entity, 'reportRequestParameters') as Map ?: [:]
        Map<String, Predicate<Map>> inputCombinations = report.inputCombinations()
        if (inputCombinations == null)
            return

        for (entry in inputCombinations) {
            if (!entry.value.test(reportRequestParameters))
                ctx.error(entry.key)
        }
    }

    HttpReport report(EntityContext ctx) {
        reports[ctx.entity.string('categorization.report')]
    }

    void validateReportParameters(EntityContext ctx) {
        HttpReport rb = report(ctx)
        Map params = rb.reportParameters()
        Map<String, Object> reportRequestParameters = (Map<String, Object>) MapPathResolver.path(ctx.entity, 'reportRequestParameters') ?: [:]
        for (item in (params.keySet() + reportRequestParameters.keySet())) {
            if (!params.containsKey(item)) {
                ctx.error('Unwanted report request parameter: ' + item)
            }

            Boolean required = MapPathResolver.path(params, item + '.required')
            if (required && !reportRequestParameters.containsKey(item)) {
                ctx.error('Missing required report request parameter: ' + item)
            }

        }
        checkInputCombinations(rb, ctx)

        //custom report validation
        rb.validate(ctx, reportRequestParameters)
        if (reportParametersValidate) {
            ctx.throwIfErrors()
        }

    }

    @Value('${report.parameters.validate:true}')
    private boolean reportParametersValidate

    boolean processReport(EntityContext ctx) {

        boolean failed = false

        MapExt dates = ctx.entity.makeMap('dates')
        if (dates.get('processingStart') == null) {
            dates.processingStart = LocalDateTime.now(ZoneId.of("UTC").normalized())
        }

        Map reportRequestParameters = MapPathResolver.path(ctx.entity, 'reportRequestParameters') as Map ?: [:]

        HttpReport rb = report(ctx)
        String fileName = null
        FileInfo fileInfo
        def requestName = null

        // Try catch because on failure we need to store content to the file generated !
        try {
            ctx.transactionContext.nested(() -> {
                //      outputType = rb.outputType(reportRequestParameters)
                fileName = rb.filename(reportRequestParameters)
                requestName = rb.requestName(reportRequestParameters)

                fileInfo = fileStorageService.write(
                        fileName,
                        rb.outputMediaType(reportRequestParameters),
                        new Consumer<OutputStream>() {
                            @Override
                            void accept(OutputStream outputStream) {
                                rb.process(ctx.entityId.toString(), reportRequestParameters, outputStream)
                            }
                        }
                )
            })

        } catch (Exception e) {
            failed = true
            logger.error("Error during report processing of report ${rb.getClass().getSimpleName()} ${ctx.entity.get('code')}", e)
            fileInfo = storeError(ctx, e, fileName)
        }

        LocalDateTime processingFinish = LocalDateTime.now(ZoneId.of("UTC").normalized())
        LocalDateTime processingStart = dates.dateTime('processingStart')
        dates.processingFinish = processingFinish
        dates.processedOn = appCtx.getBean(TransactionContext).transactionTime
        dates.processingDuration = Duration.between(
                processingStart,
                processingFinish
        )
        // duration in milliseconds

        ctx.entity.makeMap('reportOutput', [
                dms     : dmsService.fromFileInfo(fileInfo),
                fileName: fileName
        ]
        )
        ctx.entity.requestName = requestName

        !failed
    }

    FileInfo storeError(EntityContext ctx, Exception e, String fileName) {
        String errorContent = """
ERROR occurred while executing offline operation

Exception: ${e.toString()}
Message : ${e.getMessage()}
StackTrace:

${ExceptionUtils.getStackTrace(e)}
"""

        FileInfo fileInfo = fileStorageService.write(
                fileName + ".error.txt", 'text/plain',
                new ByteArrayInputStream(errorContent.toString().getBytes(Charset.forName('utf-8')))
        )
        return fileInfo
    }
}
