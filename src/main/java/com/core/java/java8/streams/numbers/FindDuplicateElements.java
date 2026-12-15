package com.core.java.java8.streams.numbers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class FindDuplicateElements {
    public static void main(String[] args) {
        Integer[] nums =  {1, 2, 3, 4, 2, 3, 6, 7, 5, 4};
        Set<Integer> uniqueNums = new HashSet<>();
        Set<Integer> duplicates = Arrays.stream(nums).filter(n->!uniqueNums.add(n)).collect(Collectors.toSet());
        Object[] duplicatesArray = Arrays.stream(nums).filter(n->!uniqueNums.add(n)).toArray();

        System.out.println(duplicates);
        System.out.println(duplicatesArray);
    }
}
