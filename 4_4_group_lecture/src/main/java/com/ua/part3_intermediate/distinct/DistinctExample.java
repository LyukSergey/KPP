package com.ua.part3_intermediate.distinct;

import com.ua.model.Person;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 3. distinct() — видаляє дублікати (для об'єктів через equals/hashCode).
 */
public class DistinctExample {

    public static void main(String[] args) {
        final List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2, 2, 3));
        final List<Integer> ans = list.stream()
                .distinct()
                .collect(Collectors.toList());
        System.out.println(ans); // [1, 2, 3]

        long unique = Stream.of(
                        new Person(10, "Duke", "Lambert"),
                        new Person(37, "Lisa", "Dark"),
                        new Person(28, "Steve", "Harris"),
                        new Person(28, "Steve", "Harris"))
                .distinct()
                .count();
        System.out.println(unique); // 3
    }
}
