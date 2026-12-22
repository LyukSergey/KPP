package com.ua.model;

/**
 * Модель працівника для підсумкового прикладу (Частина 5).
 */
public class Employee {

    private final String name;
    private final int age;
    private final double salary;
    private final int workExperience;

    public Employee(String name, int age, double salary, int workExperience) {
        this.name = name;
        this.age = age;
        this.salary = salary;
        this.workExperience = workExperience;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getSalary() {
        return salary;
    }

    public int getWorkExperience() {
        return workExperience;
    }

    @Override
    public String toString() {
        return "Employee(name=" + name + ", age=" + age
                + ", salary=" + salary + ", workExperience=" + workExperience + ")";
    }
}
