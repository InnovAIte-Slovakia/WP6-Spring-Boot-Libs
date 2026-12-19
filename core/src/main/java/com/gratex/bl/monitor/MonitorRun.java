package com.gratex.bl.monitor;

import com.gratex.bl.interfaces.TransactionContext;
import com.gratex.bl.interfaces.cron.Stoppable;
import com.gratex.bl.log.MdcLog;
import com.gratex.bl.scope.ExecutionScopeRunnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

//import com.gratex.opentracing.TracerX;
//import com.gratex.opentracing.SpanX;
//import io.opentracing.Scope;
//import io.opentracing.tag.Tags;

public class MonitorRun extends ExecutionScopeRunnable implements Stoppable {
    private static final Logger logger = LoggerFactory.getLogger(MonitorRun.class);

    private static final ConcurrentMap<String, MonitorState> monitorFails = new ConcurrentHashMap<>();
    private static final ConcurrentMap<String, JobState> jobFails = new ConcurrentHashMap<>();

    private static final Object lock = new Object();
    private static final AtomicInteger jobCount = new AtomicInteger();
    private static final AtomicLong lastLogTime = new AtomicLong (System.currentTimeMillis());
    private static final long oneHourInMilis =  60*60*1000;

    private static class MonitorState{
        protected final List<Long> times = new ArrayList<>();

        synchronized boolean checkTime(){
            if(times.isEmpty()) return false;

            long time = System.currentTimeMillis() - times.get(times.size() -1);
            if(times.size() == 1){
                return time < 1000 * 60 * 2;
            }else if(times.size() == 2){
                return time < 1000 * 60 * 5;
            } else {
                return time < 1000 * 60 * 10;
            }
        }

        synchronized boolean done(){
            boolean e = times.isEmpty();
            times.clear();
            return !e;
        }

        synchronized void fail(){
            times.add(System.currentTimeMillis());
            if(times.size() > 3) times.remove(0);
        }
    }

    private static class JobState extends MonitorState{
        private final Set<String> monitors = new HashSet<>();

        private synchronized void unlock(String monitor){
            if(monitors.contains(monitor)){
                times.clear();
            }
        }


        @Override
        synchronized boolean done(){
            boolean e = super.done();

            for (String s : monitors) {
                if(monitorFails.get(s).done()){
                    for(JobState js : jobFails.values()) js.unlock(s);
                }
            }

            return e;
        }

        @Override
        synchronized boolean checkTime() {
            if(super.checkTime()) return true;

            for(String s : monitors){
                if(monitorFails.get(s).checkTime()){
                    return true;
                }
            }

            return false;
        }

        synchronized void fail(String id, Exception exc) {
            super.fail();
            process(id, exc);
        }

        private void process(String jobId, Throwable exc){
            if(exc == null) return;

            if(exc instanceof MonitorException e){

                String id = e.getMonitorId();
                if(monitors.add(id)){
                    logger.info("Job "+jobId+" depends on monitor "+id);
                }

                MonitorState st = monitorFails.computeIfAbsent(id, k -> new MonitorState());
                st.fail();
            }

            process(jobId, exc.getCause());
        }

    }

    private final String id;
    
    
    Supplier<ApplicationContext> context;
    
    public MonitorRun(Supplier<ApplicationContext> context, String id, Runnable run) {
        super(run);
        Objects.requireNonNull(id);
        
        this.context = context;
        this.id = id;
    }


    protected void logJobStat(){

        jobCount.incrementAndGet();
        long currentTime = System.currentTimeMillis();
        long lastTime = lastLogTime.get();
        if ( currentTime - lastTime > oneHourInMilis) { // test for one hour, optimize locking
            synchronized ( lock ) {
                if ( currentTime - lastTime > oneHourInMilis ) { // test for one hour again
                    logger.info("Total jobs executed in last hour : " + jobCount.get());
                    jobCount.set(0);
                    lastLogTime.set(currentTime);
                }
            }
        }
    }

    @Override
    protected void doRun(){
        String serverCallId = UUID.randomUUID().toString();
        MdcLog.setServerCallId(serverCallId);   // clear sa uz robi v ExecutionScopeRunnable
        MdcLog.setCorrelationId(serverCallId);
        
        TransactionContext tctx = context.get().getBean(TransactionContext.class);
        tctx.setCallerName("BatchProcessor#"+id);
        
        logger.info("Job starting "+id);

        JobState s = null;
        //Span span = Metrics.span("monitor-"+id);
        try {
            s = jobFails.get(id);

            if(s != null && s.checkTime()){
                //span.addEvent("Job skip "+id+" due failure");
                return;
            }

            //  ElasticContext.ElasticRequest er = ElasticContext.start(id, "monitorRun");

            logJobStat();
            super.doRun();

            if(s != null) {
                s.done();
            }

            logger.info("Job done "+id);
        } catch (Exception e) {
            logger.error("Job failed "+id+" "+e.getMessage());

            //span.addEvent(e);
            if(s != null) {
                s.fail(id, e);
            }else {
                JobState  st = jobFails.computeIfAbsent(id, k -> new JobState());
                st.fail(id, e);
            }

            /*            if(er != null){
                          Transaction tr = er.get();
                          if(tr != null) tr.captureException(e);
                          }*/

            throw e;
        } /*finally {
            span.end();
        }*/
    }

    @Override
    public void stop() {
        if(target instanceof Stoppable s){
            s.stop();
        }
    }
}
