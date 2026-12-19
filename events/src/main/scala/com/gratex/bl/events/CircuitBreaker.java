package com.gratex.bl.events;

import com.gratex.bl.events.handler.CircularQueue;
import com.gratex.bl.exception.FrameworkException;
import com.gratex.bl.exception.code.InfrastructureExceptions;
import com.gratex.bl.interfaces.events.EventRef;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class CircuitBreaker {
    public enum Test{
        Accept, AcceptNext, Skip, SkipAll
    }

    final static Logger LOGGER =  LoggerFactory.getLogger(CircuitBreaker.class);

    protected final CircularQueue circularQueue = new CircularQueue(100);
    // private final IntCounter count =  Metrics.intCounter("events-count");
/*    private final IntCounter successCount =
    private final IntCounter failCount =  ObservabilityUtils.intCounter("gdf.event.failed.count");*/
    private final AtomicInteger histogram =  new AtomicInteger();

    public void add(boolean ok, EventRef eventRef, Throwable exc){
        //count.increment();
/*        if(ok)
            successCount.increment();
        else
            failCount.increment();*/

        circularQueue.add(ok);

        Throwable x = exc;

        while (x != null) {
            if(exc instanceof FrameworkException e){
                if(Objects.equals( e.getCode() , InfrastructureExceptions.EVENT_CIRCUIT_BREAKER.getCode() ) ){
                    circularQueue.fill(false);
                    return;
                }
            }
            x = x.getCause();
        }
        
    }

    /** running pocet co sa momentalne vykonava */
    public Test test(int running, EventRef eventRef){
        int exe = concurrentExecutions();
        Test b;

        if(running < exe) b = Test.AcceptNext;
        else if(running == exe) b = Test.Accept;
        else{
            //LOGGER.info("CircuitBreaker skip: "+running+" / "+exe);
            b = Test.SkipAll;
        }
        return b;
    }

    protected final Runtime runtime = Runtime.getRuntime();
    protected final long xmx = runtime.maxMemory();
    protected volatile int cpu2x = 2 * runtime.availableProcessors();

    public boolean memory(){
        long mem = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        return !((((double) mem) / ((double) xmx)) > 0.80d);
    }

    public void setMaxExecutions(int v){
        cpu2x = v;
    }

    public int concurrentExecutions(){
        if(!memory()) return 1;

        int err = circularQueue.errors();
        histogram.set(err);

        if (err >= 50) {
            if (err >= 90){
                LOGGER.warn("Limiting threads 1");
                return 1;
            }
            LOGGER.warn("Limiting threads " + (cpu2x / 2) );
            return cpu2x / 2;
        }
        return cpu2x;
    }

    int sleepTime = 5;

    public void setSleepTime(int t) {
        this.sleepTime = t;
    }

    public Duration waitDuration(EventRef eventRef){
        int err = circularQueue.errors();
        histogram.set(err);

        if (err >= 95){
            if(err == 100){
                LOGGER.warn("Sleeping for " + (sleepTime * 2) + " seconds");
                return Duration.ofSeconds(sleepTime * 2L);
            }
            LOGGER.warn("Sleeping for " + sleepTime + " seconds");
            return Duration.ofSeconds(sleepTime);
        }
        return null;
    }

}
