package com.ua.s11_pool;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Секція 11: Thread Pool (ExecutorService).
 * 10 завдань, але лише 3 потоки в пулі. Завдання стають у чергу й
 * розбираються тими самими 3 потоками в міру звільнення.
 * Подивись на назви потоків (pool-1-thread-1..3) — вони ПЕРЕВИКОРИСТОВУЮТЬСЯ.
 */
public class ThreadPoolDemo {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                System.out.println("Завдання " + taskId + " -> " + Thread.currentThread().getName());
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }

        // shutdown() — більше не приймати нові завдання, але доробити наявні.
        executor.shutdown();
        // Чекаємо, доки всі завдання доробляться (до 10 секунд).
        boolean done = executor.awaitTermination(10, TimeUnit.SECONDS);
        System.out.println("Усі завдання завершено: " + done);
    }
}
