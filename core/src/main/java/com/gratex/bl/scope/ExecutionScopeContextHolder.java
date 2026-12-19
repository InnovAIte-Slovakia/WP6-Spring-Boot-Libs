package com.gratex.bl.scope;

import com.gratex.bl.database.TransactionSupportContext;
import com.gratex.bl.log.MdcLog;

public final class ExecutionScopeContextHolder {

    private ExecutionScopeContextHolder() {}

    private static final ThreadLocal<ExecutionScopeAttributes> threadScopeAttributesHolder = new ThreadLocal<ExecutionScopeAttributes>();/* {
        @Override
        protected ExecutionScopeAttributes initialValue() {
            return new ExecutionScopeAttributes();
        }
    }; */

    public static boolean init(){
        ExecutionScopeAttributes a = threadScopeAttributesHolder.get();
        if(a == null){
            threadScopeAttributesHolder.set(new ExecutionScopeAttributes());
            return true;
        }
        return false;
    }

    /**
     * Gets current <code>ExecutionScopeAttributes</code>.
     */
    public static ExecutionScopeAttributes currentThreadScopeAttributes() throws IllegalStateException {
        ExecutionScopeAttributes accessor = threadScopeAttributesHolder.get();
        if (accessor == null) {
            throw new IllegalStateException("Bean context is not active for current tread");
        }
        return accessor;
    }

    /** destroy-ne jeden bean */
    public static void destroy(String name) {
        threadScopeAttributesHolder.get().destroy(name);
    }

    public static void destroy() {
        threadScopeAttributesHolder.get().clear();
        threadScopeAttributesHolder.remove();

        MdcLog.clear();
        TransactionSupportContext.destroy();
    }

}
