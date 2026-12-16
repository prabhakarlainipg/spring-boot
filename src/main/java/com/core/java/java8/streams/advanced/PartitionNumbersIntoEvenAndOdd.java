package com.core.java.java8.streams.advanced;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PartitionNumbersIntoEvenAndOdd {
    public static void main(String[] args) {
        List<Integer> nums = List.of(1,2,3,4,5,6,7,8,9,10);
        Map<Boolean, List<Integer>> evenOdds = nums.stream()
                                        .collect(Collectors.partitioningBy(n->n%2==0));
        System.out.println(evenOdds);
    }
}
