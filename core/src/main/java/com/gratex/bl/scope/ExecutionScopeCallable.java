package com.gratex.bl.scope;

import com.gratex.bl.exception.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.Callable;

public class ExecutionScopeCallable<T> implements Callable<T> {
    private static final Logger log = LoggerFactory.getLogger(ExecutionScopeRunnable.class);

    private final Callable<T> c;

    public ExecutionScopeCallable() {
        c = null;
    }

    public ExecutionScopeCallable(Callable<T> c) {
        this.c = c;
    }

    @Override
    public T call() throws Exception {
        boolean active = ExecutionScopeContextHolder.init();
        try {
            return doCall();
        } catch (FrameworkException fwExc) {
            log.error("Framework exception thrown in execution scope hints: " + fwExc.getHints(), fwExc);
            throw fwExc;
        } catch ( Throwable exc) {
            log.error("Exception thrown in execution scope ", exc);
            throw exc;
        } finally {
            if(active) {
                ExecutionScopeContextHolder.destroy();
            }
        }
    }

    protected T doCall() throws Exception {
        return c.call();
    }

}
