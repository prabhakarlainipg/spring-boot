package com.core.java.java8.streams.strings;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JoinStringsUsingComma {
    public static void main(String[] args) {
        List<String> names =
                Arrays.asList("java", "spring", "kafka");

        String joinedString = names.stream().collect(Collectors.joining(","));
        System.out.println(joinedString);
    }
}
