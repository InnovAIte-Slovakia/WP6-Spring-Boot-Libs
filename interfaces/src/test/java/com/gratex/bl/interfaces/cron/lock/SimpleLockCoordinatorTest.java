package com.gratex.bl.interfaces.cron.lock;

import com.gratex.bl.interfaces.cron.Lock;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

public class SimpleLockCoordinatorTest {

    @Test
    public void test01(){
        SimpleLockCoordinator c = new SimpleLockCoordinator();

        final AtomicInteger i = new AtomicInteger();

        new Thread(() -> {
            Lock abc = c.getLock("abc");

            if(abc.tryLock()){
                i.incrementAndGet();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }finally {
                    abc.unlock();
                }
            }

        }).start();

        new Thread(() -> {
            Lock abc = c.getLock("abc");
            if(abc.tryLock()){
                i.incrementAndGet();
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }finally {
                    abc.unlock();
                }
            }
        }).start();

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        Lock abc = c.getLock("abc");

        if(abc.tryLock()){
            i.incrementAndGet();
        }

        Assertions.assertEquals(i.get(), 2);

    }

}
