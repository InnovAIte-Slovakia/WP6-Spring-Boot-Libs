package com.gratex.bl.httpreport.definition;

import com.gratex.bl.interfaces.cron.WorkerPull;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GraphTest {

    static abstract class TestReport implements PrecomputedReport{

        @Override
        public List<String> categories() {
            return null;
        }

        abstract void add(List<Class<? extends PrecomputedReport>> l);

        @Override
        public List<Class<? extends PrecomputedReport>> dependsOn() {
            List<Class<? extends PrecomputedReport>> l = new ArrayList<>();
            add(l);
            return l;
        }

        @Override
        public void precompute(LocalDate a, LocalDate from, LocalDate to) {
            try { Thread.sleep(1000 + (int) (250 * Math.random()));
            }catch (Exception e){}
            System.out.println(getClass().getSimpleName()+" "+from+to);
        }
    }

    static class A extends TestReport{
        void add(List<Class<? extends PrecomputedReport>> l) { }

        @Override
        public void precompute(LocalDate a, LocalDate from, LocalDate to) {
            // throw new RuntimeException("error A");
            super.precompute(a, from, to);
        }
    }

    static class B extends TestReport{
        void add(List<Class<? extends PrecomputedReport>> l) {}

        @Override
        public void precompute(LocalDate a, LocalDate from, LocalDate to) {
            // throw new RuntimeException("error B");
            super.precompute(a, from, to);
        }
    }

    static class C extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {
            l.add(A.class); l.add(B.class);
        }
    }

    static class D extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {
            l.add(B.class); l.add(C.class);
        }
    }

    static class E extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {
            l.add(A.class); l.add(C.class);
        }
    }

    static class F extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {
            l.add(E.class); l.add(D.class);
        }
    }
    static class G extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {}
    }

    static class H extends TestReport{
        @Override
        void add(List<Class<? extends PrecomputedReport>> l) {
            l.add(F.class); l.add(A.class);
        }
    }

    @Test
    public void test01(){
        List<PrecomputedReport> l = new ArrayList<>();
        l.add(new A()); l.add(new B()); l.add(new C());
        l.add(new D()); l.add(new E()); l.add(new H());
        l.add(new F()); l.add(new G());

        PrecomputedGraph graph = new PrecomputedGraph(l, new WorkerPull(){

            @Override
            public void submit(Runnable r, boolean beanScope) {
                service.submit(r);
            }

            @Override
            public CompletableFuture<Void> submit(Runnable r) {
                return WorkerPull.super.submit(r);
            }

            final ExecutorService service = Executors.newFixedThreadPool(16);
            @Override
            public ExecutorService executorService() {
                return service;
            }
        });

        CompletableFuture<Void> f =  graph.run(LocalDate.now(), LocalDate.now(), LocalDate.now());
        f.join();
    }

}
