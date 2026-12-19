package com.gratex.bl.buildinfo;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class RollingExecutor implements RollingListener, InitializingBean {

    private static final List<Runnable> run = new LinkedList<>();

    private static RollingExecutor rollingExecutor;

    @Override
    public void afterPropertiesSet() throws Exception {
        synchronized (run){
            rollingExecutor = this;
            check();
        }
    }

    private String version;

    @Override
    public void onVersion(String version, Set<String> up, Map<String, String> versions) {
        synchronized (run){
            this.version = version;
            check();
        }
    }

    @Value("${rolling.update.enabled:false}")
    private boolean enabled;

    public static boolean enabled(){
        RollingExecutor e = rollingExecutor;
        if(e == null){
            return false;
        }
        return e.enabled;
    }

    private boolean check(){
        if(!enabled){
            run.clear();
            return false;
        }
        if(rollingExecutor != null && version != null){
            run.forEach(Runnable::run);
            run.clear();
            return true;
        }
        return false;
    }



    public static boolean run(Runnable runnable){
        synchronized (run){
            run.add(runnable);
            if(rollingExecutor != null) {
                return rollingExecutor.check();
            }
        }
        return false;
    }

}
