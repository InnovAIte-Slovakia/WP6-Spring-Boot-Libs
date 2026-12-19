package com.gratex.bl.discovery;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Lazy @Component
public class DiscoveryServiceProvider implements FactoryBean<DiscoveryService> {

    @Value("${application.discovery.dns.enable:false}")
    private boolean dnsEnable;

    @Value("${application.discovery.dns.host:}")
    private String host;

    @Value("${application.discovery.dns.localhost:}")
    private String localhost;

    @Value("${application.discovery.dns.bind.host:}")
    private String bindhost;

    @Override
    public DiscoveryService getObject() throws Exception {
        if(dnsEnable) return new DiscoveryServiceDns(host, localhost, bindhost);
        return new DiscoveryServiceLocal();
    }

    @Override
    public Class<?> getObjectType() {
        return DiscoveryService.class;
    }

}
