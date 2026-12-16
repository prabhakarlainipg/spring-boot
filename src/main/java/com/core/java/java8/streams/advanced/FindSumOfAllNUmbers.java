package com.core.java.java8.streams.advanced;

import java.util.Arrays;
import java.util.List;

public class FindSumOfAllNUmbers {
    public static void main(String[] args) {
        List<Integer> numbers =
                Arrays.asList(10, 20, 30, 40);

        Integer sum = numbers.stream()
                .mapToInt(Integer::intValue)
                .sum();
        System.out.println(sum);

        Integer sum2 = numbers.stream().reduce(0, Integer::sum);
        System.out.println(sum2);
    }
}
