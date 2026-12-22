package com.ua.part4_terminal.foreachordered;

import java.util.stream.Stream;

/**
 * Частина 4. forEachOrdered() — як forEach(), але для паралельних потоків
 * гарантує збереження порядку елементів.
 */
public class ForEachOrderedExample {

    public static void main(String[] args) {
        Stream.of("A", "B", "C")
                .parallel()
                .forEach(x -> System.out.println("forEach: " + x));

        Stream.of("A", "B", "C")
                .parallel()
                .forEachOrdered(x -> System.out.println("forEachOrdered: " + x));
    }
}
