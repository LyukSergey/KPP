package arrayPackage;

import java.util.Arrays;

public class ArrayCalculationExample {

    public static void main(String[] args) {
        int[] primeNumbers = {2, 3, 5, 7, 11, 13, 17, 19};
        String[] stringArray = {"Java", "проста", "мова", "програмування"};

        final int sumOfNumbers = getSumOfNumbers(primeNumbers);
        System.out.println("Масив чисел: " + Arrays.toString(primeNumbers));
        System.out.println("Сума всіх чисел: " + sumOfNumbers);
        System.out.println("---------------------------------------------");

        final int totalCharacters = getTotalCharacters(stringArray);
        System.out.println("Масив рядків: " + Arrays.toString(stringArray));
        System.out.println("Загальна кількість символів у рядках: " + totalCharacters);
    }

    private static int getTotalCharacters(String[] stringArray) {
        int totalCharacters = 0; // Змінна для зберігання кількості символів

        // Проходимо по кожному рядку в масиві stringArray
        for (String str : stringArray) {
            totalCharacters += str.length(); // Додаємо довжину поточного рядка до загальної кількості
        }
        return totalCharacters;
    }

    private static int getSumOfNumbers(int[] primeNumbers) {
        int sumOfNumbers = 0; // Змінна для зберігання суми

        // Проходимо по кожному числу в масиві primeNumbers
        for (int number : primeNumbers) {
            //sumOfNumbers = 0; // Це не впливає на елементи масиву
            //primeNumbers [2, 3, 5, 7, 11, 13, 17, 19] -> number = 2
            //sumOfNumbers = sumOfNumbers + number;
            sumOfNumbers += number; // Додаємо поточне число до суми
        }
        return sumOfNumbers;
    }

    private void intArrayExample() {
        int[] numbers = new int[5]; // Створення масиву з 5 елементів
        numbers[0] = 10; // Присвоєння значень елементам масиву
        numbers[1] = 20;
        numbers[2] = 30;
        numbers[3] = 40;
        numbers[4] = 50;

        // Виведення елементів масиву
        for (int i = 0; i < numbers.length; i++) {
            System.out.println("Element at index " + i + ": " + numbers[i]);
        }
    }

    private void stringArrayExample() {
        String[] words = {"Hello", "World", "Java", "Programming"}; // Ініціалізація масиву рядків

        // Виведення елементів масиву
        for (String word : words) {
            System.out.println("Word: " + word);
        }
    }

}
