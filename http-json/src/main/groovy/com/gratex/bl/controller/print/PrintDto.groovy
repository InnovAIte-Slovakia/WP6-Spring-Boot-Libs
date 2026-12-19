package com.gratex.bl.controller.print

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.gratex.bl.dsl.DslObject
import com.gratex.bl.interfaces.http.JsonSchemaGenerator

//import com.gratex.bl.generator.JsonSchemaGenerator

import groovy.transform.CompileStatic
import groovy.transform.EqualsAndHashCode
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springframework.web.bind.annotation.RequestMethod

import java.lang.reflect.Method

@CompileStatic
@EqualsAndHashCode(includes = ['endpoint','method','url'])
class PrintDto {
    @JsonIgnore
    Method endpoint

    @JsonProperty
    RequestMethod method

    @JsonProperty
    String url

    @JsonProperty
    String[] clients

    @JsonProperty
    String[] produces

    @JsonProperty
    String[] consumes

    @JsonProperty
    String description

    @JsonProperty
    String[] references

    @JsonProperty
    String schemaIn

    @JsonProperty
    String schemaOut

    @JsonIgnore
    DslObject modelIn

    @JsonIgnore
    DslObject modelOut

    @JsonProperty
    String modelInUrl

    @JsonProperty
    String modelOutUrl

    @JsonProperty
    JsonSchemaGenerator.SchemaType schemaTypeIn

    @JsonProperty
    JsonSchemaGenerator.SchemaType schemaTypeOut

    @JsonProperty
    ApiResponse[] responses

    @JsonProperty
    Operation apiOperation

    @JsonProperty
    String rqlSummary

    @JsonProperty
    String rqlDescription

    @JsonProperty
    String rqlResponse200mediaType

/*
    PrintDto(Method endpoint,
             RequestMethod method,
             String url,
             String[] produces,
             String[] consumes,
             String description,
             String[] references,
             String[] clients
    ) {
        this.url = url
        this.endpoint = endpoint
        this.method = method
        this.produces = produces
        this.consumes = consumes
        this.description = description
        this.references = references
        this.clients = clients
    }
*/

    PrintDto clone() {
        return new PrintDto(
                endpoint:endpoint,
                method:method,
                url:url,
                produces:produces,
                consumes:consumes,
                description: description,
                references: references,
                clients: clients,
                schemaIn:schemaIn,
                schemaOut:schemaOut,
                schemaTypeIn:schemaTypeIn,
                schemaTypeOut:schemaTypeOut,
                modelIn:modelIn,
                modelOut:modelOut,
                responses:responses
        )
    }


    def useSchemaIn(String u){
        schemaIn = toUrl(u)
    }

    def useSchemaOut(String u){
        schemaOut = toUrl(u)
    }

    def useModelIn(String u){
        modelInUrl = toUrl(u).replace("/schema/", "/model/")
    }

    def useModelOut(String u){
        modelOutUrl = toUrl(u).replace("/schema/", "/model/")
    }

    private String toUrl(String u){
        if(url.endsWith('/') && u.startsWith('/'))
            u = u.substring(1)
        if(!url.endsWith('/') && !u.startsWith('/'))
            u = '/'+u
        return url+u
    }

}
