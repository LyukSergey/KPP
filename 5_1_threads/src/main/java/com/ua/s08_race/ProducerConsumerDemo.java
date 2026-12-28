package com.ua.s08_race;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Секція 8: Conditional Synchronization (умовна синхронізація) — wait()/notify().
 * Producer кладе числа у спільну чергу обмеженого розміру, Consumer їх забирає.
 *  - Якщо черга повна, Producer чекає (wait), доки Consumer не звільнить місце.
 *  - Якщо черга порожня, Consumer чекає (wait), доки Producer щось не покладе.
 * wait() ЗВІЛЬНЯЄ монітор (на відміну від sleep), тому інший потік може зайти.
 */
public class ProducerConsumerDemo {

    private final Queue<Integer> queue = new LinkedList<>();
    private final int capacity = 3;
    private final Object lock = new Object();

    public void produce() throws InterruptedException {
        int value = 0;
        while (value < 10) {
            synchronized (lock) {
                while (queue.size() == capacity) {
                    lock.wait(); // черга повна -> спимо й звільняємо монітор
                }
                queue.add(value);
                System.out.println("Виробив: " + value + " (у черзі " + queue.size() + ")");
                value++;
                lock.notifyAll(); // будимо споживача
            }
            Thread.sleep(50);
        }
    }

    public void consume() throws InterruptedException {
        int consumed = 0;
        while (consumed < 10) {
            //thread-2 - wait()
            synchronized (lock) {
                //thread-2
                while (queue.isEmpty()) {
                    lock.wait(); // черга порожня -> чекаємо виробника
                }
                //thread-2
                int value = queue.poll();
                System.out.println("   Спожив: " + value);
                consumed++;
                //thread-2
                lock.notifyAll(); // будимо виробника
            }
            Thread.sleep(120);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ProducerConsumerDemo demo = new ProducerConsumerDemo();
        Thread producer = new Thread(demo::produceQuiet, "producer");
        Thread consumer = new Thread(demo::consumeQuiet, "consumer");
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();
    }

    // Обгортки, щоб у лямбді не писати try/catch вручну.
    private void produceQuiet() {
        try { produce(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    private void consumeQuiet() {
        try { consume(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
