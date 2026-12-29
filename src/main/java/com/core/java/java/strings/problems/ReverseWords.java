package com.core.java.java.strings.problems;

public class ReverseWords {

    public static void main(String[] args) {
        System.out.println(reverseWords("the sky is blue"));
    }

    private static String reverseWords(String s) {
        StringBuilder sb = new StringBuilder();
        String[] sArray = s.split(" ");
        for(int i=sArray.length-1; i>=0; i--){
            sb.append(sArray[i]+" ");
        }

        return sb.toString();
    }
}
