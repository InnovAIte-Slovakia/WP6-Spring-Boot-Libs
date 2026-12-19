package com.gratex.bl.events.async;

import com.gratex.bl.events.EventSystem;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.InfrastructureExceptions;
import com.gratex.bl.interfaces.cron.ExecuteAsync;
import com.gratex.bl.interfaces.cron.ExecuteAsyncService;
import com.gratex.bl.interfaces.cron.OnNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
public class AkkaExecuteAsyncService implements ExecuteAsyncService , InitializingBean {
    private static final Logger LOGGER = LoggerFactory.getLogger(AkkaExecuteAsyncService.class);
    
    @Autowired(required = false)
    private List<OnNode> onNodes;

    @Autowired(required = false)
    private List<ExecuteAsync> asyncs;

    @Override
    public void afterPropertiesSet(){
        // EventSystem.init(akkaTcpPort, nodeLookup == null ? NodeLookup.create(ds) : nodeLookup );
        if(asyncs != null) for(ExecuteAsync a: asyncs) AsyncService.add(a);
        if(onNodes != null) for(OnNode a: onNodes) AsyncService.add(a);
    }

    @Override
    public void run(String batchId, Serializable params) {
        AsyncService.submit(batchId, params);
    }

    @Override
    public Serializable ask(String batchId, Serializable params) throws Exception{
        try {
            return AsyncService.askAll(batchId, params);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            throw new FrameworkException(InfrastructureExceptions.GENERIC_INFRA_ERROR, 500, e);
        }
    }

    @Override
    public Serializable state() {
        return EventSystem.clusterState();
    }
}
