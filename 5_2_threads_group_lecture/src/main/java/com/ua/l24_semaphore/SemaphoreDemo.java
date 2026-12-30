package com.ua.l24_semaphore;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Заняття 2.4: Semaphore як обмежувач доступу до пулу ресурсів.
 *
 * Розділ 2: Semaphore(3) дозволяє одночасно лише 3 потокам увійти в секцію.
 * Розділ 4: tryAcquire(timeout) — швидка відмова замість вічного очікування.
 * Розділи 5-6: acquire() перед try, release() у finally (інакше — витік дозволів).
 */
public class SemaphoreDemo {

    // Дозволяємо одночасно щонайбільше 3 "з'єднання з БД".
    private final Semaphore semaphore = new Semaphore(3);

    void queryDatabase(String name) throws InterruptedException {
        semaphore.acquire(); // permits -1 (блокує, якщо 0)
        try {
            System.out.println(name + " увійшов. Вільних дозволів: " + semaphore.availablePermits());
            Thread.sleep(300); // імітація запиту
        } finally {
            semaphore.release(); // permits +1 — ЗАВЖДИ у finally, інакше витік дозволу
            System.out.println(name + " вийшов.");
        }
    }

    // Розділ 4: tryAcquire — не чекаємо довше таймауту.
    boolean tryQuery(String name) throws InterruptedException {
        boolean acquired = semaphore.tryAcquire(200, TimeUnit.MILLISECONDS);
        if (!acquired) {
            System.out.println(name + ": дозволу немає за 200мс — швидка відмова (release НЕ кличемо).");
            return false;
        }
        try {
            System.out.println(name + " (try) працює.");
            Thread.sleep(300);
            return true;
        } finally {
            semaphore.release(); // лише бо acquired == true
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SemaphoreDemo demo = new SemaphoreDemo();

        // 6 потоків борються за 3 дозволи: перші 3 заходять одразу, решта чекають.
        Thread[] threads = new Thread[6];
        for (int i = 0; i < threads.length; i++) {
            String name = "T" + (i + 1);
            threads[i] = new Thread(() -> {
                try {
                    demo.queryDatabase(name);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        System.out.println("--- tryAcquire демо ---");
        // Займемо всі 3 дозволи надовго, щоб 4-й отримав відмову.
        for (int i = 0; i < 3; i++) {
            new Thread(() -> {
                try { demo.queryDatabase("busy"); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();
        }
        Thread.sleep(50); // дати їм захопити дозволи
        demo.tryQuery("Late");
    }
}
