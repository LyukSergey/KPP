package com.ua.s02_creation;

/**
 * Секція 2: Три способи задати роботу потоку.
 * Запусти й подивись у назви потоків — кожне завдання виконується НЕ в main.
 */
public class ThreadCreationDemo {

    // Спосіб 1 (не рекомендовано): наслідування Thread.
    static class MyThread extends Thread {
        @Override
        public void run() {
            System.out.println("extends Thread  -> " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("main працює в потоці: " + Thread.currentThread().getName());

        // Спосіб 1: наслідування Thread.
        MyThread t1 = new MyThread();
        t1.start(); // start(), а не run()! run() виконався б прямо тут, у main.

        // Спосіб 2 (best practice): Runnable через лямбду.
        Runnable task = () -> System.out.println("Runnable лямбда  -> " + Thread.currentThread().getName());
        Thread t2 = new Thread(task, "Робітник-лямбда");
        t2.start();

        // Спосіб 3: Method Reference.
        Thread t3 = new Thread(ThreadCreationDemo::printMessage, "Робітник-метод");
        t3.start();

        // Чекаємо на всіх, щоб вивід не змішався із завершенням main.
        t1.join();
        t2.join();
        t3.join();

        // Пріоритет — лише ПІДКАЗКА планувальнику, не гарантія порядку.
        Thread important = new Thread(() -> System.out.println("Задача з MAX пріоритетом"));
        important.setPriority(Thread.MAX_PRIORITY); // 10
        important.start();
        important.join();
    }

    static void printMessage() {
        System.out.println("Method reference -> " + Thread.currentThread().getName());
    }
}
