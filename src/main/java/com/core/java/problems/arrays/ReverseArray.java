package com.core.java.problems.arrays;

import java.util.Arrays;

public class ReverseArray {
    public static void main(String[] args) {
        Integer[] ar = {1,2,3,4,5};
        int start = 0, end =  ar.length-1;
        while(start<end){
            int temp = ar[start];
            ar[start] = ar[end];
            ar[end] = temp;
            start++;
           end--;
        }
        System.out.println(Arrays.toString(ar));
    }
}
