package com.ua.l21_creation;

/**
 * Заняття 2.1, розділи 4-5: Runnable (окремий клас) та Runnable як лямбда.
 * Задача (Runnable) відокремлена від виконавця (Thread) — композиція замість успадкування.
 */
public class RunnableDemo {

    // Розділ 4: задача як окремий клас, що реалізує Runnable.
    static class EmailTask implements Runnable {
        private final String recipient;

        EmailTask(String recipient) {
            this.recipient = recipient;
        }

        @Override
        public void run() {
            System.out.println("Надсилаю лист до " + recipient + " у " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // Розділ 4: Runnable через клас. Один екземпляр можна віддати будь-кому.
        Runnable task = new EmailTask("user@example.com");
        Thread t1 = new Thread(task, "email-worker-1"); // осмислене ім'я спрощує дебаг
        t1.start();

        // Розділ 5: Runnable як лямбда (Java 8+). Мінімум бойлерплейту.
        String reportName = "Q4-Sales"; // effectively final — можна використати в лямбді
        Thread t2 = new Thread(() -> {
            System.out.println("Генерую звіт " + reportName + " у " + Thread.currentThread().getName());
        }, "report-thread");
        t2.start();

        t1.join();
        t2.join();
    }
}
