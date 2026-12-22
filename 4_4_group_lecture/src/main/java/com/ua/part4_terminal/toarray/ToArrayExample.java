package com.ua.part4_terminal.toarray;

import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Частина 4. toArray() — повертає масив з усіма елементами потоку.
 */
public class ToArrayExample {

    public static void main(String[] args) {
        // Example 1: Stream<String> -> String[]
        String lines = "I Love Java 8 Stream!";
        String[] result = Arrays.stream(lines.split("\\s+"))
                .map(String::toUpperCase)
                .toArray(String[]::new);
        for (String s : result) {
            System.out.println(s);
        }

        System.out.println("---");

        // Example 2: примітивні масиви
        int[] stream1 = IntStream.rangeClosed(1, 5).toArray();
        System.out.println(Arrays.toString(stream1)); // [1, 2, 3, 4, 5]

        Stream<Integer> stream2 = Stream.of(1, 2, 3, 4, 5);
        int[] result2 = stream2.mapToInt(x -> x).toArray();
        System.out.println(Arrays.toString(result2)); // [1, 2, 3, 4, 5]

        int[] arr = IntStream.iterate(1, x -> x + 2)
                .limit(5)
                .toArray();
        System.out.println(Arrays.toString(arr)); // [1, 3, 5, 7, 9]
    }
}
