package com.core.java.java.strings.problems;

import java.util.LinkedHashMap;
import java.util.Map;

public class FirstUniqueCharacter {
    public static void main(String[] args) {
        System.out.println(firstUniqueCharacter("abcabdfc"));
    }

    private static char firstUniqueCharacter(String s) {
        Map<Character, Integer> charCounts =  new LinkedHashMap<>();
        for(Character c : s.toCharArray()){
                charCounts.put(c, charCounts.getOrDefault(c,0)+1);
        }
        for(Map.Entry<Character, Integer> entry : charCounts.entrySet()){
            if(entry.getValue()==1) return entry.getKey();
        }
        return 0;
    }
}
