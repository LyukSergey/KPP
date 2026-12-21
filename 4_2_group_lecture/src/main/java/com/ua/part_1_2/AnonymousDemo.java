package com.ua.part_1_2;

import com.ua.part_1_1.Calculator;

public class AnonymousDemo {

    public static void main(String[] args) {
        Calculator add = new Calculator() {
            @Override
            public int calculate(int a, int b) {
                return a + b;
            }
        };

        System.out.println("Add: " + add.calculate(10, 5)); // 15
    }
}