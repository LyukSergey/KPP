package com.ua;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;


@FunctionalInterface
interface Adder<T> {

    T add(T t1, T t2);
}

class PredicateImpl implements Predicate<Person> {

    @Override
    public boolean test(Person person) {
        return person.getName().startsWith("B");
    }
}

public class FunctionalInterfacesDemo {

    public static void main(String[] args) {
        // Generic Functional Interface
        //static <T> T sumOfTwo(T t1, T t2, Adder<T> adder)
        int bar = sumOfTwo(1, 2, new Adder<Integer>() {
            @Override
            public Integer add(Integer t1, Integer t2) {
                return t1 + t2;
            }
        });
        System.out.println(bar);

        String result = sumOfTwo("hello ", "world", (s1, s2) -> s1.concat(s2));
        System.out.println(result);

        // 4 способи передати Predicate в removeIf
        List<Person> p1 = createPeople();
        p1.removeIf(new PredicateImpl()); // 1. Конкретний клас
        System.out.println("Concrete: " + p1);

        List<Person> p2 = createPeople();
        p2.removeIf(new Predicate<Person>() { // 2. Анонімний клас
            @Override
            public boolean test(Person person) {
                return person.getName().startsWith("B");
            }
        });

        System.out.println("Anonymous: " + p2);

        List<Person> p3 = createPeople();
        p3.removeIf(FunctionalInterfacesDemo::checkIfStartWithB); // 3. Посилання на метод
        System.out.println("Method ref: " + p3);

        List<Person> p4 = createPeople();
        p4.removeIf(person -> person.getName().startsWith("B")); // 4. Лямбда
        System.out.println("Lambda: " + p4);

        int x = 10; //effectively final
        List<Person> p5 = createPeople();
        p4.removeIf(person -> {
            System.out.println("Print x: " + x);
            return person.getName().startsWith("B"); // 4. Лямбда
        });
        System.out.println("Lambda: " + p5);
    }

    static <T> T sumOfTwo(T t1, T t2, Adder<T> adder) {
        return adder.add(t1, t2);
    }

    static boolean checkIfStartWithB(Person person) {
        return person.getName().startsWith("B");
    }

    static List<Person> createPeople() {
        return new ArrayList<>(List.of(
                new Person(30, "John", "Doe"),
                new Person(25, "Jane", "Doe"),
                new Person(42, "Adam", "Smith"),
                new Person(87, "Barbara", "Jacobson"),
                new Person(13, "Brittany", "Clarkson")
        ));
    }
}








