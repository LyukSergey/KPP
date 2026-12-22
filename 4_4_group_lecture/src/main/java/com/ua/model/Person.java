package com.ua.model;

import java.util.Objects;

/**
 * Проста модель, яка використовується у прикладах sorted() та distinct().
 */
public class Person {

    private final int age;
    private final String name;
    private final String lastName;

    public Person(int age, String name, String lastName) {
        this.age = age;
        this.name = name;
        this.lastName = lastName;
    }

    public int getAge() {
        return age;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Person person = (Person) o;
        return age == person.age
                && Objects.equals(name, person.name)
                && Objects.equals(lastName, person.lastName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(age, name, lastName);
    }

    @Override
    public String toString() {
        return "Person(age=" + age + ", name=" + name + ", lastName=" + lastName + ")";
    }
}
