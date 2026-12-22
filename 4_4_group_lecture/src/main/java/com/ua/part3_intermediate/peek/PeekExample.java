package com.ua.part3_intermediate.peek;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 3. peek() — виконує дію над кожним елементом, повертаючи той самий потік.
 * Корисно для налагодження між проміжними операціями.
 */
public class PeekExample {

    public static void main(String[] args) {
        // Example 1
        final List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));
        final List<Integer> ans = list.stream()
                .filter(value -> value % 2 == 0)
                .peek(value -> System.out.println("Filtered " + value))
                .map(value -> value * 10)
                .collect(Collectors.toList());
        System.out.println(Arrays.toString(ans.toArray()));

        System.out.println("---");

        // Example 2: поелементне проходження конвеєра
        Stream.of(0, 3, 0, 0, 5)
                .peek(x -> System.out.format("before distinct: %d%n", x))
                .distinct()
                .peek(x -> System.out.format("after distinct: %d%n", x))
                .map(x -> x * x)
                .forEach(x -> System.out.format("after map: %d%n", x));
    }
}
