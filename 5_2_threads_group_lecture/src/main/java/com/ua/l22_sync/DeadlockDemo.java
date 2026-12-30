package com.ua.l22_sync;

/**
 * Заняття 2.2, розділи 8-9: Deadlock та його виправлення через Lock Ordering.
 *
 * ПЕРЕМИКАЧ: змінна SAFE обирає режим.
 *   false -> transferDeadlock(): два перекази в різному порядку -> програма ЗАВИСНЕ.
 *   true  -> safeTransferOrdered(): замки беруться завжди в порядку зростання id -> OK.
 */
public class DeadlockDemo {

    private static final boolean SAFE = true; // постав false, щоб побачити deadlock

    static class Account {
        private final int id;
        private int balance;
        Account(int id, int balance) { this.id = id; this.balance = balance; }
        int getId() { return id; }
        void debit(int a) { balance -= a; }
        void credit(int a) { balance += a; }
        int getBalance() { return balance; }
    }

    // Розділ 8, ПОМИЛКА: порядок захоплення залежить від аргументів.
    static void transferDeadlock(Account from, Account to, int amount) {
        synchronized (from) {
            System.out.println(Thread.currentThread().getName() + " захопив " + from.getId());
            sleep(100); // даємо іншому потоку встигнути захопити свій перший замок
            synchronized (to) { // взаємне очікування, якщо порядок протилежний
                from.debit(amount);
                to.credit(amount);
            }
        }
    }

    // Розділ 9, ПРАВИЛЬНО: єдиний глобальний порядок за id.
    static void safeTransferOrdered(Account from, Account to, int amount) {
        Account first  = from.getId() < to.getId() ? from : to; // менший id
        Account second = from.getId() < to.getId() ? to : from; // більший id
        synchronized (first) {
            synchronized (second) {
                from.debit(amount);
                to.credit(amount);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Account a = new Account(1, 1000);
        Account b = new Account(2, 1000);

        Runnable aToB = () -> {
            if (SAFE) safeTransferOrdered(a, b, 100); else transferDeadlock(a, b, 100);
        };
        Runnable bToA = () -> {
            if (SAFE) safeTransferOrdered(b, a, 100); else transferDeadlock(b, a, 100);
        };

        Thread t1 = new Thread(aToB, "T1");
        Thread t2 = new Thread(bToA, "T2");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println("Готово. a=" + a.getBalance() + ", b=" + b.getBalance());
        if (!SAFE) System.out.println("(Якщо цей рядок не надрукувався — це deadlock.)");
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
