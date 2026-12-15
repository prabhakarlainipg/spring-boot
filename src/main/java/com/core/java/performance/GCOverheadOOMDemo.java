package com.core.java.performance;


import java.util.ArrayList;
import java.util.List;
//java -Xms32m -Xmx32m `
//-XX:+UseParallelGC `
//-XX:+UseGCOverheadLimit `
//-Xlog:gc*:file=gc-overhead.log `
//com.core.java.performance.GCOverheadOOMDemo
public class GCOverheadOOMDemo {

    public static void main(String[] args) {

        List<byte[]> list = new ArrayList<>();

        int count = 0;

        while (true) {

            byte[] data = new byte[1024];

            list.add(data);

            count++;

            if (count % 1000 == 0) {
                System.out.println(
                        "Objects created: " + count
                );
            }
        }
    }
}