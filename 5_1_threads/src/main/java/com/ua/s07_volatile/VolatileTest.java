package com.ua.s07_volatile;

/**
 * Секція 7: volatile та видимість змін між потоками.
 *
 * Аналогія: "мікрохвильовка і чайник" на одному подовжувачі.
 * Мікрохвильовка спричиняє коротке замикання (ставить прапорець),
 * а чайник має це "побачити" й вимкнутись.
 *
 * Без volatile потік-чайник може закешувати false у кеші свого ядра
 * й крутитись у циклі вічно, не побачивши зміни з іншого ядра.
 */
public class VolatileTest {

    // Прибери слово volatile — і потік чайника може зависнути назавжди.
    private volatile boolean isShortCircuit = false;

    public void homeAppliancesOn() throws InterruptedException {
        Runnable microwave = () -> {
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            isShortCircuit = true; // запис -> одразу летить у RAM
            System.out.println("Мікрохвильовку вимкнено (коротке замикання)");
        };

        Runnable kettle = () -> {
            // читання volatile -> завжди напряму з RAM, не з кешу ядра
            while (!isShortCircuit) {
                // активне очікування
            }
            System.out.println("Чайник побачив замикання й вимкнувся");
        };

        Thread m = new Thread(microwave);
        Thread k = new Thread(kettle);
        m.start();
        k.start();
        m.join();
        k.join();
    }

    public static void main(String[] args) throws InterruptedException {
        new VolatileTest().homeAppliancesOn();
    }
}
