package com.gratex.bl.security

import com.gratex.bl.dsl.DslActivity
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.SecurityPrivilegeCacheProvider
import com.gratex.bl.interfaces.security.SecurityPrivilegeRoles
import com.gratex.bl.interfaces.security.UserRoleRepository
import com.gratex.bl.interfaces.utils.LazyRef
import com.gratex.bl.model.ActivityModel
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.BeansException
import org.springframework.beans.factory.InitializingBean
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.util.Assert

import java.util.function.Consumer

/**
 * default privilege cache provider
 * should be initialized in groovy bean config file with given security model
 */
@CompileStatic
class CoreSecurityPrivilegeCacheProvider implements InitializingBean, SecurityPrivilegeCacheProvider, ApplicationContextAware {
    static final Logger log = LoggerFactory.getLogger(SecurityPrivilegeCacheProvider.class)

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        userRoleRepo = new LazyRef<>(UserRoleRepository.class, applicationContext, true, 'userRoleRepository')
    }

    @Autowired
    EnumCacheService enumCacheService

    LazyRef<UserRoleRepository> userRoleRepo

//    @Autowired
//    @Lazy
    UserRoleRepository userRoleRepository(){
        userRoleRepo.get()
    }

    @Autowired
    ActivityModel activityModel

    CoreSecurityPrivilegeCacheProvider() {
    }

    @Override
    String getName() {
        return SecurityPrivilege.class.simpleName
    }

/*    @Override
    boolean securityFilter(SecurityPrivilege entity) {
        return true
    }*/

    @Override
    String getTag(SecurityPrivilege entity) {
        return entity.token
    }

    void applyActivities ( String role ,
                                     Map<String, SecurityPrivilegeRoles> rolePrivileges,
                                     Map<String,DslActivity> activities,
                                     List<String> list ) {
        list?.each (  act -> {
                DslActivity activity = activities.get(act)
                Assert.notNull( activity, "Security activity: ${act} invalid reference" )
                activity.tokens?.each { String token ->
                    SecurityPrivilegeRoles sp = rolePrivileges.get ( token)
                    if ( sp == null ) {
                        sp = new SecurityPrivilegeRoles (token, [])
                        rolePrivileges.put ( token , sp )
                    }
                    sp.roles.add(role)
                }
                applyActivities(role, rolePrivileges, activities, activity.activities)
        })

    }


    @Override
    void forEach(Consumer<? super SecurityPrivilege> block) {
        Map<String,DslActivity> activities = [:]
        Map<String, SecurityPrivilegeRoles> rolePrivileges = [:]
        for ( DslActivity activity in activityModel.dslActivities.activities ){
                Assert.isNull ( activities.put(activity.code, activity) , "Duplicate activity code : ${activity.code}" )
        }

        //initial load of all tokens as unassigned to role, allows to create unassigned tokens in development time
        for ( DslActivity map in activities.values()){
            Set<String> roles = new HashSet<>()
            if ( map.roles) {
                map.roles.each { String role ->
                    if ( userRoleRepository().getByEntityId(role) == null )
                        // must be warning due to possible role data reload
                        log.warn( "Unknown role $role in activity ${map.code}")
                    else
                        roles.add(role)
                }
            }
            map.tokens?.each { String token ->
                SecurityPrivilegeRoles existing = rolePrivileges.get(token)
                if ( existing == null ) {
                    SecurityPrivilegeRoles privilegeRoles = new SecurityPrivilegeRoles(token, roles)
                    rolePrivileges.put(token, privilegeRoles)
                } else
                    existing.roles.addAll(roles)

            }
        }

        UserRoleRepository userRoleRepository = userRoleRepository()

        userRoleRepository.find().forEach ( role -> {
            List<String> acts = userRoleRepository.activities(role)
            if ( acts != null)
                applyActivities(userRoleRepository.entityId(role).toString(),rolePrivileges, activities, acts)
        })

        for ( role in rolePrivileges.values()) {
            block.accept(role)
        }

    }

    @Override
    boolean loadAfterRelease() {
        return false
    }

    @Override
    boolean transactionContextLookup() {
        return false
    }

    @Override
    void afterPropertiesSet() throws Exception {
        enumCacheService.register(this)
    }
}
