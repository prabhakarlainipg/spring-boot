package com.core.java.java.strings.problems;

public class RotationCheck {
    public static void main(String[] args) {
        System.out.println(isRotation("abcde", "deabc"));
    }

    private static boolean isRotation(String s, String t) {
        if(s.length()!=t.length()) return  false;
        return (s + s).contains(t);
    }
}
