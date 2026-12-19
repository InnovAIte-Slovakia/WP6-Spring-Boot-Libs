package com.gratex.bl.httpreport.definition;

import com.gratex.bl.interfaces.cron.WorkerPull;
import com.gratex.bl.scope.ExecutionScopeRunnable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class PrecomputedNode {
    static final Logger LOGGER = LoggerFactory.getLogger(PrecomputedNode.class);

    public interface TraverseFunc<A, B>{
        A apply(A a, B b);
    }

    <A> void traverse(A a, TraverseFunc<A, PrecomputedNode> f){
        A x = f.apply(a, this);
        for(PrecomputedNode n : notify) n.traverse(x, f);
    }

    final PrecomputedReport report;
    final WorkerPull workerPull;

    public PrecomputedNode(PrecomputedReport report, WorkerPull workerPull) {
        this.report = report;
        this.workerPull = workerPull;
    }

    final List<PrecomputedNode> dependsOn = new ArrayList<>(0);
    final List<PrecomputedNode> notify = new ArrayList<>(0);

    String name(){
        return report.getClass().getSimpleName();
    }

    @Override
    public String toString() {
        String d = dependsOn.stream().map(PrecomputedNode::name).collect(Collectors.joining(" "));
        String f = notify.stream().map(PrecomputedNode::name).collect(Collectors.joining(" "));
        return d +" << "+name()+" >> "+f;
    }

    public class PrecomputedNodeRun {
        final AtomicInteger canRun = new AtomicInteger(dependsOn.size());

        final List<PrecomputedNodeRun> notify = new ArrayList<>(PrecomputedNode.this.notify.size());

        final LocalDate postingMonth;
        final LocalDate from;
        final LocalDate to;

        public PrecomputedNodeRun(LocalDate postingMonth, LocalDate from, LocalDate to) {
            this.postingMonth = postingMonth;
            this.from = from;
            this.to = to;
        }

        String name(){
            return report.getClass().getSimpleName();
        }

        @Override
        public String toString() {
            String f = notify.stream().map(PrecomputedNodeRun::name).collect(Collectors.joining(" "));
            return canRun.get() +" << "+name()+" >> "+f + " | " +leaf;
        }

        public boolean isRoot(){
            return canRun.get() == 0;
        }

        CompletableFuture<Void> leaf = null;
        public CompletableFuture<Void> leaf(){
            if(notify.size() == 0) leaf = new CompletableFuture<>();
            return leaf;
        }

        final Set<Throwable> throwables = new HashSet<>();

        public void dependsOnNotify(Throwable e){
            if(e != null){
                synchronized (throwables){
                    throwables.add(e);
                }
            }
            int i = canRun.decrementAndGet();
            if(i < 0) throw new IllegalStateException("negative dependsOn");
            if(i == 0){
                Throwable ex = null;
                synchronized (throwables){
                    if(throwables.size() > 1){
                        PrecomputedException aggExc = new PrecomputedException(name());
                        for(Throwable t : throwables) aggExc.addSuppressed(t);
                        ex = aggExc;
                    }else if(throwables.size() == 1){
                        ex = throwables.iterator().next();
                    }
                }
                start(ex);
            }
        }

        CompletableFuture<Void> start(Throwable e){
            return workerPull.submit(new ExecutionScopeRunnable(){
                @Override
                protected void doRun() {
                    Throwable cfe = e;
                    try {
                        if(e == null) {
                            long t = System.currentTimeMillis();
                            LOGGER.info("Cube started "+name()+" <"+from+","+to+">");
                            PrecomputedNode.this.from = from;
                            PrecomputedNode.this.status = "started";
                            report.precompute(postingMonth, from, to);
                            LOGGER.info("Cube finished "+name()+" <"+from+","+to+"> in "+( (System.currentTimeMillis() - t)/1000 ));
                            PrecomputedNode.this.status = "finished";
                            PrecomputedNode.this.to = to;

                            for(PrecomputedNodeRun r : notify) r.dependsOnNotify(null);
                        }else{
                            for(PrecomputedNodeRun r : notify) r.dependsOnNotify(e);
                        }
                    }catch (Throwable exc){
                        cfe = exc;
                        LOGGER.error(report.getClass()+" / "+exc.getMessage(), exc);
                        for(PrecomputedNodeRun r : notify) r.dependsOnNotify(exc);
                    }

                    if(leaf != null){
                        if(cfe == null){
                            leaf.complete(null);
                        }else {
                            leaf.completeExceptionally(cfe);
                        }
                    }
                }
            });
        }

    }

    volatile String status;

    volatile LocalDate from;
    volatile LocalDate to;

    public Map<String, Object> progress(boolean flat){
        Map<String, Object> m = new HashMap<>();
        m.put("name", name());
        m.put("from", from);
        m.put("to", to);
        m.put("status", status);
        m.put("report", report instanceof Report);
        if(!flat) {
            List<Object> l = new ArrayList<>();
            m.put("nodes", l);
            for (PrecomputedNode n : notify) l.add(n.progress(flat));
        }
        return m;
    }

    public PrecomputedNodeRun run(LocalDate postingMonth, LocalDate from, LocalDate to){
        PrecomputedNode.this.status = "waiting";
        return new PrecomputedNodeRun(postingMonth, from, to);
    }

}
