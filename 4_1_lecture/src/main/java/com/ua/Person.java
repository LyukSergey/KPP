package com.ua;

public class Person {
    private int age;
    private String name;
    private String lastName;

    public Person() {
    }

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
    public String toString() {
        return name + " " + lastName + " (" + age + ")";
    }

}
