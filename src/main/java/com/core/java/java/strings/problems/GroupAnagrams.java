package com.core.java.java.strings.problems;

import java.util.*;

public class GroupAnagrams {

    public static void main(String[] args) {


        System.out.println(groupAnagrams(new String[]{"eat", "tea", "tan", "ate", "ant"}));
    }

    private static Collection<List<String>> groupAnagrams(String[] strings) {

        Map<String, List<String>> anagrams =  new HashMap<>();
        for(String word : strings){
            char[] chars = word.toCharArray();
            Arrays.sort(chars);

            String sortedWord = new String(chars);
             if(anagrams.containsKey(sortedWord)){
                 anagrams.get(sortedWord).add(word);
             }else{
                 List<String> list = new ArrayList<>();
                 list.add(word);
                 anagrams.put(sortedWord, list);
             }
            }

        return  anagrams.values();
        
    }


}
