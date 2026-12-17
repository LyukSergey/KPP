package com.ua;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

class ComparisonProvider {

    public static int compareByAge(Person p1, Person p2) {
        return Integer.compare(p1.getAge(), p2.getAge());
    }

    public static int compareByName(Person p1, Person p2) {
        return p1.getName().compareTo(p2.getName());
    }

}

public class MethodReferencesDemo {

    public static void main(String[] args) {
        // 1. Статичний метод
        Function<String, Integer> refParseInt = Integer::parseInt;
        System.out.println(refParseInt.apply("12"));

        // 2. Метод екземпляра існуючого об'єкта
        Person john = new Person(30, "John", "Doe");
        Supplier<String> refGetName = john::getName;
        System.out.println(refGetName.get());

        // 3. Метод екземпляра довільного об'єкта
        Function<String, String> refToLower = String::toLowerCase;
        System.out.println(refToLower.apply("JAVA"));

        // 4. Посилання на конструктор
        Supplier<Person> refConstructor = Person::new;
        Person emptyPerson = refConstructor.get();
        System.out.println(emptyPerson);

        // Сортування колекції
        List<Person> people = new ArrayList<>(List.of(
                new Person(30, "John", "Doe"),
                new Person(25, "Jane", "Doe"),
                new Person(42, "Adam", "Smith"),
                new Person(87, "Barbara", "Jacobson"),
                new Person(13, "Brittany", "Clarkson")
        ));

        Collections.sort(people, ComparisonProvider::compareByAge);
        Collections.sort(people, (x, y) -> Integer.compare(x.getAge(), y.getAge()));
        people.sort(Comparator.comparingInt(Person::getAge));
        people.sort(MethodReferencesDemo::comparator);

        System.out.println(people);
    }

    static int comparator(Person p1, Person p2) {
        return Integer.compare(p1.getAge(), p2.getAge());
    }
}
