package com.ua.part4_terminal.foreach;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Частина 4. forEach() — перебір елементів потоку (для паралельних потоків
 * порядок не гарантується).
 */
public class ForEachExample {

    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4));
        list.stream().forEach(System.out::println); // 1 2 3 4
    }
}
