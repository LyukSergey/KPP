package com.ua.s10_deadlock;

/**
 * Секція 10: Deadlock (взаємне блокування).
 * Потік 1 бере lockA і хоче lockB; Потік 2 бере lockB і хоче lockA.
 * Кожен тримає те, що потрібно іншому, -> обидва зависають у BLOCKED назавжди.
 *
 * ЦЕ НАВМИСНО ЗЛАМАНИЙ ПРИКЛАД: програма не завершиться сама.
 * Запусти, переконайся що вона "висить", зупини вручну.
 * Виправлення — у методі safeOrder(): завжди бери замки в однаковому порядку.
 */
public class DeadlockDemo {

    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                System.out.println("Потік 1 взяв lockA, хоче lockB");
                sleep(100);
                synchronized (lockB) {
                    System.out.println("Потік 1 отримав обидва замки");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {               // <-- зворотний порядок = deadlock
                System.out.println("Потік 2 взяв lockB, хоче lockA");
                sleep(100);
                synchronized (lockA) {
                    System.out.println("Потік 2 отримав обидва замки");
                }
            }
        });

        t1.start();
        t2.start();
        System.out.println("Якщо нижче немає рядків 'отримав обидва замки' — це deadlock.");
    }

    /**
     * Так МАЄ бути: обидва потоки беруть замки в однаковому порядку (A, потім B).
     * Тоді deadlock неможливий. (Не викликається з main — для порівняння.)
     */
    @SuppressWarnings("unused")
    private static void safeOrder() {
        synchronized (lockA) {
            synchronized (lockB) {
                // ... робота
            }
        }
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
