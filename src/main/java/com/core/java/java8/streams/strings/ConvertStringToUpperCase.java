package com.core.java.java8.streams.strings;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ConvertStringToUpperCase {
    public static void main(String[] args) {
        List<String> names =
                Arrays.asList("java", "spring", "kafka");
        List<String> upperNames = names.stream().map(String::toUpperCase)
                .toList();
        System.out.println(upperNames);

    }
}
