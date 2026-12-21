package com.ua.part_3_3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class Task3 {

    public static void main(String[] args) {
        List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        Predicate<Integer> isEven = n -> n % 2 == 0;
        Predicate<Integer> isMoreThanFive = n -> n > 5;

        // 1. Логічне І (парні ТА більше 5) -> [6, 8, 10]
        List<Integer> andResult = filter(numbers, isEven.and(isMoreThanFive));
        System.out.println("AND: " + andResult);

        // 2. Логічне АБО (парні АБО більше 5) -> [2, 4, 6, 7, 8, 9, 10]
        List<Integer> orResult = filter(numbers, isEven.or(isMoreThanFive));
        System.out.println("OR:  " + orResult);

        // 3. Заперечення (непарні) -> [1, 3, 5, 7, 9]
        List<Integer> notEven = filter(numbers, isEven.negate());
        System.out.println("NOT: " + notEven);
    }

    // Допоміжний метод (функція вищого порядку!)
    static List<Integer> filter(List<Integer> list, Predicate<Integer> condition) {
        List<Integer> result = new ArrayList<>();
        for (Integer num : list) {
            if (condition.test(num)) {
                result.add(num);
            }
        }
        return result;
    }

}
