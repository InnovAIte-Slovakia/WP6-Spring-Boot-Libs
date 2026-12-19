package com.gratex.bl.context;

import com.gratex.rqlAntlr.spring.RqlTransactionSupport;
import com.gratex.rqlAntlr.spring.RqlWebMvcConfigurationSupport;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class CoreRqlTransactionSupport implements RqlTransactionSupport, InitializingBean, ApplicationContextAware {

    ApplicationContext ctx;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ctx = applicationContext;
    }

    @Override
    public String currentUser(String tpe) {
        CoreTransactionContext tx = ctx.getBean(CoreTransactionContext.class);
        if("login".equals(tpe)){
            return tx.getCurrentLogin();
        }
        return tx.getCurrentUser();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        RqlWebMvcConfigurationSupport.setSupport(this);
    }
}
