package com.ua.l25_barriers;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

/**
 * Заняття 2.5, розділи 4-6: CyclicBarrier.
 *
 * N потоків чекають один одного біля бар'єра. Коли приходить останній,
 * виконується barrierAction, бар'єр САМ скидається — і група синхронно
 * переходить до наступної фази. На відміну від CountDownLatch (одноразовий),
 * CyclicBarrier можна використовувати в кожному раунді повторно (розділ 5).
 */
public class CyclicBarrierDemo {

    public static void main(String[] args) {
        int parties = 3;
        int phases = 2;

        CyclicBarrier barrier = new CyclicBarrier(parties, () ->
                System.out.println("=== Усі " + parties + " дійшли бар'єра: перехід до наступної фази ===")
        );

        for (int i = 1; i <= parties; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    for (int phase = 1; phase <= phases; phase++) {
                        System.out.println("Потік " + id + ": працюю у фазі " + phase);
                        Thread.sleep(id * 80L); // різна швидкість
                        barrier.await(); // чекає всіх; після останнього бар'єр скидається
                    }
                    System.out.println("Потік " + id + ": усі фази завершено.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException e) {
                    System.out.println("Потік " + id + ": бар'єр зламано.");
                }
            }, "worker-" + id).start();
        }
    }
}
