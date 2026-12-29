package com.core.java.java.strings.problems;

public class LongestPOlindrome {

    public static void main(String[] args) {
        System.out.println(longestPolindrome("abccbf"));
    }

    private static String longestPolindrome(String s) {

        String result ="";

        for(int i=0; i< s.length(); i++){
            String odd =  expandStr(s, i, i);

            String even = expandStr(s, i, i+1);

            if(odd.length()>result.length()){
                result = odd;
            }

            if(even.length()>result.length()){
                result = even;
            }


        }
        return result;
    }

    private static String expandStr(String s, int left, int right) {

        while(left>=0 && right < s.length() && s.charAt(left) == s.charAt(right)){
            left--;
            right++;
        }
        return s.substring(left+1, right);
    }
}
