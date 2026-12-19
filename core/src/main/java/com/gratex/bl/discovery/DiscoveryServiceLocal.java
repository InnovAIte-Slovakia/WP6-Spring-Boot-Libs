package com.gratex.bl.discovery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

public class DiscoveryServiceLocal implements DiscoveryService{
    private static final Logger log = LoggerFactory.getLogger(DiscoveryServiceLocal.class);

    @Override
    public String hostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            log.warn(e.getMessage(), e);
            return "localhost";
        }
    }

    @Override
    public String bindHostname() {
        return hostName();
    }

    @Override
    public List<String> nodes() {
        List<String> l = new ArrayList<>();
        l.add(hostName());
        return l;
    }

}
