package com.gratex.bl.events;

import com.gratex.bl.interfaces.cron.CronTask;
import com.gratex.bl.interfaces.cron.Stoppable;
import com.gratex.bl.interfaces.monitoring.TraceInfo;

public class SimpleTask implements CronTask {

    private final SimpleCoordinator coordinator;
    private final String id;

    @Override
    public String id() {
        return id;
    }

    private final Runnable run;

    SimpleTask(SimpleCoordinator coordinator, String id, Runnable run) {
        this.coordinator = coordinator;
        this.id = id;
        this.run = run;
    }

    private volatile boolean singleton = true;

    @Override
    public CronTask multiple(boolean multiple) {
        singleton = !multiple;
        return this;
    }

    private volatile Long lastRun;

    @Override
    public Long lastRun() {
        return lastRun;
    }

    private volatile Long lastDuration;

    @Override
    public Long lastDuration() {
        return lastDuration;
    }

    @Override
    public void run() {
        if(singleton){
            Boolean r = coordinator.tryRun(this);
            if(r == null || r){
                long t = System.currentTimeMillis();
                lastRun = t;
                try {
                    //  Metrics.withSpan("task-"+id, (s) -> {
                    run.run();
                    //   return null;
                    //  });
                    lastDuration = System.currentTimeMillis() - t;
                } catch (Exception e) {
                    throw new RuntimeException(e.getMessage()+" in "+id, e);
                } finally {
                    if(r != null) {
                        coordinator.close(this);
                        TraceInfo.clearInfo(id);
                    }
                }
            }
        }else{
            long t = System.currentTimeMillis();
            lastRun = t;
            run.run();
            lastDuration = System.currentTimeMillis() - t;
        }
    }

    @Override
    public void stop() {
        if(run instanceof Stoppable s){
            s.stop();
        }
    }
}
