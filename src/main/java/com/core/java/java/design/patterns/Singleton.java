package com.core.java.java.design.patterns;

//Bill Pugh Singleton Implementation
//Lazy initialization ✅
//Thread safety ✅
//No synchronization overhead ✅
//Cleaner code ✅


//REAL TIME USAGES
//Cache Manager
//Configuration Manager
//Logger

public class Singleton {

    //The constructor initializes an already allocated object.
    private Singleton(){
        // super(); // Java automatically inserts super() as the first statement if you don't write
        System.out.println("Object is creating");
    }

    //JVM guarantees:
    //Class initialization is synchronized.
    //JVM loads and initializes Holder.
    //JVM initialization rule: A class is initialized only once per ClassLoader.
    private static class Holder {
        //Static variables are initialized during class initialization.
        private static final Singleton INSTANCE  = new Singleton();
    }

    public static Singleton getInstance(){
        Singleton s =  Holder.INSTANCE;
        System.out.println("Returning Object");
        return s;
    }
}

