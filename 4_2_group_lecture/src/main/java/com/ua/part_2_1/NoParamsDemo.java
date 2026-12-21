package com.ua.part_2_1;

import java.util.function.Supplier;

public class NoParamsDemo {

    public static void main(String[] args) {
        // Нічого не приймає, нічого не повертає
        Runnable sayHello = () -> System.out.println("Привіт, групо!");
        sayHello.run();

        // Нічого не приймає, повертає значення
        Supplier<Double> randomNumber = () -> Math.random() * 100;
        System.out.println("Випадкове число: " + randomNumber.get());
    }
}