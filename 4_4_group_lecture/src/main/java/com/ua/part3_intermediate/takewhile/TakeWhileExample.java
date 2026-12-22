package com.ua.part3_intermediate.takewhile;

import java.util.stream.Stream;

/**
 * Частина 3. takeWhile() (Java 9+) — бере елементи, поки Predicate повертає true.
 */
public class TakeWhileExample {

    public static void main(String[] args) {
        Stream.of(1, 2, 3, 4, 2, 5)
                .takeWhile(x -> x < 3)
                .forEach(System.out::println); // 1 2
    }
}
