package com.core.java.concurrency;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CompletableFutureDemo {
    public static void main(String[] args) {
        ExecutorService executor =
                Executors.newFixedThreadPool(2);
        CompletableFuture<String> cf = CompletableFuture.supplyAsync(()->{
            System.out.println("Supply Async using "+Thread.currentThread().getName());
            return "Prabhakar";
        }).thenApply(str -> { // dependent transformation
            System.out.println("Transforming Result using "+Thread.currentThread().getName());
            return str+" Laini";
        }).thenApplyAsync(s -> { // run dependent transformation asynchronously
            System.out.println("Transforming Result using "+Thread.currentThread().getName());
            return s+" Mardi";
        }, executor).whenComplete((r, e)->{ // observes the completion
            System.out.println("Task Completed");
        });

        System.out.println("Main Thread Continues");
        String cfReturn = cf.join();
        System.out.println(cfReturn);
        CompletableFuture<Void> future =
                CompletableFuture.runAsync(() -> {

                    System.out.println("Sending email");

                });

        future.join();

    }
}
