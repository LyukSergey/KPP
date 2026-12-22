package com.ua.part2_create.empty;

import java.util.stream.Stream;

/**
 * Частина 2. Stream.empty() — створює порожній потік (0 елементів).
 */
public class StreamEmptyExample {

    public static void main(String[] args) {
        Stream<Integer> stream = Stream.empty();
        System.out.println(stream.count()); // 0
    }
}
