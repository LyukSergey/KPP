package com.ua.l21_creation;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Заняття 2.1, розділи 6 та 8: Callable + Future (повернення результату)
 * та try-with-resources для ExecutorService (Java 19+).
 *
 * Runnable не вміє повертати значення й кидати checked-винятки — для цього є Callable<V>.
 * future.get() блокує поточний потік, доки результат не готовий.
 */
public class CallableFutureDemo {

    public static void main(String[] args) throws Exception {
        // Java 19+: try-with-resources сам викличе close() -> shutdown() наприкінці блоку.
        // Це рятує від "розділу 7" — забутого shutdown(), через який JVM не завершується.
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            Callable<Integer> sumTask = () -> {
                Thread.sleep(200); // імітація важкої роботи
                return 40 + 2;
            };

            Future<Integer> future = pool.submit(sumTask);
            System.out.println("submit() повернув Future одразу, main не чекає...");

            Integer result = future.get(); // блокує main до готовності результату
            System.out.println("Result: " + result);
        } // тут неявно викликається pool.close() -> shutdown()

        System.out.println("Пул закрито, JVM завершується коректно.");
    }
}
