package com.ua.part3_intermediate.dropwhile;

import java.util.stream.Stream;

/**
 * Частина 3. dropWhile() (Java 9+) — пропускає елементи, поки Predicate true,
 * потім повертає залишок потоку.
 */
public class DropWhileExample {

    public static void main(String[] args) {
        Stream.of(1, 2, 3, 4, 2, 5)
                .dropWhile(x -> x < 3)
                .forEach(System.out::println); // 3 4 2 5
    }
}
