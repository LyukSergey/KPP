package com.ua.part3_intermediate.limit;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 3. limit() — обмежує кількість елементів потоку.
 */
public class LimitExample {

    public static void main(String[] args) {
        Random random = new Random();
        List<Integer> result = Stream.generate(() -> random.nextInt(20))
                .limit(4)
                .collect(Collectors.toList());

        System.out.println(result); // 4 випадкових числа, напр. [12, 3, 19, 0]
    }
}
