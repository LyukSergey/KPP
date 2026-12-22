package com.ua.part4_terminal.count;

import java.util.stream.Stream;

/**
 * Частина 4. count() — повертає кількість елементів потоку (long).
 */
public class CountExample {

    public static void main(String[] args) {
        long count = Stream.of(1, 6, 7, 9, 14, 5)
                .filter(x -> x > 3)
                .count();
        System.out.println("Count: " + count); // Count: 5
    }
}
