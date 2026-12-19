package com.gratex.bl.events;

import com.gratex.bl.discovery.DiscoveryService;
import com.gratex.bl.discovery.NodeLookup;
import com.gratex.bl.events.cluster.ClusterState;
import com.gratex.bl.interfaces.events.BackgroundProcessing;
import com.gratex.bl.interfaces.events.ClusterElection;
import com.gratex.bl.interfaces.monitoring.VersionLookup;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AkkaInit implements InitializingBean, DisposableBean {

    @Autowired // force init
    BackgroundProcessing backgroundProcessing;

    @Autowired(required = false)
    public ClusterElection clusterElection;

    @Value("${application.akka.pool.size:}")
    String maxExecutions;

    @Value("${application.akka.cluster.minmembers:0}")
    int minmembers = 0;
//
//    @Value("${akka.tcp.port}")
//    private String akkaTcpPort;

    @Autowired
    private DiscoveryService ds;

    @Autowired(required = false)
    NodeLookup nodeLookup;

    @Value("${application.akka.single:false}")
    public boolean single;
    
    @Value("${application.akka.kubernetes.profile.name:}")
    public String config;

    @Value("${application.akka.kubernetes.app-name:akka}")
    public String appName;

    @Value("${application.akka.management.cluster.bootstrap.contact.point.probing.failure.timeout:3}")
    public String probingFailureTimeout;

    @Autowired(required = false)
    VersionLookup versionLookup;

    @Override
    public void afterPropertiesSet() throws Exception {
        if(versionLookup != null){
            ClusterState.setVersionLookup(versionLookup);
        }

        // for config setup
        System.setProperty(
                "application.akka.management.cluster.bootstrap.contact.point.probing.failure.timeout",
                probingFailureTimeout);

        backgroundProcessing.init();
        if (clusterElection != null) {
            ClusterState.setClusterElection(clusterElection);
        } else {
            if (minmembers > 0) {
                ClusterState.setClusterElection(memberCount -> memberCount >= minmembers);
            }
        }

        EventSystem.init(nodeLookup == null ? NodeLookup.create(ds) : nodeLookup, config, appName, single, maxExecutions);
    }

    @Override
    public void destroy() throws Exception {
        EventSystem.close();
    }

}
