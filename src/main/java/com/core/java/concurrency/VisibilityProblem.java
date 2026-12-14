package com.core.java.concurrency;

public class VisibilityProblem {

    //public static  boolean running = true;

    //FIX Visibility Issues by making it volatile
    public static volatile boolean running = true;
    public static void main(String[] args) throws InterruptedException {

        Thread worker =  new Thread(()->{
            while(running){
                // AS Println method is synchronized,
                // this forces threads to refresh values from main memory
               // System.out.println("RUNNING");
            }
            System.out.println("Stopped");
        });

        worker.start();

        Thread.sleep(20);

        running = false;
        System.out.println("flag updated");


    }
}
