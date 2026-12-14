package com.core.java.concurrency;

public class RaceConditionDemo {
    public static int count =0;
    public static void main(String[] args) throws InterruptedException {

        Thread threadA = new Thread(()->{
            for(int i=0;i<10000;i++){
                count++; // read count, add 1, write count
            }
        });
        Thread threadB = new Thread(()->{
            for(int i=0;i<10000;i++){
                count++;
            }
        });

        threadA.start();
        threadB.start();

        threadA.join();
        threadB.join();

        System.out.println(count);

    }
}
