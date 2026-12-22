package com.ua.part3_intermediate.map;

import java.util.stream.Stream;

/**
 * Частина 3. map() — застосовує функцію до кожного елемента (може міняти тип).
 */
public class MapExample {

    public static void main(String[] args) {
        Stream.of("3", "4", "5")
                .map(Integer::parseInt)
                .map(x -> x + 10)
                .forEach(System.out::println); // 13 14 15

        Stream.of("10", "11", "111")
                .map(x -> Integer.parseInt(x, 2))
                .forEach(System.out::println); // 2 3 7

        Stream.of("Glory", "to", "Ukraine")
                .map(String::length)
                .forEach(System.out::println); // 5 2 7
    }
}
