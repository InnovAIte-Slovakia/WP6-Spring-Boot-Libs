package com.gratex.bl.buildinfo;

import com.gratex.bl.interfaces.events.EventService;
import com.gratex.bl.interfaces.monitoring.AppVersion;
import com.gratex.bl.interfaces.monitoring.VersionLookup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RollingVersion implements VersionLookup {
    private static final Logger log = LoggerFactory.getLogger(RollingVersion.class);

    @Autowired(required = false)
    AppVersion appVersion;

    @Override
    public String getVersion() {
        if(appVersion != null){
            String ver = appVersion.getVersion();
            return ver != null ? ver : "";
        }
        return "";
    }

    @Value("${rolling.update.trigger.nodes:0}")
    private int nodes;

    public boolean check(){
        return check(getVersion());
    }

    public boolean check(String version){
        if(nodes == 0){
            return true;
        }

        Set<String> up = this.up;
        Map<String, String> versions = this.versions;

        if(up != null && versions != null){
            if(up.size() >= nodes){
                int count = 0;
                for(String v : up){
                    if(version.equals(versions.get(v))){
                        count++;
                    }
                }
                return count >= nodes;
            }
        }

        return false;
    }

    private volatile Set<String> up = null;

    public Set<String> up(){
        return up;
    }

    private volatile Map<String, String> versions = null;

    public Map<String, String> versions(){
        return versions;
    }

    @Autowired(required = false)
    List<RollingListener> listeners;

    @Lazy
    @Autowired
    EventService eventService;

    @Override
    public void notifyVersion(Set<String> up, Map<String, String> versions) {
        log.info("notifyVersion "+up + " " + versions);

        this.versions = Collections.unmodifiableMap(versions);
        this.up = Collections.unmodifiableSet(up);

        if(listeners != null && !listeners.isEmpty() ){
            String ver = getVersion();
            if(ver != null && !ver.isEmpty() && check(ver)){
                Set<String> tUp = this.up;
                Map<String, String> tVersions = this.versions;

                eventService.submit(new Runnable() {
                    @Override
                    public void run() {
                        for(RollingListener l : listeners){
                            l.onVersion(ver, tUp, tVersions);
                        }
                    }
                }, true);

            }
        }

    }
}
