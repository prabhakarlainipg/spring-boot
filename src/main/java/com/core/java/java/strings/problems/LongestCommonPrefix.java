package com.core.java.java.strings.problems;

public class LongestCommonPrefix {
    public static void main(String[] args) {

        System.out.println(longestCommonPrefix(new String[]{"flower", "flow", "flight", "flabha"}));
    }

    private static String longestCommonPrefix(String[] strings) {
        String longestCommonPrefix = strings[0];
        for(int i=1; i< strings.length; i++){
            while(!strings[i].startsWith(longestCommonPrefix)){
                longestCommonPrefix = longestCommonPrefix.substring(0, longestCommonPrefix.length()-1);
                if(longestCommonPrefix.isEmpty()) return "NOT_FOUND";
            }
        }
        return longestCommonPrefix;
    }
}
