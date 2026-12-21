package com.ua.part_1_1;

public class TraditionalDemo {

    public static void main(String[] args) {
        Calculator add = new Addition();
        Calculator sub = new Subtraction();

        System.out.println("Add: " + add.calculate(10, 5)); // 15
        System.out.println("Sub: " + sub.calculate(10, 5)); // 5
    }
}