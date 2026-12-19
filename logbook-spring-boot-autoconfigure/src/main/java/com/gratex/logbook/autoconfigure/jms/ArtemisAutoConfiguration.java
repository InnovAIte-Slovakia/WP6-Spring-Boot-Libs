package com.gratex.logbook.autoconfigure.jms;

import com.gratex.logbook.autoconfigure.LogbookAutoConfiguration;
import com.gratex.logbook.jms.JmsSink;
import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.springframework.boot.artemis.autoconfigure.ArtemisProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jms.autoconfigure.JmsProperties;
import org.springframework.boot.jms.autoconfigure.JndiConnectionFactoryAutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration(
        before = {org.springframework.boot.artemis.autoconfigure.ArtemisAutoConfiguration.class},
        after = {JndiConnectionFactoryAutoConfiguration.class, LogbookAutoConfiguration.class})
@ConditionalOnClass({ConnectionFactory.class, ActiveMQConnectionFactory.class})
@ConditionalOnBean(JmsSink.class)
@ConditionalOnMissingBean(ConnectionFactory.class)
@EnableConfigurationProperties({ArtemisProperties.class, JmsProperties.class})
@Import({ArtemisXAConnectionFactoryConfiguration.class,
        ArtemisConnectionFactoryConfiguration.class})
public class ArtemisAutoConfiguration {

}
