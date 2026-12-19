package com.gratex.bl.discovery;

import java.util.List;

public interface DiscoveryService {

    String hostName();
    String bindHostname();

    List<String> nodes();
}
