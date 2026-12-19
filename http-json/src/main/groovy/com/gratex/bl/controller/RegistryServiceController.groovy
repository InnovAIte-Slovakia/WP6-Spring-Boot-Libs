// Generated/modified by AI Kilo Code 7.8.1-gratex-019, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.controller

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.persistence.RegistryService
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.rql.QueryBuilder
import groovy.transform.CompileStatic
import org.springframework.beans.BeansException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.http.ResponseEntity
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.*

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeParseException

@Controller
@CompileStatic
@RequestMapping(value = "/fw/registry")
class RegistryServiceController implements ApplicationContextAware{

    ApplicationContext ac

    @Autowired
    RegistryService registryService

    @Autowired
    PermissionService permissionService

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ac = applicationContext
    }


    @ResponseBody
    @GetMapping()
    Object getByName(@RequestParam(value = "name", required = true) String name) throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        List<String> result = new ArrayList<>()
        result.add(name)
        var value = registryService.getString(name)
        result.add(value)
        result.add(valueType(value))
        return result
    }

    @ResponseBody
    @GetMapping('/all')
    Object getAll() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        List<List<String>> result = new ArrayList<>()
        registryService.getAll().forEach(document -> {
            List<String> tmp = new ArrayList<>()
            tmp.add(document['name'].toString())
            tmp.add(document['value'].toString())
            tmp.add(valueType(document['value'].toString()))
            result.add(tmp)
        })
        return result
    }

    @ResponseBody
    @GetMapping('/allRql')
    Object getAllRql() throws Exception {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        List result = new ArrayList<>()
        registryService.getAll().forEach(document -> {
            Map m = [
                    name : document['name'].toString(),
                    value : document['value'].toString(),
                    type : valueType(document['value'].toString())
            ]
            result.add(m)
        })

        def tctx = ac.getBean(TransactionContext)
        def q = new QueryBuilder( tctx.httpContext.rqlRequest() )
        return q.call( b -> result )
    }

    @ResponseBody
    @PutMapping(consumes='text/plain')
    Object updateRegistry(@RequestParam(value = "name", required = true) String name,
                          @RequestBody(required = true) String value) {  //Mapping({name}) @PathVariable String name
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        switch(valueType(value)) {
            case "Long":
                registryService.putLong(name, Long.parseLong(value))
                break
            case "LocalDate":
                registryService.putDate(name, LocalDate.parse(value))
                break
            case "LocalDateTime":
                registryService.putDateTime(name, LocalDateTime.parse(value))
                break
            case "Boolean":
                registryService.putBoolean(name, Boolean.parseBoolean(value))
                break
            case "String":
                registryService.putString(name, value)
                break
            default:
                return ResponseEntity.notFound()
        }
        return ResponseEntity.ok()
    }

    @ResponseBody
    @DeleteMapping()
    Object deleteRegistry(@RequestParam(value = "name", required = true) String name) {
        permissionService.assertPrivilege(SecurityModel.BuiltInTokens.ADMIN.toString())
        registryService.delete(name)
        return ResponseEntity.ok()
    }

    String valueType(String value) {
        if (value == null) {
            return 'Value not found!'
        }
        try {
            if (Long.parseLong(value)) return "Long"
        } catch (NumberFormatException e) {}
        try {
            if (LocalDate.parse(value)) return "LocalDate"
        } catch (DateTimeParseException | IllegalArgumentException e) {}
        try {
            if (LocalDateTime.parse(value)) return "LocalDateTime"
        } catch (DateTimeParseException | IllegalArgumentException e) {}
        try {
            if (value.toLowerCase() == 'true' || value.toLowerCase() == 'false') return "Boolean"
        } catch (Exception e) {}
        return "String"
    }
}