package com.gratex.bl.events.jmx;

import com.gratex.bl.events.handler.EventQueue;
import com.gratex.bl.events.jmx.beans.BeanAttribute;
import com.gratex.bl.events.jmx.beans.ReflectMBean;
import com.gratex.bl.events.quartz.Quartz;

public class EventJmx extends ReflectMBean {

    @BeanAttribute
    public Integer queued(){
        return EventQueue.queued();
    }


    @BeanAttribute
    public Long lastRun(){
        return Quartz.lastTick();
    }

//    @BeanInvoke
//    public Integer free(){
//        return EventQueue.queueFree();
//    }

//    @BeanInvoke
//    public Long delta(){
//        return EventExecutor.zeroDelta();
//    }

}
