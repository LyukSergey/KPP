package com.lss.primitiveTypes;

public class CharExample {

    public static void main(String[] args) {
        char letter = 'B';
        char digit = '5';
        char symbol = '$';

        System.out.println("Letter: " + letter);
        System.out.println("Digit: " + digit);
        System.out.println("Symbol: " + symbol);

        // Using Character class methods
        System.out.println("Is 'B' a letter? " + Character.isLetter(letter));
        System.out.println("Is '5' a digit? " + Character.isDigit(digit));
        System.out.println("Uppercase 'b': " + Character.toUpperCase('b'));
    }

}
