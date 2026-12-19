package com.gratex.bl.security

import com.gratex.bl.interfaces.TransactionContext
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.utils.LazyRef
import com.gratex.bl.object.MapExt
import org.springframework.beans.BeansException
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.stereotype.Component

@Component
class InsufficientPrivileges implements ApplicationContextAware{

    private static volatile InsufficientPrivileges instance

    LazyRef<UserInfoRepository> userInfoRepo

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        userInfoRepo = new LazyRef<>(UserInfoRepository.class, applicationContext, 'userInfoRepository')
        instance = this
    }

    static Map applyInstance(Map m){
        InsufficientPrivileges p = instance
        if(p == null) return m
        return p.addHints(m)
    }

    Map addHints(Map m){

        if ( userInfoRepo == null)
            return m

        UserInfoRepository userInfoRepository = userInfoRepo.get()

        TransactionContext ctx = userInfoRepository.tctx()

        String userCode = ctx.getCurrentUser()
        if(userCode){
            MapExt user = userInfoRepository.cache().get(userCode)
            List<String> userRoles = userInfoRepository.roles(user)

            m.put('user-roles', userRoles)
        }

        return m
    }

}
