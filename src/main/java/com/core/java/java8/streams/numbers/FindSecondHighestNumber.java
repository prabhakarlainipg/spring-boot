package com.core.java.java8.streams.numbers;

import java.util.Arrays;
import java.util.Comparator;

public class FindSecondHighestNumber {
    public static void main(String[] args) {
        Integer[] nums = {3, 5, 4, 8, 8, 6};
        Integer secondHighestNumber = Arrays.stream(nums)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .skip(1)
                .findFirst().orElse(null);
        System.out.println(secondHighestNumber);
    }
}
