package com.ua.part_4_1;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class HigherOrderDemo {

    public static void main(String[] args) {
        List<String> words = new ArrayList<>(List.of("Java", "Lambda", "API", "Stream"));

        // 1. Приймає функцію (Comparator) як параметр
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        words.sort(byLength);
        System.out.println("За довжиною: " + words);

        // 2. Повертає функцію (Comparator) як результат
        Comparator<String> reversedByLength = reverse(byLength);
        words.sort(reversedByLength);
        System.out.println("У зворотному порядку: " + words);

        // 3. Фабрика функцій: створює множник на потрібне число
        Function<Integer, Integer> times2 = makeMultiplier(2);
        Function<Integer, Integer> times10 = makeMultiplier(10);
        System.out.println("5 * 2 = " + times2.apply(5));   // 10
        System.out.println("5 * 10 = " + times10.apply(5)); // 50
    }

    // Повертає новий Comparator, який інвертує переданий
    static <T> Comparator<T> reverse(Comparator<T> comparator) {
        return (a, b) -> comparator.compare(b, a);
    }

    // Повертає нову Function
    static Function<Integer, Integer> makeMultiplier(int factor) {
        return x -> x * factor;
    }

}
