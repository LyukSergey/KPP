package com.ua.l24_semaphore;

import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Заняття 2.4, розділи 1 та 3: відмінність Mutex (ReentrantLock) від Semaphore.
 *
 *  - ReentrantLock = мьютекс: має ВЛАСНИКА й РЕЕНТЕРАБЕЛЬНИЙ (той самий потік
 *    може зайти повторно, нарощуючи holdCount).
 *  - Semaphore = лічильник дозволів: власника НЕМАЄ й НЕ реентерабельний
 *    (повторний acquire() у тому ж потоці заблокує сам себе — self-deadlock).
 */
public class MutexVsSemaphoreDemo {

    public static void main(String[] args) {
        // ReentrantLock — реентерабельний: вкладений lock() не блокує власника.
        ReentrantLock lock = new ReentrantLock();
        lock.lock();   // holdCount = 1
        lock.lock();   // holdCount = 2 (reentrant!)
        System.out.println("ReentrantLock holdCount після 2x lock(): " + lock.getHoldCount());
        lock.unlock(); // holdCount = 1
        lock.unlock(); // holdCount = 0
        System.out.println("ReentrantLock holdCount після 2x unlock(): " + lock.getHoldCount());

        // Semaphore(1) — НЕ реентерабельний.
        Semaphore sem = new Semaphore(1);
        boolean first = sem.tryAcquire();
        boolean second = sem.tryAcquire(); // той самий потік — дозволу вже немає!
        System.out.println("Semaphore(1): перший acquire=" + first + ", другий acquire=" + second
                + " <- false, бо власника немає й лічильник уже 0.");
        System.out.println("Реальний повторний sem.acquire() тут призвів би до self-deadlock.");
        sem.release(); // будь-який потік може повернути дозвіл (власності немає)
    }
}
