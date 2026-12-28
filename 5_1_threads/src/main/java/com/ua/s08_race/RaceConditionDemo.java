package com.ua.s08_race;

/**
 * Секція 8: Race Condition.
 * Два потоки по 100 000 разів роблять count++ (read-modify-write).
 * Без синхронізації кроки перемішуються й частина інкрементів "губиться":
 * очікуємо 200 000, а отримаємо менше. Запусти кілька разів — число плаватиме.
 */
public class RaceConditionDemo {

    static class UnsafeCounter {
        int count = 0;
        void increment() {
            count++; // НЕ атомарно: read -> +1 -> write
        }
    }

    public static void main(String[] args) throws InterruptedException {
        UnsafeCounter counter = new UnsafeCounter();
        int perThread = 100_000;

        Runnable job = () -> {
            for (int i = 0; i < perThread; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(job);
        Thread t2 = new Thread(job);
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Очікували: " + (2 * perThread));
        System.out.println("Отримали:  " + counter.count + "  <- майже завжди менше!");
        System.out.println("Різниця = втрачені інкременти через гонитву.");
    }
}
