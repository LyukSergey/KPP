package com.ua.part4_terminal.sum;

import java.util.stream.IntStream;
import java.util.stream.LongStream;

/**
 * Частина 4. sum() (тільки примітивні потоки) — сума елементів потоку.
 */
public class SumExample {

    public static void main(String[] args) {
        int result = IntStream.range(2, 16).sum();
        System.out.println(result); // 119

        long result2 = LongStream.range(2, 16).sum();
        System.out.println(result2); // 119
    }
}
