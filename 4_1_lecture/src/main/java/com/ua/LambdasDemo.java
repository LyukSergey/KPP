package com.ua;


import java.util.function.Consumer;
import java.util.function.Function;

@FunctionalInterface
interface StringFormatter {

    String apply(String sign);
}

@FunctionalInterface
interface Calculable<T> {

    T calculate(T t1, T t2);
}

class Calculator<T> {

    T operation(T t1, T t2, Calculable<T> c) {
        return c.calculate(t1, t2);
    }
}

public class LambdasDemo {

    public static void main(String[] args) {
        // StringFormatter
        StringFormatter exclaim = s -> s + "!";
        StringFormatter ask = s -> s + "?";
        printFormatted("stop", exclaim);
        printFormatted("how r ya going", ask);

        // Захоплення effectively final змінної
        int bar = 1;
        Consumer<Integer> consumer = x -> System.out.println(bar + x);
        consumer.accept(5); // 6
        // Блок vs однорядковий вираз
        Function<String, Integer> parseInt = (s) -> {
            return Integer.valueOf(s);
        };
        Function<String, Double> parseDouble = s -> Double.valueOf(s);
        System.out.println(parseInt.apply("10"));
        System.out.println(parseDouble.apply("3.14"));

        // Passing behavior into methods
        Calculator<Integer> calculator = new Calculator<>();
        Calculable<Integer> sum = (x, y) -> x + y;
        Calculable<Integer> sub = (x, y) -> x - y;
        Calculable<Integer> mult = (x, y) -> x * y;
        Calculable<Integer> div = (x, y) -> x / y;

        System.out.println(calculator.operation(3, 3, sum));  // 6
        System.out.println(calculator.operation(3, 3, sub));  // 0
        System.out.println(calculator.operation(3, 3, mult)); // 9
        System.out.println(calculator.operation(3, 3, div));  // 1
    }

    static void printFormatted(String msg, StringFormatter formatter) {
        System.out.println(formatter.apply(msg));
    }

}
