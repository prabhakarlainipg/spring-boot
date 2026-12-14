package com.core.java.concurrency;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VirtualThreadBenchMark {

    public static void main(String[] args) {
        int tasks =10000;
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        long start = System.currentTimeMillis();
        try{
            CountDownLatch latch  = new CountDownLatch(tasks);
            for(int i=0; i<tasks; i++){
                executor.submit(()->{
                    try {
                        Thread.sleep(500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }finally {
                        latch.countDown();
                    }
                });
            }
            latch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            executor.shutdown();
        }


        long end = System.currentTimeMillis();

        System.out.println(
                "Execution time: " + (end - start) + " ms"
        );

    }
}
