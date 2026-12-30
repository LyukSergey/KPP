package com.ua.l22_sync;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Заняття 2.2, розділи 5-7: ReentrantLock, помилка unlock() без finally,
 * та правильний шаблон lock() -> try/finally -> unlock().
 */
public class ReentrantLockDemo {

    private final ReentrantLock lock = new ReentrantLock(true); // fair = чесна черга
    private int balance = 1000;

    /**
     * Розділ 6, ПОМИЛКА: unlock() стоїть у кінці методу, НЕ у finally.
     * Якщо кинеться виняток, unlock() не виконається й замок залишиться
     * захопленим назавжди — усі інші потоки зависнуть.
     */
    void brokenTransfer(int amount) {
        lock.lock();
        if (amount <= 0) {
            throw new IllegalArgumentException("Сума має бути > 0"); // unlock() стане недосяжним!
        }
        balance -= amount;
        lock.unlock(); // при помилці сюди не дійдемо
    }

    /**
     * Розділ 7, ПРАВИЛЬНО: lock() перед try, unlock() у finally.
     * finally виконається навіть при винятку чи return.
     */
    void safeTransfer(int amount) {
        lock.lock(); // ЗАВЖДИ перед try
        try {
            if (amount <= 0) {
                throw new IllegalArgumentException("Сума має бути > 0");
            }
            balance -= amount;
        } finally {
            lock.unlock(); // замок гарантовано звільнено
        }
    }

    int getBalance() { return balance; }

    public static void main(String[] args) throws InterruptedException {
        ReentrantLockDemo demo = new ReentrantLockDemo();

        // 1) Безпечний переказ спрацював.
        demo.safeTransfer(300);
        System.out.println("Після safeTransfer(300): balance = " + demo.getBalance());

        // 2) Виняток у safeTransfer НЕ лишає замок захопленим:
        try {
            demo.safeTransfer(-10);
        } catch (IllegalArgumentException e) {
            System.out.println("safeTransfer(-10) кинув виняток, але замок звільнено (finally).");
        }

        // 3) Доказ, що після помилки замок вільний — наступний потік спокійно працює.
        Thread next = new Thread(() -> {
            demo.safeTransfer(100);
            System.out.println("Наступний потік отримав замок -> balance = " + demo.getBalance());
        });
        next.start();
        next.join();

        // 4) Демонстрація брокен-версії (лише пояснення, замок тут окремого демо-об'єкта).
        ReentrantLockDemo broken = new ReentrantLockDemo();
        try {
            broken.brokenTransfer(-5);
        } catch (IllegalArgumentException e) {
            System.out.println("brokenTransfer(-5): виняток кинуто, але замок ЗАЛИШИВСЯ захопленим!");
            System.out.println("  isLocked = " + broken.lock.isLocked() + " <- ось у чому біда.");
        }
    }
}
