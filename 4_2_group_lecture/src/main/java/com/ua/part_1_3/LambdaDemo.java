package com.ua.part_1_3;

import com.ua.part_1_1.Calculator;

public class LambdaDemo {

    public static void main(String[] args) {
        Calculator add = (a, b) -> a + b;
        Calculator sub = (a, b) -> a - b;
        Calculator mul = (a, b) -> a * b;
        Calculator div = (a, b) -> {
            if (b == 0) {
                throw new IllegalArgumentException("Ділення на нуль!");
            }
            return a / b;
        };

        System.out.println("Add: " + add.calculate(10, 5)); // 15
        System.out.println("Sub: " + sub.calculate(10, 5)); // 5
        System.out.println("Mul: " + mul.calculate(10, 5)); // 50
        System.out.println("Div: " + div.calculate(10, 5)); // 2
    }
}