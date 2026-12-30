package com.ua.l23_producer_consumer;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Заняття 2.3, розділи 5-6 та 9: сучасний Producer/Consumer на BlockingQueue.
 *
 * BlockingQueue сам містить правильні цикли очікування, замки й захист від
 * spurious wakeup. put()/take() блокують; offer()/poll() — з таймаутом.
 * Consumer зупиняємо кооперативно через interrupt() (розділ 9).
 */
public class BlockingQueueDemo {

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(5);
        int total = 10;

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= total; i++) {
                try {
                    String task = "task-" + i;
                    queue.put(task); // автоматично чекає, якщо черга повна
                    System.out.println("  Виробив: " + task);
                    Thread.sleep(40);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            // Працюємо, доки нас не перервали (розділ 9: кооперативна зупинка).
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // poll із таймаутом (розділ 6): не зависаємо назавжди.
                    String task = queue.poll(300, TimeUnit.MILLISECONDS);
                    if (task == null) {
                        System.out.println("    Черга порожня 300мс — завершую споживача.");
                        break;
                    }
                    System.out.println("    Оброблено: " + task);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // відновлюємо прапорець
                    break;
                }
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Готово.");
    }
}
