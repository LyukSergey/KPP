package com.ua.part2_create.arrays;

import java.util.Arrays;
import java.util.stream.Stream;

/**
 * Частина 2. Arrays.stream() — створює потік з існуючого масиву.
 */
public class ArraysStreamExample {

    public static void main(String[] args) {
        Integer[] array = new Integer[]{1, 2, 3, 4, 5};
        Stream<Integer> stream = Arrays.stream(array);
        System.out.println("Size: " + stream.count()); // Size: 5
    }
}
