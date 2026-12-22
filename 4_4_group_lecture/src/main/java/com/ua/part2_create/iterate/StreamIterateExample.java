package com.ua.part2_create.iterate;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 2. Stream.iterate() — безкінечний впорядкований потік:
 * seed та UnaryOperator, кожен наступний елемент обчислюється з попереднього.
 */
public class StreamIterateExample {

    public static void main(String[] args) {
        List<Integer> values = Stream.iterate(1, n -> n * 2)
                .limit(5)
                .collect(Collectors.toList());
        values.forEach(System.out::println); // 1 2 4 8 16
    }
}
