package com.core.java.java8.streams.numbers;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class MinMaxSortNumbers {
    public static void main(String[] args) {

        //PRIMITIVE INT
        int[] nums =  { 2, 4, 3, 1, 5};
        int min = Arrays.stream(nums).min().orElse(0);
        System.out.println(min);
        int max = Arrays.stream(nums).max().getAsInt();
        System.out.println(max);
        int[] sortedNums = Arrays.stream(nums).sorted().toArray();
        System.out.println(Arrays.toString(sortedNums));

        //WRAPPER INTEGER

        Integer[] data = { 4, 3, 8, 5, 2};
        Integer minNUmber = Arrays.stream(data).min(Integer::compareTo).orElse(null);
        Integer maxNUmber = Arrays.stream(data).max(Integer::compare).orElse(null);
        List<Integer> sortedData =  Arrays.stream(data).sorted().toList();
        System.out.println(minNUmber);
        System.out.println(maxNUmber);
        System.out.println(sortedData);

        Arrays.stream(data).sorted(Comparator.reverseOrder()).forEach(System.out::println);



    }
}
