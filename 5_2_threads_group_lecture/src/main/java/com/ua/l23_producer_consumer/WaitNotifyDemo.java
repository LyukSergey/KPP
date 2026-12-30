package com.ua.l23_producer_consumer;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Заняття 2.3, розділи 1-4: Producer/Consumer на wait()/notifyAll().
 *
 * SharedBuffer — спільний буфер обмеженого розміру:
 *   put()  чекає (wait), доки є вільне місце;
 *   take() чекає (wait), доки з'явиться елемент.
 *
 * Ключове: умова перевіряється в циклі while (розділ 4), а не if (розділ 3),
 * бо можливі spurious wakeup і пробудження кількох споживачів одразу.
 */
public class WaitNotifyDemo {

    static class SharedBuffer<T> {
        private final Queue<T> queue = new LinkedList<>();
        private final int capacity;

        SharedBuffer(int capacity) { this.capacity = capacity; }

        synchronized void put(T item) throws InterruptedException {
            while (queue.size() == capacity) {
                wait(); // відпускає монітор (this) і засинає
            }
            queue.add(item);
            System.out.println("  Виробив: " + item + " (у буфері " + queue.size() + ")");
            notifyAll(); // будимо споживачів
        }

        synchronized T take() throws InterruptedException {
            while (queue.isEmpty()) {
                wait(); // чекаємо, поки виробник додасть елемент
            }
            T item = queue.remove();
            System.out.println("    Спожив: " + item);
            notifyAll(); // сигналізуємо, що звільнилося місце
            return item;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SharedBuffer<Integer> buffer = new SharedBuffer<>(3);
        int total = 10;

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= total; i++) {
                try {
                    buffer.put(i);
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            for (int i = 1; i <= total; i++) {
                try {
                    buffer.take();
                    Thread.sleep(120); // повільніший за виробника -> буфер часом заповнюється
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }, "Consumer");

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
        System.out.println("Готово: усі " + total + " елементів передано.");
    }
}
