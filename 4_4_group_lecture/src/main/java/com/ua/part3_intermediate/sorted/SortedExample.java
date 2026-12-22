package com.ua.part3_intermediate.sorted;

import com.ua.model.Person;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Частина 3. sorted() — сортує у натуральному порядку або за Comparator.
 */
public class SortedExample {

    public static void main(String[] args) {
        // Example 1: натуральний порядок
        List<Integer> list = Stream.of(-2, 3, 15, 0, 6)
                .sorted()
                .collect(Collectors.toList());
        list.forEach(System.out::println); // -2 0 3 6 15

        // Example 2: об'єкти + компаратор за віком
        Stream.Builder<Person> builder = Stream.builder();
        builder.add(new Person(76, "John", "Doe"));
        builder.add(new Person(25, "Jane", "Doe"));
        builder.add(new Person(42, "Adam", "Smith"));

        Stream<Person> people = builder.build();
        people.sorted(Comparator.comparingInt(Person::getAge))
                .forEach(System.out::println);

        // Example 3: зворотний порядок + limit, filter + sorted
        Stream.of('a', 'c', 'b', 'x', 'z', 'y')
                .sorted(Comparator.reverseOrder())
                .limit(3)
                .forEach(System.out::println); // z y x

        List<String> fruits = Stream.of("banana", "apple", "watermelon", "kiwi")
                .filter(x -> x.length() > 4)
                .sorted()
                .collect(Collectors.toList());
        System.out.println(fruits); // [apple, banana, watermelon]
    }
}
