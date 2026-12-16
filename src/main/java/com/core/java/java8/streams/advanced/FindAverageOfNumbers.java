package com.core.java.java8.streams.advanced;

import java.util.Arrays;
import java.util.List;

public class FindAverageOfNumbers {
    public static void main(String[] args) {
        List<Integer> numbers =
                Arrays.asList(10, 20, 30, 40);

        Double avg = numbers.stream()
                .mapToInt(Integer::intValue)
                .average().orElse(0.0);

        System.out.println(avg);

    }
}
