package com.gratex.bl.httpreport.controller

import com.gratex.bl.generator.Description
import com.gratex.bl.interfaces.service.FindOptions
import com.gratex.bl.interfaces.service.GetOptions
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.util.MapPathResolver
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@CompileStatic
@RestController
@RequestMapping('/report/request')
class HttpReportRequestController {

    //TODO: report immediate execution

    @Autowired
    JsonEntityService httpReportRequestService


    @Description("Returns list of reports assigned to currently logged user")
    @GetMapping(value = '/my-report-request/', produces = MediaType.APPLICATION_JSON_VALUE)
    def myReportRequests() {
        httpReportRequestService.findRqlJson(new FindOptions(
                serverFilter: Filters.eq("_revision.created.user", httpReportRequestService.tctx().currentUser),
                entityUrl: 'report/request'
        )
        )
    }

    @Description("Returns list of report types that user is permitted")
    @GetMapping(value = '/permitted-report-type/', produces = MediaType.APPLICATION_JSON_VALUE)
    def permittedReportTypes() {
        // TODO neviem
    }

    @Description("Returns number of processed report requests of the currenty logged user")
    @GetMapping(value = '/number-of-my-processed-reports', produces = MediaType.APPLICATION_JSON_VALUE)
    def myProcessedReportRequestsCount() {
        def count = httpReportRequestService.repository.find(
                Filters.and(
                        Filters.eq("_revision.created.user", httpReportRequestService.tctx().currentUser),
                        Filters.eq("workflow.state", "processed")
                )
        ).count()
        [count: count]
    }

    @Description("Returns details of particular report request identified by code")
    @GetMapping(value = '/my-report-request/{code}', produces = MediaType.APPLICATION_JSON_VALUE)
    def myReportRequestDetail(@PathVariable(name = "code") String code) {
        def reportRequest = httpReportRequestService.getByEntityId(code, new GetOptions(entityUrl: 'report/request'))
        String user = MapPathResolver.path(reportRequest, '_revision.created.user')
        if (user != httpReportRequestService.tctx().currentUser) {
            throw new RuntimeException("You are not owner of this report")
        }
        reportRequest
    }
}
