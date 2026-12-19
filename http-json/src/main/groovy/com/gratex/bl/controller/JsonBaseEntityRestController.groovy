package com.gratex.bl.controller


import com.gratex.bl.controller.print.PrintDto
import com.gratex.bl.controller.print.PrintProcess
import com.gratex.bl.interfaces.http.JsonSchemaGenerator
import com.gratex.bl.service.JsonEntityService
import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.ResponseBody

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@ResponseBody
@CompileStatic
class JsonBaseEntityRestController<T extends JsonSchemaEntityService> extends JsonBaseRestController<T> implements JsonRestEntity<T>, PrintProcess {

    JsonBaseEntityRestController(T service) {
        super(service)
    }

    Map doc

    protected findDoc( PrintDto endpoint,  String ... tags){
        if ( doc ) {
            Map docTag = (Map)tags.findResult { String tag -> doc[tag] }
            if ( docTag ) {
                endpoint.description = ((String) docTag.description) ?: endpoint.description
                endpoint.references = docTag.references as String[] ?: endpoint.references
                endpoint.clients = docTag.clients as String[] ?: endpoint.clients

            }
        }
    }

    @Override
    Set<PrintDto> process(Set<PrintDto> endpoints, boolean includeModels) {
        def schemas = [JsonRestCreate.schemaUrl, JsonRestCreate.modelUrl, JsonRestRead.modelUrl, JsonRestRead.schemaUrl]
        def result = endpoints.findAll {PrintDto u -> schemas.every{ String v -> !u.url.endsWith(v) } }
        for(endpoint in result){
            String methodName = endpoint.endpoint.getName()
            switch ( methodName ) {
            case 'findRql':
            case 'getByEntityId':
                endpoint.useSchemaOut(JsonRestRead.schemaUrl)
                boolean isGet = endpoint.url.endsWith('/{entityId}')
                isGet?findDoc( endpoint, 'get', 'read'):
                      findDoc( endpoint, 'find', 'read')
                if ( includeModels ) {
                    endpoint.modelOut = ((JsonEntityService)this.getService()).modelGet
                    endpoint.schemaTypeOut = JsonSchemaGenerator.SchemaType.get
                }
                break
            case 'update':
                endpoint.useSchemaIn(JsonRestCreate.schemaUrl)
                findDoc( endpoint, 'update', 'write')
                if ( includeModels ) {
                    endpoint.modelIn = ((JsonEntityService)this.getService()).modelUpdate
                    endpoint.schemaTypeIn = JsonSchemaGenerator.SchemaType.update
                }
                break
            case  'create':
                endpoint.useSchemaIn(JsonRestCreate.schemaUrl)
                findDoc( endpoint, 'create', 'write')
                if ( includeModels ) {
                    endpoint.modelIn = ((JsonEntityService)this.getService()).modelCreate
                    endpoint.schemaTypeIn = JsonSchemaGenerator.SchemaType.create
                }
                break
            case 'updateAction':
                //TODO: remove all except followUp
                endpoint.useSchemaIn(JsonRestCreate.schemaUrl)
                findDoc( endpoint, 'action', 'write')
                if ( includeModels ) {
                    endpoint.modelIn = ((JsonEntityService)this.getService()).modelUpdate
                    endpoint.schemaTypeIn = JsonSchemaGenerator.SchemaType.update
                }
                break
            case 'multi':
                    endpoint.useSchemaIn(JsonRestCreate.schemaUrl)
                    findDoc( endpoint, 'create', 'write')
                    if ( includeModels ) {
                        endpoint.modelIn = ((JsonEntityService)this.getService()).modelCreate
                        endpoint.schemaTypeIn = JsonSchemaGenerator.SchemaType.create
                    }
                    break
            }
        }
        result
    }
}
