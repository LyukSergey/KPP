package com.ua.part_3_1;

import java.util.function.Function;

public class Task1 {

    public static void main(String[] args) {
        Function<Double, Double> celsiusToFahrenheit = c -> c * (9 / 5) + 32;

        System.out.println("0°C  -> " + celsiusToFahrenheit.apply(0.0) + "°F");   // 32.0
        System.out.println("25°C -> " + celsiusToFahrenheit.apply(25.0) + "°F");  // 77.0
        System.out.println("100°C -> " + celsiusToFahrenheit.apply(100.0) + "°F"); // 212.0
    }
}