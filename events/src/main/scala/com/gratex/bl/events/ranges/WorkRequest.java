package com.gratex.bl.events.ranges;

import com.gratex.bl.events.EventSystem;
import com.gratex.bl.interfaces.cron.BatchIntervalProcessor;
import com.gratex.bl.interfaces.cron.CompletableFutureWithProgress;
import com.gratex.bl.scope.ExecutionScopeRunnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;

@Component
public class WorkRequest implements BatchIntervalProcessor, /* InitializingBean, */ ApplicationContextAware {
    static final Logger LOGGER = LoggerFactory.getLogger(WorkRequest.class);

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        WorkRequestWorker.setApplicationContext(applicationContext);
    }

    // @Override
    // public void afterPropertiesSet(){
    //      EventSystem.init(akkaTcpPort, nodeLookup == null ? NodeLookup.create(ds) : nodeLookup );
    // }


    @Override
    public <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, Duration timeout, String handler, Serializable params) {
        return apply(data, -1, timeout, handler, params);
    }

    @Override
    public <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, int noOfTreads, String handler, Serializable params) {
        return apply(data, noOfTreads, null, handler, params);
    }

    @Override
    public <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, int noOfTreads, Duration timeout, String handler, Serializable params) {
        return WorkRequestCoordinator.apply(data, noOfTreads, timeout, handler, params);
    }

    @Override
    public <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, String handler, Serializable params) {
        return apply(data, -1, handler, params);
    }

    @Override
    public <T extends Comparable<T>> CompletableFutureWithProgress<T> apply(Iterable<? extends T> data, String handler){
        return apply(data, handler, null);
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

    @Override
    public void stopAll(String handler) {
        WorkRequestCoordinator.stopAll(handler);
    }

    @Override
    public List<CompletableFutureWithProgress<?>> list() {
        return WorkRequestCoordinator.list();
    }
}
