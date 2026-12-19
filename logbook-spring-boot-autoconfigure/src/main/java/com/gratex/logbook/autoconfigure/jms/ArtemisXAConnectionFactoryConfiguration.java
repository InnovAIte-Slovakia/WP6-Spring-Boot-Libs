package com.gratex.logbook.autoconfigure.jms;

import com.gratex.logbook.artemis.DelegatingXAConnectionFactory;
import com.gratex.logbook.jms.JmsSink;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQXAConnectionFactory;
import org.springframework.boot.artemis.autoconfigure.ArtemisProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.jms.XAConnectionFactoryWrapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.TransactionManager;
import org.springframework.util.StringUtils;

@Configuration(proxyBeanMethods = false)
@ConditionalOnMissingBean(ConnectionFactory.class)
@ConditionalOnClass(TransactionManager.class)
@ConditionalOnBean(XAConnectionFactoryWrapper.class)
public class ArtemisXAConnectionFactoryConfiguration {

    private static DelegatingXAConnectionFactory createDelegatingJmsXAConnectionFactory(ConnectionFactory connectionFactory, JmsSink jmsSink) {
        DelegatingXAConnectionFactory delegatingConnectionFactory = new DelegatingXAConnectionFactory(jmsSink);
        delegatingConnectionFactory.setTargetConnectionFactory(connectionFactory);

        return delegatingConnectionFactory;
    }

    private static ActiveMQXAConnectionFactory createJmsXAConnectionFactory(ArtemisProperties properties) {
        String brokerUrl = StringUtils.hasText(properties.getBrokerUrl()) ? properties.getBrokerUrl() : ArtemisConnectionFactoryConfiguration.DEFAULT_BROKER_URL;
        ActiveMQXAConnectionFactory connectionFactory = new ActiveMQXAConnectionFactory(brokerUrl);
        String user = properties.getUser();
        if (StringUtils.hasText(user)) {
            connectionFactory.setUser(user);
            connectionFactory.setPassword(properties.getPassword());
        }

        return connectionFactory;
    }

    @Primary
    @Bean(name = {"jmsConnectionFactory", "xaJmsConnectionFactory"})
    ConnectionFactory jmsConnectionFactory(ArtemisProperties properties,
                                           XAConnectionFactoryWrapper wrapper,
                                           JmsSink jmsSink) throws Exception {
        return wrapper.wrapConnectionFactory(
                createDelegatingJmsXAConnectionFactory(createJmsXAConnectionFactory(properties), jmsSink));
    }


    @Bean
    DelegatingXAConnectionFactory nonXaJmsConnectionFactory(ArtemisProperties properties, JmsSink jmsSink) {
        return createDelegatingJmsXAConnectionFactory(createJmsXAConnectionFactory(properties), jmsSink);
    }

}
