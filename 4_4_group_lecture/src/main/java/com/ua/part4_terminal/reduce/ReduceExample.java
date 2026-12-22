package com.ua.part4_terminal.reduce;

import com.ua.model.Person;
import java.util.stream.Stream;

/**
 * Частина 4. reduce() — згортає всі елементи в один результат (напр. суму).
 */
public class ReduceExample {

    public static void main(String[] args) {
        int sum = Stream.of(1, 2, 3, 4, 5)
                .reduce(0, (acc, x) -> acc + x); // sum = 15
        System.out.println(sum);

        int result = Stream.of(
                        new Person(12, "Petro", "Petrenko"),
                        new Person(64, "Ivan", "Ivanenko"),
                        new Person(27, "Maria", "Romashka"))
                .reduce(0, (acc, pers) -> acc + pers.getAge(), Integer::sum);
        System.out.println(result); // 103
    }
}
