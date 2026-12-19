// Generated/modified by AI Kilo Code 7.8.27-gratex-028, used model litellm/deepseek-v4.1-flash
package com.gratex.bl.techdoc

import com.gratex.bl.controller.JsonBaseRestController
import com.gratex.bl.controller.JsonGenericRestController
import com.gratex.bl.controller.JsonRest
import com.gratex.bl.dsl.DslFunction
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.persistence.EntityRepository
import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.SecurityPrivilegeRoles
import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.interfaces.service.EntityService
import com.gratex.bl.model.EntityModel
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.model.WorkflowModel
import com.gratex.bl.service.JsonSchemaWorkflowService
import com.gratex.bl.utils.Pair
import groovy.json.JsonOutput
import groovy.transform.CompileStatic
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component

import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

@Component
@CompileStatic
class MetadataExportComponent {

    @Autowired
    EnumCacheService enumCacheService

    @Autowired
    UserRoleRepository userRoleRepository

    @Autowired
    ApplicationContext applicationContext

    Map<String, EntityService> entityServices

    @Autowired
    JsonGenericRestController jsonGenericRestController

    Map<String, Collection<String>> getItems(Map params) {

        Map<String, Collection<String>> items = [:]

        Map<String, EntityService> services = applicationContext.getBeansOfType(EntityService.class)
        List<String> modules = (List<String>)params?.modules

        entityServices = services.findAll ( entry -> {
            if ( modules == null )
                return true
            entry.value.modules?.find { modules.contains(it) }
        }).sort(item->item.key).each ( entry -> {
            items.put(entry.value.beanName, entry.value.modules)
        })

        return items
    }

    Set<String> convertTokensToRoles( List<String> tokens, boolean deny, boolean controller, Set<String> intersectRoles ) {
        List<String> allRoles = []
        userRoleRepository.find().forEach ( role -> {
            String code = role.string('code')
            if ( controller || intersectRoles?.contains(code))
                allRoles.add(code)
        })
        Set<String> roles = new HashSet<>()

        TraversableTypedEnumCache<SecurityPrivilege> privilegeCache =
                (TraversableTypedEnumCache<SecurityPrivilege>) enumCacheService.type(SecurityPrivilege)

        for ( token in tokens) {
            if ( token.startsWith('@')) {
                roles.add(token)
                continue
            }
            if (token == SecurityModel.ALLOW_ALL ) {
                if ( deny)
                    return null

                roles.addAll(allRoles)
                break
            } else if (token == SecurityModel.DENY_ALL)
                continue

            SecurityPrivilege privilege = privilegeCache.find(token)

            if ( privilege instanceof SecurityPrivilegeRoles)
                roles.addAll(privilege.roles)

        }

        return roles
    }

    /**
     * Expands tokens declared on a WORKFLOW action or on a workflow property permission to role codes.
     * Only the declared tokens are used - the URL (controller) permissions are never mixed in.
     * 'allowAll' means "not restricted" and returns null, so the 'roles' node is omitted.
     */
    Set<String> workflowTokenRoles( List<String> tokens, boolean deny ) {
        if ( tokens.contains( SecurityModel.ALLOW_ALL ) )
            return null
        return convertTokensToRoles( tokens, deny, false, null )
    }

    /**
     * Copies declared permission tokens (not expanded to roles). Empty operations are skipped;
     * returns null when nothing is declared, so the key is omitted.
     */
    static Map<String, List<String>> copyTokens( Map<String, List<String>> permissions ) {
        if ( permissions == null )
            return null
        Map<String, List<String>> result = new LinkedHashMap<>()
        for ( perm in permissions ) {
            if ( perm.value != null && !perm.value.isEmpty() )
                result.put( perm.key, new ArrayList<String>( perm.value ) )
        }
        return result.isEmpty() ? null : result
    }

    Map<String, Set<String>> createRoles( Map<String, List<String>> permissions) {
        Map<String, Set<String>> roles = [:]

        if ( permissions != null)
            for ( perm in permissions)
                roles.put( perm.key, convertTokensToRoles(perm.value, false, true, null ) )

        if ( roles.containsKey('all')) {
            Set<String> all = (Set<String>)roles.get('all')
            Set<String> read = (Set<String>)roles.get('read')
            if ( read != null)
                read.addAll(all)
            else
                roles.put ('read', all)

            Set<String> delete = (Set<String>)roles.get('delete')
            if ( delete != null)
                delete.addAll(all)
            else
                roles.put ('delete', all)

            Set<String> write = (Set<String>)roles.get('write')
            if ( write != null)
                write.addAll(all)
            else
                roles.put ('write', all)

        }
        return roles
    }

    void generateStructure(OutputStream outputStream, List<String> modules = null) {
        ZipOutputStream zip = new ZipOutputStream(outputStream)
        try {
            Map<String, Collection<String>> items = getItems([modules: modules])
            for (item in items) {
                getContent(item.key, zip)
            }
        } finally {
            zip.close()
            outputStream.close()
        }
    }

    void getContent(String itemId, ZipOutputStream outputStream) {
   //     if(context.params.markdown) {
        EntityService service = entityServices.get(itemId)
        //workflowModel.class.getSimpleName()

        Map <String, JsonRest> restControllers = jsonGenericRestController.restControllers
        Map binding = [:]
        EntityModel entityModel = service.repository.modelBean

        Map<String, Set<String>> controllerRoles = [:]
        for ( entry in restControllers) {
            JsonRest controller = entry.value
            if ( controller instanceof JsonBaseRestController && controller.service.beanName == service.beanName) {

                Map<String, List<String>> permissions = controller.permissions

                controllerRoles = createRoles( permissions )
                binding.controller = [
                        baseUrl : entry.key,
                        // declared URL (controller) permission tokens per operation, e.g. write: ['pm#write']
                        permissions : copyTokens( permissions ),
                        // the same URL permissions expanded to role codes ('all' merged into read/write/delete)
                        roles :  controllerRoles
                ]

                break
            }
        }

        if ( entityModel != null) {
            binding.entityModel = service.repository.modelBean.dslModelItem.saveModel()
            binding.collection = service.repository.collectionName
            binding.modules = service.modules

            if (service instanceof JsonSchemaWorkflowService) {
                Map workflows = [:]
                binding.workflowModels = workflows

                for (workflow in service.workflowModelBeans) {
                    WorkflowModel wfModel = applicationContext.getBean(workflow, WorkflowModel.class)
                    workflows.put(
                            wfModel.beanName,
                            wfModel.dslWorkflow.saveModel()
                    )
                }
            }
        }

        if ( binding ) {

            String json = JsonOutput.prettyPrint(JsonOutput.toJson(cleanRec(binding,[:])))

            String entityName = itemId
            String suffix = 'Service'
            if (entityName.endsWith(suffix))
                entityName = entityName.substring(0,entityName.length() - suffix.length())

            outputStream.putNextEntry(new ZipEntry(entityName + '.json'))
            outputStream.write(json.getBytes())

            outputStream.closeEntry()
            outputStream.flush()
        }

    }

    Object cleanRec(Object x, Map context){
        if(x instanceof Map){
            Map n = new HashMap()
            for(v in x) {
                var z
                var val = v.value

                if (v.key == 'javaRootClass' && val instanceof Class)
                    z = val.name
                else if (v.key == 'repository' && val instanceof EntityRepository) {
                    z = val.beanName
                    String entityName = z
                    String suffix = 'Repository'
                    if (entityName.endsWith(suffix))
                        entityName = entityName.substring(0, entityName.length() - suffix.length())
                    n.put('entity', entityName)
                } else if (val instanceof Pair && val.left() instanceof DslFunction) {
                    String closureName = val.right().class.name
                    z = ((DslFunction) val.left()).saveModel()
                    // closures/lambdas are named Outer$_closure1 / Outer$$Lambda; a plain named class has no '$'
                    int closureMarker = closureName.indexOf('$')
                    z.implementedInClass = closureMarker > 0 ? closureName.substring(0, closureMarker) : closureName
                } else if ( v.key == 'tokens' && val instanceof List) {
                    // workflow property permission: roles come from its own tokens only (no controller roles)
                    Set<String> roles = workflowTokenRoles( (List<String>) val, x.containsKey('deny') )
                    if ( roles)
                        n.put('roles', roles)
                } else { //TODO:
                    if (v.key == 'workflowModels')
                        context.workflow = true
                    else if (v.key == 'allowTokens' && val instanceof List) {
                        // roles that can execute the workflow action, from its own allow tokens only
                        Set<String> actionRoles = workflowTokenRoles( (List<String>) val, false )
                        if ( actionRoles != null )
                            n.put('roles', actionRoles)
                    }

                    z = cleanRec(v.getValue(), context)

                    if (context.workflow && z instanceof Map) {
                        if (val instanceof Map && v.key.toString() in ['items','properties']) {
                            //remove rules copied from repo model
                            for ( key in ['init', 'input', 'save', 'read', 'predicates'])
                                z.remove(key)
                        } else if ( v.key == 'properties') {
                            //remove calculated properties they are not needed in workflow
                            z.removeAll(entry -> ((Map) entry.value).calculated)
                        } else if (v.key == 'workflowModels')
                            context.remove('workflow')

                    }
                    if (v.key == 'allowTokens' && val instanceof List )
                        z = null
                }
                if(z != null)
                    n.put(v.key, z)
            }
            return n.isEmpty() ? null : n
        } else if(x instanceof List){
            List l = new ArrayList()
            for(var v : x){
                var z = cleanRec(v, context)
                if(z != null) l.add(z)
            }
            return l.isEmpty() ? null : l
        }else if(x instanceof String ) {
            return x.isEmpty() ? null : x
        }else{
            return x
        }
    }


}
