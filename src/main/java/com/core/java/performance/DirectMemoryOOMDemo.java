package com.core.java.performance;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;


//java -Xms64m -Xmx64m `
//-XX:MaxDirectMemorySize=32m `
//com.core.java.performance.DirectMemoryOOMDemo
public class DirectMemoryOOMDemo {

    public static void main(String[] args) {

        List<ByteBuffer> buffers =
                new ArrayList<>();

        int count = 0;

        while (true) {

            ByteBuffer buffer =
                    ByteBuffer.allocateDirect(
                            1024 * 1024
                    );

            buffers.add(buffer);

            count++;

            System.out.println(
                    "Direct memory allocated: "
                            + count + " MB"
            );
        }
    }
}