package com.ua.part3_intermediate.filter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Частина 3. filter() — залишає елементи, які задовольняють Predicate.
 */
public class FilterExample {

    public static void main(String[] args) {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3, 4, 5));

        list.stream()
                .filter(x -> x % 2 == 0)
                .forEach(System.out::println); // 2, 4

        list.stream()
                .filter(x -> x > 3)
                .forEach(x -> System.out.print(x + " ")); // 4 5
        System.out.println();
    }
}
