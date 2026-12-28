package com.ua.s01_cpu_io;

/**
 * Секція 1: CPU-Bound vs I/O-Bound.
 * Показує, наскільки операції вводу-виводу (друк у консоль) повільніші
 * за чисті обчислення на процесорі.
 */
public class CpuVsIoBenchmark {

    public static void main(String[] args) {
        // 1. Чиста CPU-робота: 500 млн порожніх ітерацій.
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < 500_000_000; i++) {
            sum += i;
        }
        long cpuMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("CPU-робота (500 млн ітерацій): " + cpuMs + " ms (sum=" + sum + ")");

        // 2. Та сама логіка, але з I/O (друк у консоль) — лише 100 тис. ітерацій,
        //    бо навіть їх достатньо, щоб відчути різницю на порядки.
        start = System.nanoTime();
        for (int i = 0; i < 100_000; i++) {
            System.out.println("i = " + i);
        }
        long ioMs = (System.nanoTime() - start) / 1_000_000;

        System.out.println("---");
        System.out.println("I/O-робота (100 тис. друків): " + ioMs + " ms");
        System.out.println("Висновок: один System.out.println коштує в тисячі разів");
        System.out.println("дорожче за одну арифметичну операцію в циклі.");
    }
}
