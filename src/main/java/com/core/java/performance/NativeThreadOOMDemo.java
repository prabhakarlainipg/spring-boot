package com.core.java.performance;

import java.util.ArrayList;
import java.util.List;
//java -Xms64m -Xmx64m `
//com.core.java.performance.NativeThreadOOMDemo
public class NativeThreadOOMDemo {

    public static void main(String[] args)
            throws InterruptedException {

        List<Thread> threads = new ArrayList<>();

        int count = 0;

        while (true) {

            Thread thread = new Thread(() -> {

                try {
                    Thread.sleep(Long.MAX_VALUE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

            });

            thread.start();

            threads.add(thread);

            count++;

            if (count % 100 == 0) {
                System.out.println(
                        "Threads created: " + count
                );
            }
        }
    }
}