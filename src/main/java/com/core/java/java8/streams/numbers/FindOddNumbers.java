package com.core.java.java8.streams.numbers;

import java.util.Arrays;

public class FindOddNumbers {
    public static void main(String[] args) {
        Integer[] nums = {1,2,3,4,5,6};
        Arrays.stream(nums).filter(n->n%2!=0).forEach(System.out::println);

    }

}
