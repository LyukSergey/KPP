package com.lss.jitDemo;

public class JitDemo {

    // 1. Створюємо простий, але "важкий" метод для розрахунків
    public static long heavyCalculation(int n) {
        long sum = 0;
        for (int i = 0; i < n; i++) {
            sum += i * i;
        }
        return sum;
    }

    public static void main(String[] args) {
        long startTime, endTime;
        long iterations = 2_000_000_000L; // Велика кількість ітерацій
        int calculationParam = 100;

        System.out.println("Починаємо експеримент, щоб побачити JIT-оптимізацію...");
        System.out.println("-------------------------------------------------------");

        // 2. Перший запуск. Це "прогрів".
        // JVM помічає, що метод heavyCalculation() викликається часто.
        // Спочатку він інтерпретується, що повільно.
        System.out.println("Перший етап: 'Прогрів' JVM...");
        startTime = System.nanoTime();
        heavyCalculation(calculationParam);
        endTime = System.nanoTime();
        System.out.printf("Час першого виклику: %,d наносекунд\n\n", (endTime - startTime));

        // 3. Багаторазові запуски.
        // JIT-компілятор визначає цей метод як "гарячу точку" і компілює
        // його в оптимізований машинний код.
        System.out.println("Другий етап: JIT-компіляція в дії...");
        for (int i = 0; i < iterations; i++) {
            heavyCalculation(calculationParam);
        }
        System.out.println("JIT-компіляція, ймовірно, вже відбулася.");

        // 4. Контрольний замір.
        // Тепер той самий метод виконується набагато швидше,
        // оскільки ми запускаємо вже скомпільований нативний код.
        startTime = System.nanoTime();
        heavyCalculation(calculationParam);
        endTime = System.nanoTime();
        System.out.println("-------------------------------------------------------");
        System.out.printf("Час виклику ПІСЛЯ JIT-оптимізації: %,d наносекунд\n", (endTime - startTime));
        System.out.println("Експеримент завершено. Зверніть увагу на різницю в часі!");
    }
}
