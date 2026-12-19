package com.gratex.bl.events;

import com.gratex.bl.application.ApplicationEnvironment;
import com.gratex.bl.events.quartz.Quartz;
import com.gratex.bl.interfaces.cron.*;
import com.gratex.bl.monitor.MonitorRun;
import com.gratex.bl.scope.ExecutionScopeRunnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;

@Lazy
@Component
public class AkkaQuartzService implements CronService, InitializingBean, ApplicationContextAware, Supplier<ApplicationContext> {
    private final static Logger LOGGER = LoggerFactory.getLogger(AkkaQuartzService.class);

    @Autowired
    private CronCoordinator coordinator;

    @Autowired(required = false)
    private List<CronJob> jobs;

    private static AkkaQuartzService instance;

    public static AkkaQuartzService instance(){
        return instance;
    }

    public AkkaQuartzService(){
        instance = this;
    }

    @Override
    public void afterPropertiesSet(){
        // EventSystem.init(akkaTcpPort, nodeLookup == null ? NodeLookup.create(ds) : nodeLookup  );
        if(jobs != null) for(CronJob c : jobs){
            add(c.cronId(), c.cron(), c.cronZone(), new ExecutionScopeRunnable(c));
        }
    }

    ApplicationContext ac = null;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ac = applicationContext;
    }

    @Override
    public ApplicationContext get() {
        return ac;
    }

    @Override
    public CronTask add(String id, String cron, Runnable task) {
        return add(id, cron, TimeZone.getTimeZone(ApplicationEnvironment.getDefaultTimeZone()), task);
    }

    @Override
    public CronTask add(String id, String cron, TimeZone tz, Runnable task) {
        LOGGER.info("registered cron job "+task.getClass()+" "+cron+" "+id);

        Objects.requireNonNull(id);

        task = new MonitorRun(this, id, task);
        CronTask t = coordinator.register(id, task);
        if(! Quartz.add(id, cron, tz, t) ) return null;
        return t;
    }

    @Override
    public void remove(String id) {
        Quartz.remove(id);
    }

    @Override
    public void run(String id) {
        Quartz.run(id);
    }

    @Override
    public CompletableFuture<Void> runAsync(String id) {
        return Quartz.runAsync(id);
    }

    @Override
    public CompletableFuture<Void> async(String id) {
        return Quartz.async(id);
    }

    @Override
    public List<CronTask> list() {
        return Quartz.list();
    }

    @Override
    public Set<RunInfo> running() {
        return coordinator.running();
    }

    @Override
    public void stop(String id) {
        coordinator.stop(id);
    }

    @Override
    public void tick() {
        EventSystem.tick();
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
