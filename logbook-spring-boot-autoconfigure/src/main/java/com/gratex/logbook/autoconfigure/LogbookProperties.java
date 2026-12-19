package com.gratex.logbook.autoconfigure;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Setter
@Getter
@ToString
@ConfigurationProperties(prefix = "logbook")
public final class LogbookProperties {

    private Loki loki;
    private Opensearch opensearch;
    private List<Rule> rules;

    public Optional<Loki> loki(){
        return Optional.ofNullable(loki);
    }

    public Optional<Opensearch> opensearch(){
        return Optional.ofNullable(opensearch);
    }

    public Optional<List<Rule>> rules(){
        return Optional.ofNullable(rules);
    }

    @Setter
    @Getter
    @ToString
    public static class Rule {
        @Nonnull
        private String pattern;
        @Nonnull
        private Map<String, String> strategy;
    }

    @Setter
    @Getter
    @ToString
    public static class Loki {
        private String scheme = "http";
        @Nonnull
        private String host;
        private int port = 3100;
        private String api = "/loki/api/v1";

        private static final String LOKI_URL = "%s://%s:%d%s";

        public String lokiApiUrl() {
            return String.format(LOKI_URL, scheme, host, port, api);
        }
    }

    @Setter
    @Getter
    @ToString
    public static class Opensearch {
        private String scheme = "https";
        @Nonnull
        private String host;
        private int port = 9200;
        @Nullable
        private String username;
        @Nullable
        private String password;

        /**
         * opensearch index name
         */
        @Nonnull
        private String indexName = "audit";

        /**
         * throw exception when opensearch server doesn't contain index template
         */
        private Boolean failOnMissingIndex = false;

        /**
         * throw exception when remote opensearch server returns error
         */
        private Boolean failOnRemoteError = false;

        /**
         * Use async client for sending index data
         */
        private Boolean async = false;
    }
}
