package com.core.java.java.strings.problems;

import java.util.LinkedHashSet;
import java.util.Set;

public class RemoveDuplicates {
    public static void main(String[] args) {
        System.out.println(removeDuplicates("programming"));
    }

    private static String removeDuplicates(String s) {

        Set<Character> w = new LinkedHashSet<>();
        for (Character c : s.toCharArray()){
            w.add(c);
        }
        StringBuilder result = new StringBuilder();

        for(Character c : w){
            result.append(c);
        }

        return result.toString();
    }
}
