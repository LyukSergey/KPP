package com.ua.l21_creation;

/**
 * Заняття 2.1, розділи 1-3: успадкування Thread, помилка run() замість start(),
 * правильний запуск через start().
 *
 * Запусти й подивись у назви потоків: start() дає "Thread-0", а run() — "main".
 */
public class ExtendThreadDemo {

    static class WorkerThread extends Thread {
        @Override
        public void run() {
            System.out.println("WorkerThread працює в: " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) {
        // ПОМИЛКА (розділ 2): прямий виклик run() — виконається в main, НЕ новий потік.
        System.out.println("--- worker.run() (помилка) ---");
        new WorkerThread().run(); // надрукує "main"

        // ПРАВИЛЬНО (розділ 3): start() створює новий потік ОС і там кличе run().
        System.out.println("--- worker.start() (правильно) ---");
        WorkerThread worker = new WorkerThread();
        worker.start(); // надрукує "Thread-1"

        // Повторний start() на тому самому екземплярі заборонено.
        try {
            worker.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("Повторний start() -> IllegalThreadStateException");
        }
    }
}
