package com.core.java.java.interview;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class MinimalSubArray {
    public static void main(String[] args) {
        Integer[] ar = {2,2,2};
        List<Integer> output = minimalSubSet(ar);

        System.out.println(output);
    }

    public static List<Integer> minimalSubSet(Integer[] a){
        List<Integer> result = new ArrayList<>();
        Integer sum = Arrays.stream(a).reduce(0, Integer::sum);
        System.out.println(sum);

        List<Integer> descOrder = Arrays.stream(a).sorted(Comparator.reverseOrder()).toList();
        System.out.println(descOrder);

        int sofarSum =0;
        for(Integer i : descOrder){
            if(sofarSum>sum-sofarSum){
                return  result;
            }else{
                sofarSum+=i;
                result.add(i);
            }
        }

        return  result;
    }
}
