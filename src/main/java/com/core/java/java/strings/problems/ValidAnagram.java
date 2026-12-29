package com.core.java.java.strings.problems;

import java.util.LinkedHashMap;
import java.util.Map;

public class ValidAnagram {
    public static void main(String[] args) {
        System.out.println(isValidAnagram("anagram", "nagsram"));
    }

    private static boolean isValidAnagram(String s, String t) {

        if(s.length()!=t.length()) return false;
        Map<Character, Integer> countMap  = new LinkedHashMap<>();
        for(char c : s.toCharArray()){
            if(countMap.containsKey(c)){
                countMap.put(c, countMap.get(c)+1);
            }else{
                countMap.put(c, 1);
            }
        }

        for(char c : t.toCharArray()){
            if(countMap.containsKey(c) && countMap.get(c)>0){
                countMap.put(c, countMap.get(c)-1);
            }else{
               return false;
            }

        }
 return true;

    }
}
