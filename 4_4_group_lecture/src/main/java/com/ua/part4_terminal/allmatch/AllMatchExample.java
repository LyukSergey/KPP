package com.ua.part4_terminal.allmatch;

import java.util.stream.Stream;

/**
 * Частина 4. allMatch() — true, якщо всі елементи задовольняють Predicate.
 */
public class AllMatchExample {

    public static void main(String[] args) {
        boolean result1 = Stream.of(1, 2, 3, 4, 5).allMatch(x -> x <= 7); // true
        boolean result2 = Stream.of(1, 2, 3, 4, 5).allMatch(x -> x < 3);  // false
        System.out.println(result1);
        System.out.println(result2);
    }
}
