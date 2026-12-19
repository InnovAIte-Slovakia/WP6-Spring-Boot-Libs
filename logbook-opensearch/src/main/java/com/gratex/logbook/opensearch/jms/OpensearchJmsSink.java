package com.gratex.logbook.opensearch.jms;

import com.gratex.logbook.jms.JmsMessage;
import com.gratex.logbook.jms.JmsSink;
import com.gratex.logbook.opensearch.LabelHelper;
import io.opentelemetry.api.trace.Span;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManager;
import org.apache.hc.client5.http.impl.nio.PoolingAsyncClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.ClientTlsStrategyBuilder;
import org.apache.hc.core5.function.Factory;
import org.apache.hc.core5.http.HttpHost;
import org.apache.hc.core5.http.nio.ssl.TlsStrategy;
import org.apache.hc.core5.io.CloseMode;
import org.apache.hc.core5.reactor.ssl.TlsDetails;
import org.apache.hc.core5.ssl.SSLContextBuilder;
import org.opensearch.client.opensearch.OpenSearchAsyncClient;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.OpenSearchException;
import org.opensearch.client.opensearch.core.IndexRequest;
import org.opensearch.client.opensearch.indices.ExistsIndexTemplateRequest;
import org.opensearch.client.transport.OpenSearchTransport;
import org.opensearch.client.transport.httpclient5.ApacheHttpClient5TransportBuilder;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
public class OpensearchJmsSink implements JmsSink, AutoCloseable {
    private final OpenSearchClient client;
    private final OpenSearchAsyncClient asyncClient;
    private PoolingAsyncClientConnectionManager connectionManager;
    private final String indexName;
    private final CustomJmsLogFormatter logFormatter;
    private final boolean failOnRemoteError;
    private final boolean async;
    private final Map<String, String> commonLabels;

    private final DateTimeFormatter LOCAL_DATE = DateTimeFormatter.ISO_LOCAL_DATE;

    public OpensearchJmsSink(String scheme,
                             String hostname,
                             int port,
                             String indexName,
                             String username,
                             String password,
                             boolean failOnMissingIndex,
                             boolean failOnRemoteError,
                             boolean async,
                             String labels) {
        this(scheme, hostname, port, indexName, username, password, failOnMissingIndex, failOnMissingIndex, async, labelStringToMap(labels));
    }

    public OpensearchJmsSink(String scheme,
                             String hostname,
                             int port,
                             String indexName,
                             String username,
                             String password,
                             boolean failOnMissingIndexTemplate,
                             boolean failOnRemoteError,
                             boolean async,
                             Map<String, String> commonLabels) {
        this.indexName = indexName;
        this.failOnRemoteError = failOnRemoteError;
        this.async = async;
        this.commonLabels = commonLabels;
        this.logFormatter = new CustomJmsLogFormatter();
        final HttpHost host = new HttpHost(scheme, hostname, port);


        BasicCredentialsProvider credentialsProvider;
        // FIXME username/pwd
        if (username != null && !username.isEmpty() &&
                password != null && !password.isEmpty()) {
            credentialsProvider = new BasicCredentialsProvider();
            credentialsProvider.setCredentials(new AuthScope(host), new UsernamePasswordCredentials(username, password.toCharArray()));
        } else {
            credentialsProvider = null;
        }

        try {
            // FIXME trust all certs
            final SSLContext sslcontext = SSLContextBuilder
                    .create()
                    .loadTrustMaterial(null, (chains, authType) -> true)
                    .build();

            final OpenSearchTransport transport = ApacheHttpClient5TransportBuilder.builder(host)
                    .setHttpClientConfigCallback(httpClientBuilder -> {
                        final TlsStrategy tlsStrategy = ClientTlsStrategyBuilder.create()
                                .setSslContext(sslcontext)
                                // See https://issues.apache.org/jira/browse/HTTPCLIENT-2219
                                .setTlsDetailsFactory(new Factory<SSLEngine, TlsDetails>() {
                                    @Override
                                    public TlsDetails create(final SSLEngine sslEngine) {
                                        return new TlsDetails(sslEngine.getSession(), sslEngine.getApplicationProtocol());
                                    }
                                })
                                .build();

                        connectionManager = PoolingAsyncClientConnectionManagerBuilder
                                .create()
                                .setTlsStrategy(tlsStrategy)
                                .build();

                        if (credentialsProvider != null) {
                            httpClientBuilder
                                    .setDefaultCredentialsProvider(credentialsProvider);
                        }

                        return httpClientBuilder
                                .setConnectionManager(connectionManager);
                    })
                    .build();

            client = new OpenSearchClient(transport);
            asyncClient = new OpenSearchAsyncClient(transport);
        } catch (KeyManagementException | NoSuchAlgorithmException | KeyStoreException e) {
            throw new RuntimeException("Unable to create opensearch client", e);
        }

        if (failOnMissingIndexTemplate) {
            try {
                var response = client.indices().existsIndexTemplate(ExistsIndexTemplateRequest.of(s -> s.name(indexName)));
                if (!response.value()) {
                    throw new RuntimeException("Index template " + indexName + " does not exist");
                }
            } catch (IOException e) {
                throw new RuntimeException("Unable to check if index template " + indexName + " exists", e);
            }
        }
    }

    private String indexName() {
        return String.format("%s-%s", indexName, LOCAL_DATE.format(LocalDateTime.now()));
    }

    private static Map<String, String> labelStringToMap(String labelsString) {
        Map<String, String> labels = new HashMap<>();
        Arrays.stream(labelsString.split(",")).forEach(v -> {
            String[] kv = v.split("=");
            if (kv.length != 2)
                return;
            labels.put(kv[0].trim(), kv[1].trim());
        });
        return labels;
    }


    @Override
    public void write(JmsMessage message) throws Exception {
        Optional<Span> span = Optional.ofNullable(Span.current());
        Map<String, Object> dataMap = logFormatter.prepare(message);

        dataMap.put("@timestamp", Instant.now().toEpochMilli());
        dataMap.put("level", LabelHelper.Level.INFO);
        dataMap.put("log_type", LabelHelper.LogType.AUDIT);
        dataMap.put("transport", LabelHelper.Protocol.JMS);

        span.ifPresent(s -> {
            dataMap.put("spanId", s.getSpanContext().getSpanId());
            dataMap.put("traceId", s.getSpanContext().getTraceId());
        });
        dataMap.putAll(commonLabels);

        dataMap.entrySet().removeIf(LabelHelper::removeEmptyEntry);

        IndexRequest<Map<String, Object>> indexRequest = new IndexRequest.Builder<Map<String, Object>>()
                .index(indexName())
                .document(dataMap)
                .build();
        index(indexRequest);
    }

    private void index(IndexRequest<Map<String, Object>> indexRequest) throws IOException {
        if (async) {
            asyncClient.index(indexRequest).whenComplete((indexResponse, throwable) -> {
                if (throwable != null) {
                    log.warn("Unable to send data to Opensearch api", throwable);
                }
            });
        } else {
            try {
                client.index(indexRequest);
            } catch (OpenSearchException | IOException e) {
                if (failOnRemoteError) {
                    throw e;
                } else {
                    log.warn("Unable to send data to Opensearch api", e);
                }
            }
        }
    }

    @PreDestroy
    @Override
    public void close() {
        connectionManager.close(CloseMode.GRACEFUL);
    }
}
