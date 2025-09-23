package com.lss.primitiveTypes;

public class ArrayExample {

    public static void main(String[] args) {
        int[] numbers = {1, 2, 3, 4, 5};
        System.out.println("Array length: " + numbers.length);

        for (int i = 0; i < numbers.length; i++) {
            System.out.println("Element at index " + i + ": " + numbers[i]);
        }

        for (int number : numbers) {
            System.out.println("Element: " + number);
        }
    }

}
