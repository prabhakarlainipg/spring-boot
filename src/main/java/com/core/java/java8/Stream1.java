package com.core.java.java8;

import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;


@Slf4j
public class Stream1 {
    public static void main(String[] args) {
        int[] ar = new int[]{1,2,3,4,5};
        Integer[] ar2 = {12, 3, 4, 9};
        Integer[] ar1 = new Integer[]{2,3, 4,5};/*
        for (int i : ar) {
            System.out.println(i);
        }
        for (int i = 0; i < ar1.length; i++) {
            System.out.println(ar1[i]);

        }*/

        List<Integer> evenElements = Arrays.stream(ar).boxed().filter(a->a%2==0).toList();
        System.out.println(evenElements);
       Arrays.stream(ar).
               filter(a -> a%2==0).forEach(System.out::println);

       Arrays.asList(ar2).stream().forEach(System.out::println);
    }
}
