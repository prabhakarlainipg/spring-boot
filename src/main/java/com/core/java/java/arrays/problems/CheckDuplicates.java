package com.core.java.java.arrays.problems;

import java.util.HashSet;
import java.util.Set;

public class CheckDuplicates {
    public static void main(String[] args) {
        System.out.println(checkDuplicates(new Integer[]{1,2,3,1}));
    }

    private static boolean checkDuplicates(Integer[] a) {

        Set<Integer> s = new HashSet<>();
        for(Integer i  : a){
            if(!s.add(i)){
                return true;
            }
        }
        return false;
    }
}
