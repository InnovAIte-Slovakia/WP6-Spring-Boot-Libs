// Generated/modified by AI Kilo Code 7.4.22-gratex-016, used model google/claude-sonnet-5-5
package com.gratex.bl.controller

import com.fasterxml.jackson.core.JsonFactory
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.JsonToken
import com.fasterxml.jackson.core.TreeNode
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.node.TextNode
import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.BulkOptions
import com.gratex.bl.interfaces.service.UpdateOptions
import com.gratex.bl.object.MapExt
import com.gratex.bl.service.JsonSchemaEntityService
import groovy.transform.CompileStatic
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseBody
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse

/**
 * Default REST controller that supports read, crerate and updateJson.
 * Delete is by default not supported in businesses
 * @param <T>
 */
@ResponseBody
@CompileStatic
class JsonBaseEntityRestWriteController<T extends JsonSchemaEntityService> extends JsonEntityRestReadController<T>
        implements JsonRestMultiUpdate<T> {

    JsonBaseEntityRestWriteController(T service) {
        super(service)
    }

    protected CsvTransform lookupCsvTransform(){
        TransactionContext tc= this.service.tctx()
        return new CsvModelTransform(service.getModel(),  tc.getLocale())
    }

    @PostMapping(value = "/multiCsv", consumes = 'text/csv',produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> multiCsv(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request){

        ObjectMapper mapper = new ObjectMapper()

        List res = []

        TransactionContext tc= this.service.tctx()
        tc.bulk(new BulkOptions(), () -> {
            new InputStreamReader(request.getInputStream(), 'UTF-8').withCloseable { reader ->
                CsvTransform csvTransform = lookupCsvTransform() // lookup

                List<JsonNode> nodes = []
                Csv2Json.read(reader, mapper, csvTransform, node ->
                    nodes.add(node)
                )

                preloadEntities(extractEntityIds(nodes))

                for (JsonNode node : nodes) {
                    res += processMulti(parentId, rootEntityId, node, request)
                }
            }


        })

        res
    }
//
//    @GetMapping(value = "/multi/schema-swagger/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
//    default Object schemaSwaggerMultiUpdate(
//            @PathVariable(required=false, name = "parentId") String parentId,
//            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
//            HttpServletRequest req, HttpServletResponse res) {
//        UpdateOptions options = new UpdateOptions()
//        super.initOptions(parentId, rootEntityId, options)
//        return getService().swaggerSchemaMulti(options,req,res)
//    }
//
//    @GetMapping(value = "/multi/schema/post/request", produces =  MediaType.APPLICATION_JSON_VALUE)
//    default Object schemaMultiUpdate(
//            @PathVariable(required=false, name = "parentId") String parentId,
//            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
//            HttpServletRequest req, HttpServletResponse res) {
//        UpdateOptions options = new UpdateOptions()
//        super.initOptions(parentId, rootEntityId, options)
//        return getService().schemaMulti(options,req,res)
//    }

    @PostMapping(value = "/multi", consumes =  MediaType.APPLICATION_JSON_VALUE,produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> multi(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            HttpServletRequest request){

        ObjectMapper mapper = new ObjectMapper()
        JsonParser parser = mapper.getFactory().createParser(request.getInputStream())
        try {
            if (parser.nextToken() != JsonToken.START_ARRAY) {
                throw new IllegalStateException("Expected an array")
            }

            List res = []

            TransactionContext tc= this.service.tctx()
            tc.bulk(new BulkOptions(), ()-> {
                List<JsonNode> nodes = []
                while (parser.nextToken() == JsonToken.START_OBJECT) {
                    nodes.add((JsonNode) mapper.readTree(parser))
                }

                preloadEntities( extractEntityIds(nodes))

                for (JsonNode node : nodes) {
                    res += processMulti(parentId, rootEntityId, node, request)
                }
            })

            res
        }finally {
            parser.close()
        }
    }

    /**
     * Collects identifiers of all existing entities referenced by the multi operations (update, delete).
     */
    protected List<String> extractEntityIds(List<JsonNode> nodes) {
        Set<String> ids = new LinkedHashSet<String>()
        for (JsonNode node : nodes) {
            String op = ((TextNode) node.get('op'))?.textValue()
            if (op == 'update' || op == 'delete') {
                String id = ((TextNode) node.get('id'))?.textValue()
                if (id != null) {
                    ids.add(id)
                }
            }
        }
        return new ArrayList<String>(ids)
    }

    /**
     * Preloads all entities referenced by the multi request in one step, before individual operations are processed.
     * Implementation is to be added.
     */
    protected void preloadEntities( List<String> entityIds) {
        getService().repository
                .findByEntityIds (entityIds).trackChanges(true).forEach(r -> { })

    }

    Object processMulti(String parentId, String rootEntityId, JsonNode node, HttpServletRequest request){
        String op = ((TextNode)node.get('op'))?.textValue()
        if ( op == null)
            throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null, 'missing operation')

        if(op == 'create'){
            if(this instanceof JsonRestCreate){
                JsonRestCreate self = (JsonRestCreate)this
                JsonNode data =  node.get('data')
                if ( data == null) {
                    throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null, 'missing body data in create operation')
                }
                return self.create(parentId, rootEntityId, data, request)
            }else{
                throw new FrameworkException(ApplicationExceptions.METHOD_NOT_ALLOWED, null, null, 'create is unsupported')
            }
        }else if(op == 'update'){
            String id = ((TextNode)node.get('id'))?.textValue()
            if ( id == null) {
                throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null, 'missing identifier in update operation')
            }
            JsonNode data =  node.get('data')
            if ( data == null) {
                throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null, 'missing body data in update operation')
            }
            if(this instanceof JsonRestUpdate){
                if ( this instanceof JsonRestWorkflow) {
                    String action = ((TextNode)node.get('action'))?.textValue()
                    if ( action != null ) {
                        JsonRestWorkflow self = (JsonRestWorkflow)this
                        return self.updateAction(parentId, rootEntityId, id, action , data, request)
                    }
                }
                JsonRestUpdate self = (JsonRestUpdate)this
                return self.update(parentId, rootEntityId, id, data, request)
            }else{
                throw new FrameworkException(ApplicationExceptions.METHOD_NOT_ALLOWED, [ id : id], null, 'update is unsupported')
            }
        }else if(op == 'delete'){
            String id = ((TextNode)node.get('id'))?.textValue()
            if ( id == null) {
                throw new FrameworkException(ApplicationExceptions.INTERNAL_VALIDATION_ERROR, null, null, 'missing identifier in delete operation')
            }
            if(this instanceof JsonRestDelete){
                JsonRestDelete self = (JsonRestDelete)this
                return self.delete(parentId, rootEntityId, id, request)
            }else{
                throw new FrameworkException(ApplicationExceptions.METHOD_NOT_ALLOWED, [ id : id], null, 'delete is unsupported')
            }
        }else{
            throw new FrameworkException(ApplicationExceptions.METHOD_NOT_ALLOWED, [ op : op], null, 'op')
        }
    }
    // www.ndjson.org
    // each line must have only o and d elements on first layer. o - operation, d - data
    // o can have values c u d
    // d containes original data
    @PostMapping(value = "/ndjson", consumes =  "application/x-ndjson",produces =  MediaType.APPLICATION_JSON_VALUE)
    List<?> ndjson(
            @PathVariable(required=false, name = "parentId") String parentId,
            @PathVariable(required=false, name = "rootEntityId") String rootEntityId,
            @RequestBody String dataLines, HttpServletRequest request,HttpServletResponse response){

        //String[] lines=dataLines.split(System.lineSeparator());
        //StringBuffer sbout=new StringBuffer(1024);

        List<Map> out=new ArrayList<>()

        TransactionContext tc= this.service.tctx()
        tc.bulk(new BulkOptions(), () -> {
            List<JsonNode> nodes = []
            dataLines.eachLine {
                ObjectMapper mapper=new ObjectMapper()
                JsonFactory fact=mapper.getFactory()
                JsonParser parser=fact.createParser((String)it)
                nodes.add((JsonNode)(TreeNode)mapper.readTree(parser))
                parser.close()
            }

            preloadEntities( extractEntityIds(nodes))

            for (JsonNode nd : nodes) {
                processMulti( parentId, rootEntityId, nd, request)
                out.add([status:201,location:response.getHeader("location")])
                    //sbout.append("{s:'1'}").append(System.lineSeparator());
            }
        })
        return out
    }
}
