package com.ua.part_2_2;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class OneParamDemo {

    public static void main(String[] args) {
        // Consumer: приймає T, нічого не повертає
        Consumer<String> printer = msg -> System.out.println("[LOG] " + msg);
        printer.accept("Сервер запущено");

        // Function: приймає T, повертає R
        Function<String, Integer> stringLength = s -> s.length();
        System.out.println("Довжина слова 'Java': " + stringLength.apply("Java")); // 4

        // Predicate: приймає T, повертає boolean
        Predicate<Integer> isPositive = n -> n > 0;
        System.out.println("10 додатне? " + isPositive.test(10));  // true
        System.out.println("-5 додатне? " + isPositive.test(-5));  // false
    }
}