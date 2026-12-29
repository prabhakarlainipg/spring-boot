package com.core.java.java.strings.problems;

public class SubSequence {

    public static void main(String[] args) {
       String s1 = "abc";

       String s2 = "ahgbhd";

       System.out.println(isSubSequence(s1,s2));
    }

    private static boolean isSubSequence(String s1, String s2) {

        int j=0;
        char[] s = s1.toCharArray();
        for (int i = 0; i < s2.length(); i++) {
            if(s[j] == s2.charAt(i)){
                System.out.println("matched "+s[j]);
                j++;
            }
            if(j==s.length) return true;
        }
        return false;
    }
}
