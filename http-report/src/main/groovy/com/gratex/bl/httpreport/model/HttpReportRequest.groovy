package com.gratex.bl.httpreport.model

import com.gratex.bl.dsl.DslProperty
import com.gratex.bl.httpreport.definition.HttpReport
import com.gratex.bl.httpreport.definition.ReportProgress
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.persistence.SequenceService
import com.gratex.bl.interfaces.persistence.dms.DmsService
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.model.CoreEntity
import com.gratex.bl.model.DmsFile
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.EventInterface
import com.gratex.bl.object.MapExt
import com.gratex.bl.util.HostInfoProvider
import com.gratex.bl.workflow.model.WorkflowInterface
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import static com.gratex.bl.dsl.DslFactory.*

@Component
@CompileStatic
class HttpReportRequest extends EntityModel {

    @Autowired
    CoreEntity coreEntity
    @Autowired
    WorkflowInterface workflowInterface
    @Autowired
    DmsFile dmsFile

    @Autowired
    SequenceService sequenceService
    @Autowired
    EventInterface eventInterface
    @Autowired
    EntityRepository httpReportCategoryRepository
    @Autowired
    ApplicationContext appCtx
    Map<String, HttpReport> reports

    @Autowired
    DmsService dmsService

    @Autowired
    UserInfoRepository userInfoRepository

    @Autowired(required = false)
    ReportProgress progress

    @Value('${application.debug.events.local:false}')
    boolean localServerEvents

    @Autowired
    HostInfoProvider hostInfoProvider

    @Override
    def init() {
        reports = appCtx.getBeansOfType(HttpReport)
        from(coreEntity.model, workflowInterface.model, eventInterface.model, object([
                progress : int64().calculated().persistent(false).name('Report progress')
                        .description('Report progress as number of rows processed'),
                categorization         : object([
                        report: string().required().ref(
                                //TODO: make some better localized report type
                                reports.collect { name, report -> [code: name, name: report.name()] }
                        ).name('Report type').description('Report type'),
                        // this data declaration does allow for reports that are under other reports and thus should not exist in and of themselves
                            // however this is not a problem, because this data constraint only enforces that input values are actual reports
                    categories  : array ( string().ref( httpReportCategoryRepository).calculated()
                               .name('Report category').  description('Report category'))

                    ]).required().name('Report categories').  description('Report categories'),
                server : string(),
                dates: object ([
                    processedOn :       dateTime().description( "Transaction date and time when report was processed by system batch process" ),
                    processingStart :    dateTime(). description ("Date and time when report processing by system has been started" ),
                    processingFinish :    dateTime().description ( "Date and time when report processing by system has been finished" ),

                    //TODO: change to duration
                    processingDuration : duration().description ( "Long containing processing duration in milliseconds" )

            ]).name( "Report request related dates"). description ( "Report request related dates"),
                followUp: object([
                        reportRequestParameters: object().additionalProperties(true),
                        displayRequestParameters: object().additionalProperties(true)
                                .name('Display Report parameters').  description('Report parameter display values')
                ]).persistent(false),
                reportRequestParameters: object().additionalProperties(true)
                    .name('Report parameters').  description('Report parameter values'),
                displayRequestParameters: object().additionalProperties(true)
                        .name('Display Report parameters').  description('Report parameter display values'),
                reportOutput: object([
                    dms : dmsFile.model.override( meta -> meta.required()),
                    fileName : string() .required().name('Report filename').description("Filename of the generated report output" )
            ]).name('Report output'). description('Report output data stored in dms'),
            requestName: string().name('Report request name').description('Report request instance display name')
        ]).name("Report request").description("Report request executed asynchronously")
                .readRule( 'reportProgress' , ctx-> {
                    String state = ctx.entity.string('workflow.state')
                    if ( state == 'inProgress') {
                        //ctx.entity.code // report code
                        //lookup in current report progress distributed memory
                        if(progress != null){
                            ctx.entity.progress = progress.progress(ctx.entity.get('code').toString())
                        }else {
                            ctx.entity.progress = -1
                        }
                    }
                })
                .initRule('initEntity', ctx -> {
                    ctx.entity.code = "RR" + String.format("%012d", sequenceService.getNextSequence("HttpReportRequest"))
                    if ( localServerEvents )
                        ctx.entity.server = hostInfoProvider.hostname
                    MapExt categorization = ctx.entity.map('categorization')
                    String reportType = categorization.string('report')
                    HttpReport reportBean = reports.get(reportType)
                    categorization.categories = reportBean.categories()
                }))
                .deleteRule('cleanupFiles', ctx -> {
                    dmsService.purgeEntityFiles( (MapExt) ctx.entity)
                })
                .override('_revision.created.user', {prop -> ((DslProperty) prop).ref(userInfoRepository)})
                .override('_revision.modified.user', {prop -> ((DslProperty) prop).ref(userInfoRepository)})

    }
}
