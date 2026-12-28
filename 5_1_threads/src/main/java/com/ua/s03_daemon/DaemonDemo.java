package com.ua.s03_daemon;

/**
 * Секція 3: Daemon vs User Threads.
 * Демон має нескінченний цикл, але JVM не чекає на нього й завершується
 * одразу після main. Спробуй прибрати setDaemon(true) — програма зависне назавжди.
 */
public class DaemonDemo {

    public static void main(String[] args) throws InterruptedException {
        Thread daemon = new Thread(() -> {
            while (true) {
                System.out.println("Демон працює у фоні...");
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });

        // ВАЖЛИВО: setDaemon(true) треба викликати ДО start().
        daemon.setDaemon(true);
        daemon.start();

        Thread.sleep(1500); // main "працює" 1.5 секунди
        System.out.println("main завершився — JVM вимкнеться разом із демоном!");
        // main завершився -> не лишилось жодного User-потоку -> JVM гасить демона.
    }
}
