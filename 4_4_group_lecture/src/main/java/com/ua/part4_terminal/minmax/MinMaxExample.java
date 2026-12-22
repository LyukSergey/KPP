package com.ua.part4_terminal.minmax;

import java.util.stream.Stream;

/**
 * Частина 4. min() / max() — пошук мінімального/максимального елемента за компаратором.
 * Повертають Optional.
 */
public class MinMaxExample {

    public static void main(String[] args) {
        Stream<Integer> stream = Stream.of(1, 2, 3, 4, 5);
        int minimum = stream.min((a, b) -> Integer.compare(a, b)).get();
        System.out.println("Minimum: " + minimum); // 1

        stream = Stream.of(1, 2, 3, 4, 5);
        int maximum = stream.max(Integer::compare).get();
        System.out.println("Maximum: " + maximum); // 5
    }
}
