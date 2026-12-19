package com.gratex.bl.scope;

import com.gratex.bl.exception.FrameworkException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExecutionScopeRunnable implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(ExecutionScopeRunnable.class);

    protected final Runnable target;

    public ExecutionScopeRunnable() {
        target = null;
    }

    public ExecutionScopeRunnable(Runnable target) {
        this.target = target;
    }

    /**
     * Runs <code>Runnable</code> target and
     * then afterword processes thread scope
     * destruction callbacks.
     */
    @Override
    public void run() {
        boolean active = ExecutionScopeContextHolder.init();
        try {
            doRun();
        } catch (FrameworkException fwExc) {
            log.error("Framework exception thrown in execution scope hints: " + fwExc.getHints(), fwExc);
            throw fwExc;
        } catch ( Exception exc) {
            log.error("Exception thrown in execution scope ", exc);
            throw new RuntimeException(exc.getMessage(), exc);
        } catch ( Throwable exc) {
            log.error("Exception thrown in execution scope ", exc);
            throw exc;
        } finally {
            if(active) {
                ExecutionScopeContextHolder.destroy();
            }
        }
    }

    protected void doRun() {
        if (target != null) {
            target.run();
        }
    }

}
