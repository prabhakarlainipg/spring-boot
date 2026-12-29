package com.core.java.java.strings.problems;

public class CountVowels {

    public static void main(String[] args) {
        System.out.println(countVowels("abcde"));
        System.out.println(countVowelsUsingStream("abcde"));
        System.out.println(countVowelsUsingForEach("abcde"));
    }

    private static int countVowelsUsingForEach(String s) {
        int count = 0;
        for(char c : s.toCharArray()){
            if("aeiou".indexOf(c)!=-1) count++;
        }
        return count;
    }

    private static long countVowelsUsingStream(String s) {
        return s.chars().filter(ch -> "aeiou".indexOf(ch) !=-1).count();
    }

    private static int countVowels(String s) {
        int count=0;
        for (int i = 0; i < s.length(); i++) {
            if(s.charAt(i)=='a' || s.charAt(i)=='e' || s.charAt(i)=='i' || s.charAt(i)=='o' || s.charAt(i)=='u' ) count++;
        }
        return  count;
    }
}
