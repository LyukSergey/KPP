package com.ua.part5_summary;

import com.ua.model.Employee;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Частина 5. Підсумковий приклад: конвеєр filter -> sorted -> dropWhile -> findFirst.
 * Знайти першого працівника з зарплатою > 2000, за віком >= 30 (після сортування за віком).
 */
public class SummaryExample {

    public static void main(String[] args) {
        Optional<Employee> op = Stream.of(
                        new Employee("Borys", 47, 5300, 23),
                        new Employee("Oleg", 54, 4200.5, 36),
                        new Employee("Nazar", 19, 650.6, 1),
                        new Employee("Anna", 25, 1800, 4),
                        new Employee("Sofia", 33, 4000, 12))
                .filter(p -> p.getSalary() > 2000)
                .sorted(Comparator.comparingInt(Employee::getAge))
                .dropWhile(p -> p.getAge() < 30)
                .findFirst();

        Employee res = op.get();
        System.out.println(res); // Employee(name=Sofia, age=33, salary=4000.0, workExperience=12)
    }
}
