package com.ua.l22_sync;

/**
 * Заняття 2.2, розділ 4: synchronized-блок на приватному final lock-об'єкті.
 *
 * Чому не synchronized-метод? Бо тоді монітором стає сам об'єкт (this), і
 * зовнішній код може випадково заблокувати його через synchronized(account).
 * Приватний final lock ніхто ззовні не бачить, а критична секція — мінімальна.
 */
public class PrivateLockDemo {

    static class AccountWithPrivateLock {
        private final Object lock = new Object(); // ізольований монітор, final
        private int balance;

        AccountWithPrivateLock(int balance) { this.balance = balance; }

        void withdraw(int amount) {
            // Підготовка/логування — ПОЗА замком, виконується паралельно.
            System.out.println(Thread.currentThread().getName() + ": перевірка запиту...");
            synchronized (lock) {
                // Тільки робота зі спільним станом — усередині замка.
                if (balance >= amount) {
                    balance -= amount;
                }
            }
        }

        int getBalance() {
            synchronized (lock) { return balance; }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        AccountWithPrivateLock acc = new AccountWithPrivateLock(1000);

        Thread t1 = new Thread(() -> acc.withdraw(400), "T1");
        Thread t2 = new Thread(() -> acc.withdraw(400), "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Balance: " + acc.getBalance() + " (очікуємо 200)");
    }
}
