package com.ua.s09_locks;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Секція 9: чотири способи захистити спільний лічильник від гонитви.
 * Усі чотири запускаються по два потоки й мають дати рівно 200 000.
 */
public class LocksDemo {

    static final int PER_THREAD = 100_000;

    // 1) synchronized — замок звільняється автоматично на виході з методу.
    static class SyncCounter {
        private int count = 0;
        synchronized void increment() { count++; }
        int get() { return count; }
    }

    // 2) ReentrantLock — замок звільняємо вручну, ОБОВ'ЯЗКОВО у finally.
    static class LockCounter {
        private int count = 0;
        private final Lock lock = new ReentrantLock();
        void increment() {
            lock.lock(); // memory lick
            try {
                count++;
            } finally {
                lock.unlock();
            }

        }
        int get() { return count; }
    }

    // 3) ReentrantReadWriteLock — багато читачів одночасно, 1 письменник.
    static class RwCounter {
        private int count = 0;
        private final ReadWriteLock rw = new ReentrantReadWriteLock();
        void increment() {
            rw.writeLock().lock();
            try {
                count++;
            } finally {
                rw.writeLock().unlock();
            }
        }
        int get() {
            rw.readLock().lock();
            try {
                return count;
            } finally {
                rw.readLock().unlock();
            }
        }
    }

    // 4) AtomicInteger — lock-free через CAS, без блокувань ОС.
    static class AtomicCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        void increment() { count.incrementAndGet(); }
        int get() { return count.get(); }
    }

    public static void main(String[] args) throws InterruptedException {
        SyncCounter sync = new SyncCounter();
        runTwoThreads(sync::increment);
        System.out.println("synchronized        -> " + sync.get());

        LockCounter lock = new LockCounter();
        runTwoThreads(lock::increment);
        System.out.println("ReentrantLock       -> " + lock.get());

        RwCounter rw = new RwCounter();
        runTwoThreads(rw::increment);
        System.out.println("ReadWriteLock       -> " + rw.get());

        AtomicCounter atomic = new AtomicCounter();
        runTwoThreads(atomic::increment);
        System.out.println("AtomicInteger       -> " + atomic.get());

        // Бонус: tryLock із таймаутом — спроба взяти замок без вічного очікування.
        demoTryLock();
    }

    private static void runTwoThreads(Runnable incrementOnce) throws InterruptedException {
        Runnable job = () -> {
            for (int i = 0; i < PER_THREAD; i++) incrementOnce.run();
        };
        Thread t1 = new Thread(job);
        Thread t2 = new Thread(job);
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    private static void demoTryLock() {
        Lock lock = new ReentrantLock();
        try {
            if (lock.tryLock(1, TimeUnit.SECONDS)) {
                try {
                    System.out.println("tryLock             -> замок отримано за <1с");
                } finally {
                    lock.unlock();
                }
            } else {
                System.out.println("tryLock             -> не дочекався, йдемо далі");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
