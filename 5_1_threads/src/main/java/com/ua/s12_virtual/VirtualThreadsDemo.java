package com.ua.s12_virtual;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Секція 12: Virtual Threads (Java 21+).
 * Створюємо 100 000 віртуальних потоків, кожен "чекає" 1 секунду (I/O-імітація).
 * З платформними потоками 100 000 стеків по ~1 МБ = ~100 ГБ — неможливо.
 * З віртуальними це робиться миттєво й займає мізер пам'яті.
 */
public class VirtualThreadsDemo {

    public static void main(String[] args) throws InterruptedException {
        // 1. Найпростіший запуск одного віртуального потоку.
        Thread v = Thread.ofVirtual().start(() ->
                System.out.println("Привіт з віртуального потоку: " + Thread.currentThread())
        );
        v.join();

        // 2. Масштаб: 100 000 потоків, кожен спить 1с.
        AtomicInteger done = new AtomicInteger();
        long start = System.nanoTime();

        // Executor, що створює НОВИЙ віртуальний потік на кожне завдання.
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 100_000; i++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(Duration.ofSeconds(1)); // parking: ядро звільняється
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    done.incrementAndGet();
                });
            }
        } // close() чекає завершення всіх завдань

        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Завершено потоків: " + done.get());
        System.out.println("Загальний час: ~" + ms + " ms (а не 100 000 секунд!)");
        System.out.println("Бо поки потік 'спить', JVM звільняє ядро іншим.");
    }
}
