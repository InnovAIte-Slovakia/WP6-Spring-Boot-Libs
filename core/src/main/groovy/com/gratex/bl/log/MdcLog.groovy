package com.gratex.bl.log

import ch.qos.logback.classic.Level
import groovy.transform.CompileStatic
import org.slf4j.MDC

@CompileStatic
class MdcLog {
    static final String methodId = 'methodId'
    static final String userId = 'userId'
    static final String transactionId = 'transactionId'
    static final String clientCallId = "clientCallId"
    static final String serverCallId = "serverCallId"
    static final String correlationId = "correlationId"

    static void setMethodId(String mid){
        MDC.put(methodId, mid)
    }

    static void setTransactionId(String tid){
        MDC.put(transactionId, tid)
    }

    static void setUserId(String uid){
        MDC.put(userId, uid)
    }

    static void setClientCallId(String cid){
        MDC.put(clientCallId, cid)
    }

    static void setServerCallId(String sid){
        MDC.put(serverCallId, sid)
    }

    static String clientCallId(){
        MDC.get(clientCallId)
    }

    static String transactionId(){
        MDC.get(transactionId)
    }

    static String serverCallId(){
        MDC.get(serverCallId)
    }

    static void setCorrelationId(String cid){
        MDC.put(correlationId, cid)
    }

    static String correlationId(){
        MDC.get(correlationId)
    }

    private final static ThreadLocal<Level> level = new ThreadLocal<>()

/*    static <T> T withLogLevel(Level l, Supplier<T> fn){
        def act = level.get()
        level.set(l)
        try{
            fn.get()
        }finally {
            if(act == null) level.remove()
            else level.set(act)
        }
    }*/

    static Level level(){
        def l = level.get()
        if(l == null) level.remove()
        l
    }

    static <T> T with(Level l, Closure<T> f){
        try {
            level.set(l)
            f.call()
        }finally {
            level.remove()
        }
    }

    static void clear() {
        level.remove()

        MDC.remove(userId)
        MDC.remove(clientCallId)
        MDC.remove(serverCallId)
        MDC.remove(transactionId)
        MDC.remove(correlationId)
        MDC.remove(methodId)
    }

}
