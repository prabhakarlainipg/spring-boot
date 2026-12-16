package com.core.java.java8.streams.strings;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CountOccurancesOfEachWord {
    public static void main(String[] args) {
        String sentence = "java spring java kafka  spring java";
        Map<String, Long> wordOccurances = Arrays.stream(sentence.split("\\s+"))
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        System.out.println(wordOccurances);
    }
}
