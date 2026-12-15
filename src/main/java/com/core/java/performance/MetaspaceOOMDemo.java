package com.core.java.performance;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;



//java -Xms64m -Xmx256m `
//-XX:MaxMetaspaceSize=32m `
//com.core.java.performance.MetaspaceOOMDemo

public class MetaspaceOOMDemo {

    static List<ClassLoader> loaders = new ArrayList<>();

    public static void main(String[] args) throws Exception {

        String className = "com.core.java.performance.Employee";

        String resource = "/com/core/java/performance/Employee.class";

        byte[] classBytes;

        try (InputStream input =
                     MetaspaceOOMDemo.class.getResourceAsStream(resource)) {

            if (input == null) {
                throw new IllegalStateException("Employee.class not found");
            }

            classBytes = input.readAllBytes();
        }

        int count = 0;

        while (true) {

            ClassLoader loader = new ClassLoader(null) {

                Class<?> loadEmployee() {
                    return defineClass(
                            className,
                            classBytes,
                            0,
                            classBytes.length
                    );
                }
            };

            // Define Employee using this ClassLoader
            loader.getClass()
                    .getDeclaredMethod("loadEmployee")
                    .invoke(loader);

            // Keep ClassLoader reachable
            loaders.add(loader);

            count++;

            if (count % 100 == 0) {
                System.out.println("Classes loaded: " + count);
            }
        }
    }
}
