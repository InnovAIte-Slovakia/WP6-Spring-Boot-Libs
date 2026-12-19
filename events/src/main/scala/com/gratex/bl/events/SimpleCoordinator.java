package com.gratex.bl.events;

import com.gratex.bl.interfaces.cron.CronCoordinator;
import com.gratex.bl.interfaces.cron.CronTask;
import com.gratex.bl.interfaces.cron.RunInfo;
import com.gratex.bl.scope.ExecutionScopeRunnable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;

//@Component
//@ConditionalOnMissingBean(CronCoordinator.class)
public class SimpleCoordinator implements CronCoordinator {

    @Override
    public CronTask register(String id, Runnable run) {
        return new SimpleTask(this, id, run);
    }

    private static class RunInstance{
        final SimpleTask task;

        public RunInstance(SimpleTask task) {
            this.task = task;
        }

        final long start = System.currentTimeMillis();
        final Thread thread = Thread.currentThread();
    }

    private final Map<String, RunInstance> running = new HashMap<>();

    synchronized Boolean tryRun(SimpleTask t){
        RunInstance r = running.get(t.id());
        if(r == null){
            running.put(t.id(), new RunInstance(t));
            return true;
        }else if(Thread.currentThread().equals(r.thread)){
            return null;
        }
        return false;
    }

    public synchronized void close(SimpleTask t){
        running.remove(t.id());
    }

    @Override
    public synchronized Set<RunInfo> running() {
        HashSet<RunInfo> s = new HashSet<>(running.size());
        for(Map.Entry<String, RunInstance> e : running.entrySet()){
            s.add(new RunInfo(e.getKey(), e.getValue().start, e.getValue().thread));
        }
        return s;
    }

    @Override
    public synchronized void stop(String id) {
        RunInstance i = running.get(id);
        if(i != null){
            try {
                i.task.stop();
            }finally {
                try {
                    if (i.thread.isInterrupted()) {
                        i.thread.stop();
                    }
                }finally {
                    i.thread.interrupt();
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
