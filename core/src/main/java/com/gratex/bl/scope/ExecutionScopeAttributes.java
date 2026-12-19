package com.gratex.bl.scope;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Thread scope attributes.
 */
public class ExecutionScopeAttributes {
    private static final Logger LOGGER = LoggerFactory.getLogger(ExecutionScopeAttributes.class);

    final String nm;

    public ExecutionScopeAttributes() {
        nm = Thread.currentThread().getName()+"["+Thread.currentThread().getId()+"]";
//		System.err.println("create "+nm);
//		new Exception().printStackTrace();
    }

    protected final Map<String, Object> hBeans = new HashMap<String, Object>();
    protected final Map<String, Runnable> hRequestDestructionCallbacks = new LinkedHashMap<String, Runnable>();

    /**
     * Gets bean <code>Map</code>.
     */
    protected final Map<String, Object> getBeanMap() {
        return hBeans;
    }

    /**
     * Register the given callback as to be executed after request completion.
     *
     * @param   name        The name of the bean.
     * @param   callback    The callback of the bean to be executed for destruction.
     */
    protected final void registerRequestDestructionCallback(String name, Runnable callback) {
        Assert.notNull(name, "Name must not be null");
        Assert.notNull(callback, "Callback must not be null");
        hRequestDestructionCallbacks.put(name, callback);
    }

    /**
     * Clears beans and processes all bean destruction callbacks.
     */
    public final void clear() {
        processDestructionCallbacks();
        hBeans.clear();
    }

    public void destroy(String name) {
        Runnable r = hRequestDestructionCallbacks.remove(name);
        if (r != null) r.run();
        hBeans.remove(name);
    }

    /**
     * Processes all bean destruction callbacks.
     */
    private void processDestructionCallbacks() {
        for (String name : hRequestDestructionCallbacks.keySet()) {
            Runnable callback = hRequestDestructionCallbacks.get(name);
            try{
                callback.run();
            }catch (Exception exc){
                LOGGER.error(exc.getMessage(), exc);
            }
        }
        hRequestDestructionCallbacks.clear();
    }

    @Override
    public String toString() {
        return "ExecutionScopeAttributes(" + nm + ")";
    }

}
