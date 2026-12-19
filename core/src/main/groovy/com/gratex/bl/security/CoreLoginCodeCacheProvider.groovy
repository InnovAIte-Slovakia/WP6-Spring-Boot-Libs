package com.gratex.bl.security

import com.gratex.bl.interfaces.security.LoginCode
import com.gratex.bl.interfaces.security.LoginCodeCacheProvider
import com.gratex.bl.interfaces.security.UserInfoRepository
import com.gratex.bl.interfaces.utils.LazyRef
import com.mongodb.client.model.Filters
import groovy.transform.CompileStatic
import org.springframework.beans.BeansException
import org.springframework.context.ApplicationContext
import org.springframework.context.ApplicationContextAware
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Component
import org.springframework.util.Assert

@Component
@CompileStatic
@Lazy
class CoreLoginCodeCacheProvider implements LoginCodeCacheProvider, ApplicationContextAware{

    @Override
    void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        repo = new LazyRef<>(UserInfoRepository.class, applicationContext, 'userInfoRepository')
    }

    LazyRef<UserInfoRepository> repo = null

//    @Lazy
//    @Autowired(required = false)
    UserInfoRepository userInfoRepository(){
        repo.get()
    }

    @Override
    LoginCode load(Object login) {
        Assert.notNull(login , "Login parameter is required")
        login = login.toString().toLowerCase()
        UserInfoRepository r = userInfoRepository()
        if(r == null)
            return new LoginCode ( login, login)
        String code = r.getCodeByLogin(login)
        return new LoginCode ( login, code)
    }

    @Override
    Map<String, LoginCode> load(Set<Object> logins) {
        def m = new HashMap<String, LoginCode>()

        UserInfoRepository r = userInfoRepository()

        List result = r.find (Filters.in('login', logins.collect{ it.toString().toLowerCase() } )).toArray()

        for (def rec in result) {
            String login = r.login(rec)
            String code = r.entityId(rec)

            m.put(login, new LoginCode ( login, code))
        }

        m
    }

    @Override
    String getName() {
        return LoginCode.class.simpleName
    }

 /*   @Override
    boolean securityFilter(LoginCode entity) {
        return true
    }
*/
    @Override
    String getTag(LoginCode entity) {
        return ''
    }
}
