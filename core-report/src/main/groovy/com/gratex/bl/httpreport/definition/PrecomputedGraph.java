package com.gratex.bl.httpreport.definition;

import com.gratex.bl.interfaces.cron.WorkerPull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class PrecomputedGraph {
    static final Logger LOGGER = LoggerFactory.getLogger(PrecomputedNode.class);

    final List<PrecomputedNode> nodes;
    final WorkerPull workerPull;

    public PrecomputedGraph(List<PrecomputedReport> l, WorkerPull workerPull){
        this.workerPull = workerPull;

        nodes = new ArrayList<>(l.size());
        for(PrecomputedReport r : l) nodes.add(new PrecomputedNode(r, workerPull));

        // build graph
        for(PrecomputedNode n : nodes){
            List<Class <? extends PrecomputedReport>> dl = n.report.dependsOn();
            if(dl == null) continue;

            for(PrecomputedNode m : nodes){
                for(Class <? extends PrecomputedReport> d : dl){
                    if(d.isAssignableFrom(m.report.getClass())){
                        n.dependsOn.add(m);
                        m.notify.add(n);
                    }
                }
            }
        }

        // check cyclic dependency
        for(PrecomputedNode m : nodes) if(m.dependsOn.isEmpty()){
            m.traverse(new LinkedHashSet<PrecomputedNode>(), (s, n) -> {
                LinkedHashSet<PrecomputedNode> y = new LinkedHashSet<>(s);
                if(!y.add(n)) throw new RuntimeException("cyclic dependency "+y+" / "+n);
                return y;
            });
        }

        if(LOGGER.isDebugEnabled()){
            LOGGER.debug("PrecomputedGraph: \n\t"+ toString().replace("\n", "\n\t"));
        }
    }

    @Override
    public String toString() {
        return nodes.stream().map(PrecomputedNode::toString).collect(Collectors.joining("\n"));
    }

    volatile LocalDate postingMonth;
    volatile LocalDate from;
    volatile LocalDate to;

    public Object progress(boolean flat){
        Map<String, Object> m = new HashMap<>();
        m.put("postingMonth", postingMonth);
        m.put("from", from);
        m.put("to", to);
        List<Object> l = new ArrayList<>();
        m.put("nodes", l);
        for (PrecomputedNode n : nodes){
            if(flat){
                l.add(n.progress(flat));
            }else if(n.dependsOn.isEmpty()){
                l.add(n.progress(flat));
            }
        }
        return flat ? l : m;
    }

    public CompletableFuture<Void> run(LocalDate postingMonth, LocalDate from, LocalDate to){
        this.postingMonth = postingMonth;
        this.from = from;
        this.to = to;

        Map<PrecomputedNode, PrecomputedNode.PrecomputedNodeRun> map = new HashMap<>(nodes.size());
        for(PrecomputedNode n : nodes) map.put(n, n.run(postingMonth, from, to));

        for(Map.Entry<PrecomputedNode, PrecomputedNode.PrecomputedNodeRun> e : map.entrySet()){
            for(PrecomputedNode x : e.getKey().notify) e.getValue().notify.add(map.get(x));
        }

        List<CompletableFuture<Void>> l = new ArrayList<>();
        for(PrecomputedNode.PrecomputedNodeRun e : map.values()){
            CompletableFuture<Void> v = e.leaf();
            if(v != null) l.add(v);
        }

        if(LOGGER.isDebugEnabled()){
            String s = map.values().stream().map(PrecomputedNode.PrecomputedNodeRun::toString).collect(Collectors.joining("\n"));
            LOGGER.debug("PrecomputedGraphRun: \n\t"+s.replace("\n", "\n\t"));
        }

        List<PrecomputedNode.PrecomputedNodeRun> lr = new ArrayList<>();
        for(PrecomputedNode.PrecomputedNodeRun e : map.values()){
            if(e.isRoot()) lr.add(e);
        }

        for(PrecomputedNode.PrecomputedNodeRun e : lr){
            e.start(null);
        }

        CompletableFuture<?>[] a = l.toArray(new CompletableFuture[0]);
        return CompletableFuture.allOf(a).whenComplete((unused, throwable) -> PrecomputedGraph.this.to = to);
    }

}
