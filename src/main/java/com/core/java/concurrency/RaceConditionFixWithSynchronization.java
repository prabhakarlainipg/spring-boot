package com.core.java.concurrency;

public class RaceConditionFixWithSynchronization {
    public static int count =0;

    public static void main(String[] args) throws InterruptedException {
        Thread threadA = new Thread(()->{
            for(int i=0;i<10000;i++){
                increment();
            }
        });
        Thread threadB = new Thread(()->{
            for(int i=0;i<10000;i++){
                increment();
            }
        });

        threadA.start();
        threadB.start();

        threadA.join();
        threadB.join();

        System.out.println(count);
    }

    private static synchronized void increment() {
        count++;
    }
}
