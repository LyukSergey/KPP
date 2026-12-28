package com.ua.s05_control;

/**
 * Секція 5: join() — як дочекатись результату іншого потоку.
 * Без join() main надрукував би "Результат готовий" ще до того,
 * як worker встиг порахувати.
 */
public class JoinDemo {

    private static long result;

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long sum = 0;
            for (int i = 1; i <= 1_000_000; i++) {
                sum += i;
            }
            result = sum;
            System.out.println("worker порахував суму");
        });

        worker.start();

        // Якщо прибрати цей рядок, main "забіжить уперед" і прочитає result=0.
        worker.join();

        System.out.println("Результат готовий: " + result);
    }
}
