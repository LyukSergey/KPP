package com.ua.part2_create.of;

import java.util.stream.Stream;

/**
 * Частина 2. Stream.of() — створює потік з одного або кількох заданих значень.
 */
public class StreamOfExample {

    public static void main(String[] args) {
        Stream<Integer> stream1 = Stream.of(1);
        System.out.println("Size of Stream1: " + stream1.count()); // 1

        Stream<Integer> stream2 = Stream.of(1, 2, 3);
        System.out.println("Size of Stream2: " + stream2.count()); // 3
    }
}
