package com.core.java.java8.streams.strings;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FindLongestString {
    public static void main(String[] args) {
        List<String> words =
                Arrays.asList("Java", "SpringBoot", "Kafka", "Microservices");
        String longestString = words.stream()
                        .max(Comparator.comparingInt(String::length)).orElse(null);
        System.out.println(longestString);
    }
}
