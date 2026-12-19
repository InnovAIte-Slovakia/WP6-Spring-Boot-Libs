package com.gratex.bl.security


import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.utils.LazyRef
import groovy.transform.CompileStatic
import org.springframework.beans.BeansException
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Lazy
import org.springframework.security.access.PermissionEvaluator
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Component

@Component
@CompileStatic
@Lazy
class CorePermissionEvaluator implements PermissionEvaluator, ApplicationContextAware{

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        permissionServ = new LazyRef<>(PermissionService.class, applicationContext, true, 'permissionService')
    }

//    @Autowired
//    @Lazy
    LazyRef<PermissionService> permissionServ

//    @Autowired
//    @Lazy
    PermissionService permissionService(){
        permissionServ.get()
    }

    @Override
    boolean hasPermission(Authentication authentication, Object targetDomainObject, Object permission) {
        if (authentication == null || targetDomainObject == null || !(permission instanceof String)){
            return false
        }

        return permissionService().hasPrivilege([targetDomainObject.toString().toLowerCase() + '#' + permission.toString().toLowerCase()])
    }

    @Override
    boolean hasPermission(Authentication authentication, Serializable targetId, String targetType, Object permission) {
        if (authentication == null || targetType == null || !(permission instanceof String)){
            return false
        }

        return permissionService().hasPrivilege([targetType.toString().toLowerCase() + '#' + permission.toString().toLowerCase()])
    }
}

