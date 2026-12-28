package com.ua.s06_stopping;

/**
 * Секція 6: Кооперативна зупинка через interrupt().
 * Потік сам періодично перевіряє прапорець isInterrupted() і завершується
 * охайно, встигнувши "прибрати за собою". Силою (stop()) ми його НЕ вбиваємо.
 */
public class ProperStopDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                System.out.println("Виконую завдання...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // sleep/wait скидають прапорець у false при InterruptedException,
                    // тому відновлюємо його (або просто break), щоб цикл зупинився.
                    System.out.println("Отримано сигнал зупинки під час сну!");
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            System.out.println("Ресурси очищено. Потік коректно завершено.");
        });

        worker.start();
        Thread.sleep(1600);
        worker.interrupt(); // ввічливо просимо зупинитись
        worker.join();
    }
}
