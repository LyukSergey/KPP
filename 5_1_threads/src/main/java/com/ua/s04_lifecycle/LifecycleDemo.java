package com.ua.s04_lifecycle;

/**
 * Секція 4: Життєвий цикл потоку.
 * Друкуємо Thread.State у ключові моменти, щоб побачити переходи:
 * NEW -> RUNNABLE -> TIMED_WAITING -> TERMINATED.
 */
public class LifecycleDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(300); // тут потік буде у стані TIMED_WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        System.out.println("Після new:        " + worker.getState());   // NEW

        worker.start();
        System.out.println("Після start():    " + worker.getState());   // RUNNABLE

        Thread.sleep(100); // даємо worker увійти в sleep
        System.out.println("Під час sleep():  " + worker.getState());   // TIMED_WAITING

        worker.join(); // чекаємо повного завершення worker
        System.out.println("Після завершення: " + worker.getState());   // TERMINATED

        // Повторний start() заборонено:
        try {
            worker.start();
        } catch (IllegalThreadStateException e) {
            System.out.println("Повторний start() -> IllegalThreadStateException");
        }
    }
}
