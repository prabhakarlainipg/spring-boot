package com.core.java.java8.streams.numbers;

import java.util.Arrays;
import java.util.List;

public class FindNumbersStartingWith1 {
    public static void main(String[] args) {
        Integer[] nums = { 1, 23, 42, 12, 17, 54, 19, 23, 76, 18};
        List<Integer> startingWith1 = Arrays.stream(nums).map(String::valueOf).filter(s -> s.startsWith("1")).
        map(Integer::valueOf).toList();

        System.out.println(startingWith1);
    }
}
