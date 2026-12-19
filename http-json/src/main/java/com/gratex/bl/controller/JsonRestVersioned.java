package com.gratex.bl.controller;

import com.gratex.bl.generator.Description;
import com.gratex.bl.interfaces.persistence.EntityVersionedRepository;
import com.gratex.bl.interfaces.service.FindOptions;
import com.gratex.bl.service.JsonSchemaEntityService;
import com.mongodb.client.model.Filters;
import groovy.transform.CompileStatic;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;


@CompileStatic
@ResponseBody
public interface JsonRestVersioned<T extends JsonSchemaEntityService> extends JsonRestRead<T> {

    default LocalDate parseLocalDate(java.time.LocalDate input){
        return input;
    }

    @Description( "REST get current value by group id")
    @GetMapping(value = "/current/{groupId}", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object getByGroupIdVersioned(
            @PathVariable(required = false, name = "parentId") String parentId,
            @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "groupId") String groupId) {
        EntityVersionedRepository repo = (EntityVersionedRepository)getService().getRepository();
        LocalDate local = LocalDate.now(getService().tctx().getTimeZone());
        FindOptions options = new FindOptions();
        options.setServerFilter( Filters.and ( Filters.eq( repo.versionGroupIdField(),groupId), repo.validOnFilter(local) ));
        Object result = findRqlOptions( parentId, rootEntityId, options);
        if ( result instanceof List  && ! ((List)result).isEmpty() ) {
            return ((List)result).get(0);
        }
        return result;
    }

    @Description( "REST search by rql query method")
    @GetMapping(value = "/valid/{date}/", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object findRqlVersioned(
            @PathVariable(required = false, name = "parentId") String parentId,
            @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate date) {
        EntityVersionedRepository repo = (EntityVersionedRepository)getService().getRepository();
        LocalDate local = parseLocalDate(date);
        FindOptions options = new FindOptions();
        options.setServerFilter(repo.validOnFilter(local));
        return findRqlOptions( parentId, rootEntityId, options );
    }

    @Description( "REST search by rql query method")
    @GetMapping(value = "/current/", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object findRqlVersionedCurrent(
            @PathVariable(required = false, name = "parentId") String parentId,
            @PathVariable(required = false, name = "rootEntityId") String rootEntityId) {
        EntityVersionedRepository repo = (EntityVersionedRepository)getService().getRepository();
        LocalDate local =LocalDate.now(getService().tctx().getTimeZone());
        FindOptions options = new FindOptions();
        options.setServerFilter(repo.validOnFilter(local));
        return findRqlOptions( parentId, rootEntityId, options );
    }


    @Description( "REST search by rql query method")
    @GetMapping(value = "/valid/{dateFrom}/{dateTo}", produces = MediaType.APPLICATION_JSON_VALUE)
    default Object findRqlVersioned(
            @PathVariable(required = false, name = "parentId") String parentId,
            @PathVariable(required = false, name = "rootEntityId") String rootEntityId,
            @PathVariable(name = "dateFrom") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate dateFrom,
            @PathVariable(name = "dateTo") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate dateTo) {
        EntityVersionedRepository repo = (EntityVersionedRepository)getService().getRepository();
        LocalDate localFrom = parseLocalDate(dateFrom);
        LocalDate localTo = parseLocalDate(dateTo);
        FindOptions options = new FindOptions();
        options.setServerFilter(repo.validOnFilter(localFrom, localTo));
        return findRqlOptions( parentId, rootEntityId, options );
    }

}
