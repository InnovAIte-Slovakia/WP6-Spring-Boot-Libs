package com.gratex.bl.discovery;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class DiscoveryServiceDns implements DiscoveryService{
    private static final Logger log = LoggerFactory.getLogger(DiscoveryServiceDns.class);

    public DiscoveryServiceDns(String host, String localhost, String bindhost) {
        this.host = host;
        this.localhost = localhost;
        this.bindhost = bindhost;
        log.info("DiscoveryServiceDns class created with - host: \""+host+"\", localhost: \""+localhost+"\", bindhost: \""+bindhost+"\"");
    }

    //@Value("${application.discovery.dns.host:}")
    private final String host;

    //@Value("${application.discovery.dns.localhost:}")
    private final String localhost;

    //@Value("${application.discovery.dns.bind.host:}")
    private final String bindhost;

    @Override
    public List<String> nodes() {
        List<String> l = new ArrayList<>();
        try {
            InetAddress[] inetAddressArray = InetAddress.getAllByName(host);
            for (int i = 0; i < inetAddressArray.length; i++) {
                l.add(inetAddressArray[i].getHostAddress());
                log.info("Nodes lookup: \""+inetAddressArray[i].getHostAddress()+"\"");
            }
        } catch (Exception e) {
            throw new RuntimeException("Discovery service using Dns server failed:", e);
        }
        return l;
    }

    @Override
    public String hostName() {
        if(localhost != null && !localhost.isEmpty()) return localhost;

        List<String> nodes = nodes();
        try {
            Enumeration<NetworkInterface> e = NetworkInterface.getNetworkInterfaces();
            while (e.hasMoreElements()) {
                NetworkInterface n = e.nextElement();
                Enumeration<InetAddress> ee = n.getInetAddresses();
                while (ee.hasMoreElements()) {
                    InetAddress i = ee.nextElement();
                    String adr = i.getHostAddress();
                    if (nodes.contains(adr)) {
                        return adr;
                    }
                }
            }

            return InetAddress.getLocalHost().getHostAddress();
        } catch (SocketException | UnknownHostException e) {
            log.warn(e.getMessage(), e);
            return null;
        }
    }

    @Override
    public String bindHostname() {
        if(bindhost != null && !bindhost.isEmpty()) return bindhost;
        return hostName();
    }

}
