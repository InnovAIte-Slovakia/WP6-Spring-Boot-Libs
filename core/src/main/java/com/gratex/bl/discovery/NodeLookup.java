package com.gratex.bl.discovery;

import java.util.List;

public interface NodeLookup {

    List<String> nodes();

    DiscoveryService discoveryService();

    static NodeLookup create(final DiscoveryService s){
        return new NodeLookup() {
            @Override
            public List<String> nodes() {
                return s.nodes();
            }

            @Override
            public DiscoveryService discoveryService() {
                return s;
            }
        };
    }

}
