package com.gratex.bl.manager;

import com.gratex.bl.interfaces.events.EventRef;
import com.gratex.bl.interfaces.events.EventService;
import com.gratex.bl.interfaces.events.RepositoryEventService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class RepositoryEventFilter implements InitializingBean {

    private volatile static RepositoryEventFilter instance = null;

    public static boolean tryRunning(String repository, Object entityId){
        RepositoryEventFilter i = instance;
        if(i != null) {
            return i.running(repository, entityId);
        }
        return true;
    }


    public static void done(String repository, Set<Object> entityId){
        RepositoryEventFilter i = instance;
        if(i != null) {
            i.complete(repository, entityId);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        instance = this;
    }

    @Autowired
    EventService eventService;

    @Autowired
    RepositoryEventService repositoryEventService;

    boolean running(String repository, Object entityId) {
        return eventService.isRunning(repositoryEventService.componentId() ,new EventRef(false, repository, Set.of(entityId)));
    }

    void complete(String repository, Set<Object> entityIds){
        eventService.complete(repositoryEventService.componentId() ,new EventRef(false, repository, entityIds));
    }

}
