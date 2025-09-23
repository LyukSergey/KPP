package com.lss.primitiveTypes;

public class NarrowingConversion {

    public static void main(String[] args) {
        double largeDouble = 123.456;
        int convertedInt = (int) largeDouble; // Explicit cast to int

        System.out.println("Original double: " + largeDouble);
        System.out.println("Converted int: " + convertedInt); // Output will be 123 (decimal part lost)

        System.out.println("Integer MAX_VALUE: " + Integer.MAX_VALUE);
        System.out.println("Integer MIN_VALUE: " + Integer.MIN_VALUE);
        long largeLong = 20000000000L; // Value exceeding int range
        int anotherInt = (int) largeLong; // Explicit cast to int

        System.out.println("Original long: " + largeLong);
        System.out.println("Converted int (from long): " + anotherInt); // Output will be a truncated value due to overflow

//        byte bar = 1;
//        byte bar2 = bar + 1; // Compilation error: cannot convert from int to byte
        final Atr atr = new Atr();
        atr.body = "10";
    }
}
