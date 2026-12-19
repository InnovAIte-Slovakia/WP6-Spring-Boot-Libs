package com.gratex.logbook.autoconfigure.jms;

import com.gratex.logbook.artemis.DelegatingConnectionFactory;
import com.gratex.logbook.jms.JmsSink;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.apache.commons.pool2.PooledObject;
import org.messaginghub.pooled.jms.JmsPoolConnectionFactory;
import org.springframework.boot.artemis.autoconfigure.ArtemisProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.jms.autoconfigure.JmsPoolConnectionFactoryFactory;
import org.springframework.boot.jms.autoconfigure.JmsProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.connection.CachingConnectionFactory;
import org.springframework.util.StringUtils;

@Configuration(proxyBeanMethods = false)
@ConditionalOnMissingBean(ConnectionFactory.class)
public class ArtemisConnectionFactoryConfiguration {
    static final String DEFAULT_BROKER_URL = "tcp://localhost:61616";

    private static DelegatingConnectionFactory createDelegatingJmsConnectionFactory(ConnectionFactory connectionFactory, JmsSink jmsSink) {
        DelegatingConnectionFactory delegatingConnectionFactory = new DelegatingConnectionFactory(jmsSink);
        delegatingConnectionFactory.setTargetConnectionFactory(connectionFactory);

        return delegatingConnectionFactory;
    }

    private static ActiveMQConnectionFactory createJmsConnectionFactory(ArtemisProperties properties) {
        String brokerUrl = StringUtils.hasText(properties.getBrokerUrl()) ? properties.getBrokerUrl() : DEFAULT_BROKER_URL;
        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory(brokerUrl);
        String user = properties.getUser();
        if (StringUtils.hasText(user)) {
            connectionFactory.setUser(user);
            connectionFactory.setPassword(properties.getPassword());
        }

        return connectionFactory;
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnProperty(prefix = "spring.artemis.pool", name = "enabled", havingValue = "false",
            matchIfMissing = true)
    static class SimpleConnectionFactoryConfiguration {

        @Configuration(proxyBeanMethods = false)
        @ConditionalOnClass(CachingConnectionFactory.class)
        @ConditionalOnProperty(prefix = "spring.jms.cache", name = "enabled", havingValue = "true",
                matchIfMissing = true)
        static class CachingConnectionFactoryConfiguration {

            @Bean(name = "jmsConnectionFactory")
            CachingConnectionFactory cachingJmsConnectionFactory(JmsProperties jmsProperties,
                                                                 ArtemisProperties properties,
                                                                 JmsSink jmsSink) {
                JmsProperties.Cache cacheProperties = jmsProperties.getCache();
                CachingConnectionFactory connectionFactory = new CachingConnectionFactory(createDelegatingJmsConnectionFactory(createJmsConnectionFactory(properties), jmsSink));
                connectionFactory.setCacheConsumers(cacheProperties.isConsumers());
                connectionFactory.setCacheProducers(cacheProperties.isProducers());
                connectionFactory.setSessionCacheSize(cacheProperties.getSessionCacheSize());
                return connectionFactory;
            }
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({JmsPoolConnectionFactory.class, PooledObject.class})
    @ConditionalOnProperty(prefix = "spring.artemis.pool", name = "enabled", havingValue = "true")
    static class PooledConnectionFactoryConfiguration {

        @Bean(destroyMethod = "stop")
        JmsPoolConnectionFactory jmsConnectionFactory(ArtemisProperties properties,
                                                      JmsSink jmsSink) {

            DelegatingConnectionFactory connectionFactory = createDelegatingJmsConnectionFactory(createJmsConnectionFactory(properties), jmsSink);

            return new JmsPoolConnectionFactoryFactory(properties.getPool())
                    .createPooledConnectionFactory(connectionFactory);
        }

    }
}
