package com.gratex.bl.context;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LoginMapperContext implements InitializingBean {

    @Autowired(required = false)
    private LoginMapper loginMapper;

    private static LoginMapper mapper;

    @Override
    public void afterPropertiesSet() throws Exception {
        mapper = loginMapper;
    }

    public static String mapLogin(String login) {
        return mapper == null ? login : mapper.mapLogin(login);
    }

}
