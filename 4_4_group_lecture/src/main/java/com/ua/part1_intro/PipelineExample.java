package com.ua.part1_intro;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 1. Конвеєр Stream: джерело -> проміжна операція -> термінальна операція.
 */
public class PipelineExample {

    public static void main(String[] args) {
        List<Integer> list = Stream.of(1, 2, 3, 4, 5) // Stream source
                .filter(x -> x % 2 == 0)               // Intermediate operation
                .collect(Collectors.toList());         // Terminal operation

        System.out.println(list); // [2, 4]
    }
}
