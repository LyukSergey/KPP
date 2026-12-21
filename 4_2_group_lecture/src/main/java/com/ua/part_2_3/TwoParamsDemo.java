package com.ua.part_2_3;

import java.util.function.BiFunction;
import java.util.function.BinaryOperator;

public class TwoParamsDemo {

    public static void main(String[] args) {
        // BiFunction: приймає T і U, повертає R (типи можуть бути різними)
        BiFunction<String, Integer, String> repeat = (word, count) -> word.repeat(count);
        System.out.println(repeat.apply("Ha", 3)); // HaHaHa

        // BinaryOperator: обидва параметри і результат одного типу T
        BinaryOperator<Integer> max = (a, b) -> a > b ? a : b;
        System.out.println("Максимум з (7, 12): " + max.apply(7, 12)); // 12
    }
}
