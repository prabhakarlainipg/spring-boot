package com.core.java.java8.streams.strings;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class FirstRepeatedCharacter {
    public static void main(String[] args) {
        String s =  "programming";
        Set<Character> set = new LinkedHashSet<>();
        Character firstRepeatedCharacter = s.chars().mapToObj(c->(char)c)
                .filter(c->!set.add(c))
                .findFirst().orElse(null);
        System.out.println(firstRepeatedCharacter);
    }

}
