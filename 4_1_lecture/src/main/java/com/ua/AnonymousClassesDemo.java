package com.ua;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;

interface Workable {

    public static final String NAME = "John";

    void work();

    default void doSomeJob() {
        extracted();
    }

    private static void extracted() {
        System.out.println("do some job");
    }
}

class Tiler implements Workable {

    @Override
    public void work() {
        System.out.println("I need a rubber hammer");
    }
}

public class AnonymousClassesDemo {

    public static void main(String[] args) {
        // 1. Конкретний клас
        Tiler john = new Tiler();
        doSomeJob(john);
        int x = 10;

        // 2. Анонімний клас
        Workable tiler = new Workable() {
            @Override
            public void work() {
                int x = 20; //method local variable або scope, override class variable
                System.out.println("I need a rubber hammer (anonymous class) === " + x);
            }
        };
        tiler.work();

        new Workable() {
            @Override
            public void work() {
                int x = 20; //method local variable або scope, override class variable
                System.out.println("I need a rubber hammer (anonymous class) === " + x);
            }
        }.work();

        // 3. Анонімний клас + анонімний об'єкт
        new Workable() {
            @Override
            public void work() {
                System.out.println("do some job (anonymous object)");
            }
        }.work();

        // 4. Сортування через анонімний Comparator
        final int maxValue = Integer.MAX_VALUE;
        Integer.compare(maxValue, 100);
        System.out.println("maxValue: " + maxValue);
        final int minValue = Integer.MIN_VALUE;
        System.out.println("minValue: " + minValue);
        List<Person> people = new ArrayList<>(List.of(
                new Person(30, "John", "Doe"),
                new Person(25, "Jane", "Doe"),
                new Person(42, "Adam", "Smith"),
                new Person(87, "Barbara", "Jacobson"),
                new Person(13, "Brittany", "Clarkson")
        ));
        people.sort(new Comparator<>() {
            @Override
            public int compare(Person o1, Person o2) {
                return -Integer.compare(o1.getAge(), o2.getAge());
            }
        });

        System.out.println(people);

        final TreeSet<String> strings = new TreeSet<>(Comparator.reverseOrder());
        strings.add("f");
        strings.add("a");
        strings.add("a");
        strings.add("c");
        strings.add("b");
        System.out.println(strings);
    }

    public static void doSomeJob(Workable workable) {
        workable.work();
    }
}
