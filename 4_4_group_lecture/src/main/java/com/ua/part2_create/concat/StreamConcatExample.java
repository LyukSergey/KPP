package com.ua.part2_create.concat;

import java.util.stream.Stream;

/**
 * Частина 2. Stream.concat() — з'єднує два потоки в один.
 */
public class StreamConcatExample {

    public static void main(String[] args) {
        Stream<Integer> stream1 = Stream.of(1, 2, 3);
        Stream<Integer> stream2 = Stream.of(4, 5);
        Stream<Integer> stream3 = Stream.concat(stream1, stream2);
        System.out.println("Elements of concatenated stream");
        stream3.forEach(System.out::println);
    }
}
