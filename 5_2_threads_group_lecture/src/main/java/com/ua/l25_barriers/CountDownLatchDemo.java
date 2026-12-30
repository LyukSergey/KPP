package com.ua.l25_barriers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Заняття 2.5, розділи 1-3: CountDownLatch.
 *
 * Одноразовий лічильник: main чекає на await(), доки N сервісів не покличуть
 * countDown(). Розділ 3: countDown() кладемо у finally (щоб виняток у потоці
 * не лишив лічильник > 0 назавжди), а await() беремо з таймаутом.
 */
public class CountDownLatchDemo {

    public static void main(String[] args) throws InterruptedException {
        int services = 3;
        CountDownLatch latch = new CountDownLatch(services);

        for (int i = 1; i <= services; i++) {
            int id = i;
            new Thread(() -> {
                try {
                    Thread.sleep(id * 100L); // сервіси стартують з різною швидкістю
                    System.out.println("Сервіс " + id + " готовий");
                    if (id == 2) {
                        // Імітуємо збій одного сервісу — але латч усе одно зменшиться (finally).
                        throw new RuntimeException("Сервіс 2 впав, та countDown() у finally врятує await()");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (RuntimeException e) {
                    System.out.println("  " + e.getMessage());
                } finally {
                    latch.countDown(); // ГАРАНТОВАНО: 3 -> 2 -> 1 -> 0
                }
            }, "service-" + id).start();
        }

        // await із таймаутом замість вічного очікування.
        boolean ready = latch.await(5, TimeUnit.SECONDS);
        if (ready) {
            System.out.println("Усі сервіси відзвітували. Старт застосунку!");
        } else {
            System.out.println("Таймаут: не всі сервіси встигли за 5 секунд.");
        }
    }
}
