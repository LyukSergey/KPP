package com.ua;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

interface Workable {

    void work();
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

        // 3. Анонімний клас + анонімний об'єкт
        new Workable() {
            @Override
            public void work() {
                System.out.println("do some job (anonymous object)");
            }
        }.work();

        // 4. Сортування через анонімний Comparator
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
                return Integer.compare(o1.getAge(), o2.getAge());
            }
        });
        System.out.println(people);
    }

    public static void doSomeJob(Workable workable) {
        workable.work();
    }
}
