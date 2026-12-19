package com.gratex.bl.security

import com.gratex.bl.exception.FrameworkException
import com.gratex.bl.exception.code.ApplicationExceptions
import com.gratex.bl.exception.code.InfrastructureExceptions
import com.gratex.bl.interfaces.ExecutionContext
import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.cache.EnumCacheService
import com.gratex.bl.interfaces.cache.TraversableTypedEnumCache
import com.gratex.bl.interfaces.security.PermissionService
import com.gratex.bl.interfaces.security.SecurityPrivilege
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.utils.LazyRef
import com.gratex.bl.model.SecurityModel
import com.gratex.bl.object.MapExt
import groovy.transform.CompileStatic
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.beans.BeansException
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Lazy
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component

@Component
@CompileStatic
@Lazy
class CorePermissionService implements PermissionService, ApplicationContextAware{
    private static Logger log = LoggerFactory.getLogger(CorePermissionService.class)

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        enumCacheServ = new LazyRef<>(EnumCacheService.class, applicationContext, true, 'enumCacheService')
        userInfoRepo = new LazyRef<>(UserInfoRepository.class, applicationContext, 'userInfoRepository')
    }

    /*    @Autowired
    ApplicationContext applicationContext*/

    LazyRef<EnumCacheService> enumCacheServ
    LazyRef<UserInfoRepository> userInfoRepo

//    @Lazy
//    @Autowired
    EnumCacheService enumCacheService(){
        enumCacheServ.get()
    }

//    @Lazy
//    @Autowired(required = false)
    UserInfoRepository userInfoRepository(){
        userInfoRepo.get()
    }

/*    @Override
    void afterPropertiesSet() throws Exception {
        enumCacheService = applicationContext.getBean(EnumCacheService.class)
        userInfoRepository = applicationContext.getBean(UserInfoRepository.class)
    }*/

    void assertTenant() {
        UserInfoRepository userInfoRepository = userInfoRepository()
        TransactionContext ctx = userInfoRepository.tctx()
        if ( ctx.tenant == null )
            throw new FrameworkException( ApplicationExceptions.TENANT_REQUIRED )
    }

    @Override
    boolean hasRole(String... roles) {
        UserInfoRepository userInfoRepository = userInfoRepository()
        //default if application does not use users and hence there is no security needed
        if ( userInfoRepository == null)
            return true

        TransactionContext ctx = userInfoRepository.tctx()

        String userCode = ctx.getCurrentUser()

        if ( !userCode)
            return false

        MapExt user = userInfoRepository.cache().get(userCode)
        List<String> userRoles = userInfoRepository.roles(user)
        roles.find ( role-> userRoles.contains(role))

    }

    @Override
    void assertRole(String... roles) {
        if ( !hasRole(roles))
            throw new FrameworkException( ApplicationExceptions.INSUFFICIENT_PRIVILEGES, insufficientPrivileges.addHints(['roles':roles]), null)

    }

    @Override
    void assertPrivilege(String ... tokens) {
        assertPrivilege(tokens.toList())
    }

    @Override
    boolean hasPrivilege(String ... tokens) {
        return hasPrivilege(tokens.toList())
    }

    @Override
    boolean hasPrivilege(Iterable<String> tokens) {
        TransactionContext ctx = userInfoRepository().tctx()
        return hasPrivilege(ctx, tokens)
    }

    @Override
    boolean hasPrivilege(ExecutionContext ctx, Iterable<String> tokens) {
        return hasPrivilege(ctx.transactionContext,tokens)
    }

    @Autowired
    InsufficientPrivileges insufficientPrivileges

    @Override
    void assertPrivilege(Iterable<String> tokens) {
        if ( !hasPrivilege(tokens))
            throw new FrameworkException( ApplicationExceptions.INSUFFICIENT_PRIVILEGES , insufficientPrivileges.addHints(['tokens':tokens]), null)
    }

    protected boolean hasPrivilege(TransactionContext tctx, Iterable<String> tokens ) {
        String userCode = tctx.currentUser

        if (tokens == null ||
                ((tctx.httpContext == null || tctx.noUserMode) && userCode == null)) // if batch mode and user is not set return true
            return true

        UserInfoRepository userInfoRepository = userInfoRepository()
        MapExt user = tctx.getCurrentUserInfo()
                //default if application does not use users and hence there is no security needed
        if ( user == null ) {
            for(String nm in tctx.httpContext.request().headerNames){
                def v = tctx.httpContext.request().getHeader(nm)
                log.error(nm+":"+tctx.getCurrentLogin()+":"+v+"")
            }
            throw new FrameworkException(ApplicationExceptions.CURRENT_USER_MISSING_CACHE, new RuntimeException("login: "+tctx.getCurrentLogin()+" user: "+tctx.getCurrentUser()+" "+ SecurityContextHolder.getContext().authentication))
        }

        List<String> roles = userInfoRepository.roles(user)
        TraversableTypedEnumCache<SecurityPrivilege> privilegeCache =
                (TraversableTypedEnumCache<SecurityPrivilege>) enumCacheService().type(SecurityPrivilege)

        //first evaluate role tokens
        for (token in tokens) {
            if (token == SecurityModel.ALLOW_ALL)
                return true
            else if (token == SecurityModel.DENY_ALL)
                continue

            SecurityPrivilege sp = privilegeCache.find(token)
            if (sp == null)
                throw new FrameworkException(InfrastructureExceptions.PERMISSION_EXECUTION_ERROR,null, token)

            if (sp.test(roles))
                return true
        }

        return false
    }

}

