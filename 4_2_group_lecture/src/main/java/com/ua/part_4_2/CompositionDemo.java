package com.ua.part_4_2;

import java.util.function.Function;

public class CompositionDemo {

    public static void main(String[] args) {
        Function<Integer, Integer> multiplyBy2 = x -> x * 2;
        Function<Integer, Integer> add3 = x -> x + 3;

        // compose: спочатку аргумент (add3), потім основна функція (multiplyBy2)
        // (3 + 3) * 2 = 12
        Function<Integer, Integer> addThenMultiply = multiplyBy2.compose(add3);
        System.out.println("compose: " + addThenMultiply.apply(3)); // 12

        // andThen: спочатку основна функція (multiplyBy2), потім аргумент (add3)
        // (3 * 2) + 3 = 9
        Function<Integer, Integer> multiplyThenAdd = multiplyBy2.andThen(add3);
        System.out.println("andThen: " + multiplyThenAdd.apply(3)); // 9

        // Реальний приклад: пайплайн обробки рядка
        Function<String, String> trim = String::trim;
        Function<String, String> toUpper = String::toUpperCase;
        Function<String, String> addPrefix = s -> "USER: " + s;

        Function<String, String> normalize = trim
                .andThen(toUpper)
                .andThen(addPrefix);

        System.out.println(normalize.apply("  ivan petrenko  ")); // USER: IVAN PETRENKO
    }

}
