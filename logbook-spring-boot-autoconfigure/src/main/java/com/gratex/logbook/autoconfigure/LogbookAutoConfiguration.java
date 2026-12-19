package com.gratex.logbook.autoconfigure;

import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import tools.jackson.databind.ObjectMapper;
import com.gratex.logbook.LokiSink;
import com.gratex.logbook.cxf.client.LogbookCxfClientRequestInitInterceptor;
import com.gratex.logbook.cxf.client.LogbookCxfClientRequestInterceptor;
import com.gratex.logbook.cxf.client.LogbookCxfClientResponseInterceptor;
import com.gratex.logbook.jms.*;
import com.gratex.logbook.jms.core.DefaultJmsLogFormatter;
import com.gratex.logbook.jms.json.JsonJmsLogFormatter;
import com.gratex.logbook.opensearch.OpensearchSink;
import com.gratex.logbook.opensearch.jms.OpensearchJmsSink;
import com.gratex.logbook.servlet.LogbookFilter;
import com.gratex.logbook.servlet.LogbookHandlerInterceptor;
import com.gratex.logbook.servlet.SecureLogbookFilter;
import com.gratex.logbook.strategy.DefaultStrategy;
import com.gratex.logbook.strategy.RuleListStrategy;
import com.gratex.logbook.strategy.RuleStrategy;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import jakarta.servlet.Filter;
import jakarta.servlet.Servlet;
import org.apache.cxf.bus.spring.SpringBus;
import org.apiguardian.api.API;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.zalando.logbook.*;
import org.zalando.logbook.core.CompositeSink;
import org.zalando.logbook.core.DefaultSink;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static jakarta.servlet.DispatcherType.ASYNC;
import static jakarta.servlet.DispatcherType.REQUEST;
import static org.apiguardian.api.API.Status.INTERNAL;


@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty({"KUBERNETES_POD_LABELS"})
@ConditionalOnClass(Logbook.class)
@EnableConfigurationProperties(LogbookProperties.class)
@AutoConfigureBefore(value = org.zalando.logbook.autoconfigure.LogbookAutoConfiguration.class)
@AutoConfigureAfter(value = JacksonAutoConfiguration.class, name = {
        "org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration" // Spring Boot 2.x
})
public class LogbookAutoConfiguration {
    @Value("${KUBERNETES_POD_LABELS}")
    String podLabels;

    @Resource
    HttpLogFormatter logFormatter;

    @Resource
    HttpLogWriter logWriter;

    private final LogbookProperties properties;

    @Autowired
    public LogbookAutoConfiguration(final LogbookProperties properties) {
        this.properties = properties;
    }

    @Bean
    @ConditionalOnMissingBean(Strategy.class)
    @ConditionalOnProperty(name = "logbook.strategy", havingValue = "default", matchIfMissing = true)
    public Strategy strategy() {
        return new DefaultStrategy();
    }

    @Bean
    @ConditionalOnMissingBean(JmsLogFormatter.class)
    @ConditionalOnProperty(name = "logbook.jms.format.style", havingValue = "jms")
    public JmsLogFormatter jmsFormatter() {
        return new DefaultJmsLogFormatter();
    }

    @Bean
    @ConditionalOnMissingBean(JsonJmsLogFormatter.class)
    public JsonJmsLogFormatter jsonJmsFormatter(final ObjectMapper mapper) {
        return new JsonJmsLogFormatter(mapper);
    }

    @Bean
    @ConditionalOnMissingBean(JmsLogWriter.class)
    public JmsLogWriter jmsWriter() {
        return new DefaultJmsLogWriter();
    }


    @Bean
    @ConditionalOnMissingBean(Strategy.class)
    @ConditionalOnProperty(name = "logbook.strategy", havingValue = "rule-list")
    public Strategy ruleListStrategy(final HeaderFilter headerFilter) {
        List<RuleStrategy> ruleList = new ArrayList<>();
        Optional<List<LogbookProperties.Rule>> rulesOpt = properties.rules();
        rulesOpt.ifPresent(rules -> rules.stream()
                .map(rule -> new RuleStrategy(rule.getPattern(), rule.getStrategy(), headerFilter))
                .forEachOrdered(ruleList::add));
        return new RuleListStrategy(ruleList);
    }

    private LokiSink lokiSink;
    private OpensearchSink opensearchSink;

    private LokiJmsSink lokiJmsSink;
    private OpensearchJmsSink opensearchJmsSink;

    @Bean
    public JmsSink jmsSink(JmsLogFormatter jmsLogFormatter, JmsLogWriter jmsLogWriter) {
        if (properties.loki().isPresent()) {
            LogbookProperties.Loki loki = properties.loki().get();
            lokiJmsSink = new LokiJmsSink(loki.lokiApiUrl(), podLabels);
            return lokiJmsSink;
        }

        if (properties.opensearch().isPresent()) {
            LogbookProperties.Opensearch opensearch = properties.opensearch().get();
            opensearchJmsSink = new OpensearchJmsSink(opensearch.getScheme(),
                    opensearch.getHost(),
                    opensearch.getPort(),
                    opensearch.getIndexName(),
                    opensearch.getUsername(),
                    opensearch.getPassword(),
                    opensearch.getFailOnMissingIndex(),
                    opensearch.getFailOnRemoteError(),
                    opensearch.getAsync(),
                    podLabels);
        }

        if (lokiJmsSink != null && opensearchJmsSink != null) {
            return new com.gratex.logbook.jms.CompositeSink(List.of(lokiJmsSink, opensearchJmsSink));
        } else if (lokiJmsSink != null) {
            return lokiJmsSink;
        } else if (opensearchJmsSink != null) {
            return opensearchJmsSink;
        } else {
            // fallback to default formatter
            return new DefaultJmsSink(jmsLogFormatter, jmsLogWriter);
        }
    }

    @Bean
    public Sink sink() {
        if (properties.loki().isPresent()) {
            LogbookProperties.Loki loki = properties.loki().get();
            lokiSink = new LokiSink(loki.lokiApiUrl(), podLabels);
        }

        if (properties.opensearch().isPresent()) {
            LogbookProperties.Opensearch opensearch = properties.opensearch().get();
            opensearchSink = new OpensearchSink(opensearch.getScheme(),
                    opensearch.getHost(),
                    opensearch.getPort(),
                    opensearch.getIndexName(),
                    opensearch.getUsername(),
                    opensearch.getPassword(),
                    opensearch.getFailOnMissingIndex(),
                    opensearch.getFailOnRemoteError(),
                    opensearch.getAsync(),
                    podLabels);
        }

        if (lokiSink != null && opensearchSink != null) {
            return new CompositeSink(List.of(lokiSink, opensearchSink));
        } else if (lokiSink != null) {
            return lokiSink;
        } else if (opensearchSink != null) {
            return opensearchSink;
        } else {
            // fallback to default formatter
            return new DefaultSink(logFormatter, logWriter);
        }
    }

    @PreDestroy
    protected void close() {
        if (lokiSink != null) {
            lokiSink.close();
        }
        if (opensearchSink != null) {
            opensearchSink.close();
        }

        if (lokiJmsSink != null) {
            lokiJmsSink.close();
        }

        if (opensearchJmsSink != null) {
            opensearchJmsSink.close();
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({
            Servlet.class,
            LogbookFilter.class
    })
    static class ServletFilterConfiguration {

        private static final String FILTER_NAME = "logbookFilter";

        private final org.zalando.logbook.autoconfigure.LogbookProperties properties;


        @API(status = INTERNAL)
        @Autowired
        public ServletFilterConfiguration(final org.zalando.logbook.autoconfigure.LogbookProperties properties) {
            this.properties = properties;
        }

        @Bean
        @ConditionalOnProperty(name = "logbook.filter.extended.enabled", havingValue = "true", matchIfMissing = true)
        @ConditionalOnMissingBean(name = FILTER_NAME)
        public LogbookFilter logbookFilter(final Logbook logbook) {
            return new LogbookFilter(logbook)
                    .withFormRequestMode(properties.getFilter().getFormRequestMode());
        }

        @Bean
        @ConditionalOnProperty(name = "logbook.filter.extended.enabled", havingValue = "true", matchIfMissing = true)
        @ConditionalOnMissingBean(name = FILTER_NAME)
        public FilterRegistrationBean logbookFilterRegistration(final LogbookFilter logbookFilter) {
            return newFilter(logbookFilter, FILTER_NAME, Ordered.LOWEST_PRECEDENCE);
        }

        static FilterRegistrationBean newFilter(final Filter filter, final String filterName, final int order) {
            @SuppressWarnings("unchecked") // as of Spring Boot 2.x
            final FilterRegistrationBean registration = new FilterRegistrationBean(filter);
            registration.setName(filterName);
            registration.setDispatcherTypes(REQUEST, ASYNC);
            registration.setOrder(order);
            return registration;
        }
    }

    @Configuration(
            proxyBeanMethods = false
    )
    @ConditionalOnClass({SecurityFilterChain.class, Servlet.class, LogbookFilter.class})
    @ConditionalOnWebApplication(
            type = ConditionalOnWebApplication.Type.SERVLET
    )
    @AutoConfigureAfter(
            name = {"org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration"}
    )
    static class JakartaSecurityServletFilterConfiguration {
        private static final String FILTER_NAME = "secureLogbookFilter";

        @Bean
        @ConditionalOnProperty(
                name = {"logbook.secure-filter.enabled"},
                havingValue = "true",
                matchIfMissing = true
        )
        @ConditionalOnMissingBean(
                name = {"secureLogbookFilter"}
        )
        public FilterRegistrationBean<?> secureLogbookFilter(final Logbook logbook) {
            return ServletFilterConfiguration.newFilter(new SecureLogbookFilter(logbook), "secureLogbookFilter", -2147483647);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @AutoConfigureAfter(value = ServletFilterConfiguration.class)
    @ConditionalOnProperty(name = "logbook.filter.extended.enabled", havingValue = "true", matchIfMissing = true)
    public static class WebMvcConfig implements WebMvcConfigurer {
        @Resource
        LogbookFilter logbookFilter;

        @Override
        public void addInterceptors(InterceptorRegistry registry) {
            registry.addInterceptor(new LogbookHandlerInterceptor(logbookFilter))
                    .order(Ordered.HIGHEST_PRECEDENCE);
        }
    }

    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(SpringBus.class)
    public static class CxfClientAutoConfiguration {

        @Bean
        public LogbookCxfClientRequestInitInterceptor logbookCxfClientRequestInitInterceptor(final Logbook logbook) {
            return new LogbookCxfClientRequestInitInterceptor(logbook);
        }

        @Bean
        public LogbookCxfClientRequestInterceptor logbookCxfClientRequestInterceptor() {
            return new LogbookCxfClientRequestInterceptor();
        }

        @Bean
        public LogbookCxfClientResponseInterceptor logbookCxfClientResponseInterceptor(final Logbook logbook) {
            return new LogbookCxfClientResponseInterceptor(logbook);
        }
    }
}
