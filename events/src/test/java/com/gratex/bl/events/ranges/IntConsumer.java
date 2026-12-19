package com.gratex.bl.events.ranges;

import com.gratex.bl.interfaces.cron.Stoppable;
import com.gratex.bl.interfaces.ranges.BatchCoordinator;

import java.util.function.Consumer;

public class IntConsumer implements Consumer<BatchCoordinator<Integer, Object>>, Stoppable {

    final long sleep;

    public IntConsumer(long sleep) {
        this.sleep = sleep;
    }

    @Override
    public void accept(BatchCoordinator<Integer, Object> integer) {
        if(integer.left() % 10 == 1){
            integer.pause();
            System.out.println("pause >> " + Thread.currentThread()+" "+integer);
        }
        System.out.println(">" + Thread.currentThread()+" "+integer);
        if(sleep > 0) {
            try {
                Thread.sleep((int)(sleep * Math.random()));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if(integer.left() % 10 == 1){
            System.out.println("pause << " + Thread.currentThread()+" "+integer);
        }
        System.out.println("<" + Thread.currentThread()+" "+integer);
    }

    @Override
    public void stop() {
    }
}
