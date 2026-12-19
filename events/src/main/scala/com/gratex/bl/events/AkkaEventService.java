package com.gratex.bl.events;

import com.gratex.bl.events.cluster.ClusterState;
import com.gratex.bl.events.handler.EventExecutor;
import com.gratex.bl.events.handler.EventQueue;
import com.gratex.bl.events.handler.scheduler.EventReader;
import com.gratex.bl.events.handler.scheduler.EventScheduler;
import com.gratex.bl.events.handler.scheduler.QueueMonitor;
import com.gratex.bl.interfaces.events.*;
import com.gratex.bl.observability.ObservabilityProvider;
import com.gratex.bl.scope.ExecutionScopeRunnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;

//import com.gratex.opentracing.TracerX;
//import io.micrometer.core.instrument.Tags;

@Component
public class AkkaEventService implements EventService, InitializingBean {
    static final Logger LOGGER = LoggerFactory.getLogger(AkkaEventService.class);

    @Autowired(required = false)
    public List<EventComponent> components;

    @Autowired(required = false)
    List<TickListener> listeners;

    @Autowired(required = false)
    CircuitBreaker circuitBreaker;

    @Value("${application.akka.pool.size:0}")
    int maxExecutions;

    /** in seconds */
    @Value("${application.akka.breaker.sleep:180}")
    int sleepTime;

    @Autowired(required = false)
    private RealTimeEventFilter eventFilter;

    @Autowired(required = false)
    ObservabilityProvider mr;

    @Override
    public void afterPropertiesSet(){
        if(components == null) return;
        if(eventFilter != null) EventScheduler.setFilter(eventFilter);
        if(circuitBreaker != null) EventQueue.setCircuitBreaker(circuitBreaker);

        if(maxExecutions > 0){
            EventQueue.circuitBreaker().setMaxExecutions(maxExecutions);
        }
        
        if(sleepTime > 0){
            EventQueue.circuitBreaker().setSleepTime(sleepTime);
        }
        
        for (EventComponent c : components){
            if(c instanceof EventSource) EventReader.apply((EventSource)c);
            if(c instanceof EventHandler) EventExecutor.apply((EventHandler)c);
        }

        //EventSystem.init(akkaTcpPort, nodeLookup == null ? NodeLookup.create(ds) : nodeLookup );

        if(listeners != null && !listeners.isEmpty()){
            ClusterState.setTickListeners(listeners);
        }

        EventQueue.register(mr);
    }

    @Override
    public void submit(EvalEventSource s, EventRef e){
        QueueMonitor.add(s, e);
    }

    /* @Override
    public void submit(EventSinkSource src, EventRef srcEntId, EventSink dst, String dstEntId){
        QueueMonitor.add(src, srcEntId, dst, dstEntId);
    } */

    @Override
    public void tick() {
        EventSystem.tick();
    }

    @Override
    public boolean isRunning(String component, EventRef e) {
        return EventSystem.isRunning(component, e);
    }

    @Override
    public void complete(String component, EventRef e) {
        EventSystem.complete(component, e);
    }

    @Override
    public void waitForAll(LocalDateTime time, int sleep) {
        if(components == null) return;
        for(EventComponent ec : components) if (ec instanceof EventSource es){
            boolean r = true;
            while (r){
                r = es.pull(time, 1, Collections.emptyList()) != null;
                if(r){
                    tick();
                    try {
                    //    Metrics.span("sleep").addEvent(""+sleep);
                        Thread.sleep(sleep);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e.getMessage(), e);
                    }
                }
            }
        }
    }

    @Override
    public void submit(Runnable r, boolean beanScope) {
        if(beanScope) {
            executorService().submit(new ExecutionScopeRunnable(r));
        }else{
            executorService().submit(r);
        }
    }

    @Override
    public ExecutorService executorService() {
        return EventSystem.workerPool().get();
    }
}
