package com.ua.l22_sync;

/**
 * Заняття 2.2, розділи 1-3: Race Condition (Lost Update) і виправлення через synchronized.
 *
 * withdraw() робить read-modify-write (3 кроки). Без synchronized два потоки,
 * що знімають гроші одночасно, можуть прочитати один і той самий баланс і
 * "загубити" одне зі списань.
 *
 * Щоб гонитва проявлялась стабільно, робимо багато дрібних списань у циклі.
 */
public class RaceConditionDemo {

    // БЕЗ синхронізації — демонструє втрачене оновлення.
    static class UnsafeAccount {
        private int balance;
        UnsafeAccount(int balance) { this.balance = balance; }
        void withdraw(int amount) {
            int current = balance;          // 1. READ
            int updated = current - amount; // 2. MODIFY
            balance = updated;              // 3. WRITE
        }
        int getBalance() { return balance; }
    }

    // Розділ 3: synchronized гарантує, що в метод заходить лише 1 потік одночасно.
    static class SafeAccount {
        private int balance;
        SafeAccount(int balance) { this.balance = balance; }
        synchronized void withdraw(int amount) {
            balance -= amount;
        }
        synchronized int getBalance() { return balance; }
    }

    public static void main(String[] args) throws InterruptedException {
        int ops = 100_000;

        UnsafeAccount unsafe = new UnsafeAccount(2 * ops);
        runTwoThreads(() -> unsafe.withdraw(1), ops);
        System.out.println("UnsafeAccount: очікували 0, отримали " + unsafe.getBalance()
                + "  <- майже завжди > 0 (загублені списання)");

        SafeAccount safe = new SafeAccount(2 * ops);
        runTwoThreads(() -> safe.withdraw(1), ops);
        System.out.println("SafeAccount:   очікували 0, отримали " + safe.getBalance()
                + "  <- завжди рівно 0");
    }

    private static void runTwoThreads(Runnable op, int times) throws InterruptedException {
        Runnable job = () -> { for (int i = 0; i < times; i++) op.run(); };
        Thread t1 = new Thread(job, "T1");
        Thread t2 = new Thread(job, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }
}
