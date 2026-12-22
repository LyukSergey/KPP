package com.ua.part4_terminal.average;

import java.util.stream.IntStream;

/**
 * Частина 4. average() (тільки примітивні потоки) — повертає OptionalDouble
 * із середнім арифметичним елементів.
 */
public class AverageExample {

    public static void main(String[] args) {
        double result = IntStream.range(2, 16)
                .average()
                .getAsDouble(); // 8.5
        System.out.println(result);
    }
}
