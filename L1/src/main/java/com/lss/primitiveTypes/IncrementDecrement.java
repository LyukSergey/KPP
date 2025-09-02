package com.lss.primitiveTypes;

public class IncrementDecrement {

    public static void main(String[] args) {
        int x = 5;
        x = x++; // небезпечний код!
        // x залишиться 5, тому що:
        // 1. Зберігається початкове значення x (5)
        // 2. x збільшується до 6
        // 3. Початкове значення (5) присвоюється назад до x
        System.out.println(x); // Output: 5

        incrementDecrement();
    }

    public static void incrementDecrement() {
        int i = 5;
        int result = ++i + i++ + --i + i--;
        // Розберемо покроково:
        // 1. ++i -> i стає 6, result = 6
        // 2. i++ -> використовується 6, потім i стає 7, result = 12
        // 3. --i -> i стає 6, result = 18
        // 4. i-- -> використовується 6, потім i стає 5, result = 24
        System.out.println("i = " + i);        // виведе: i = 5
        System.out.println("result = " + result); // виведе: result = 24
    }

}
